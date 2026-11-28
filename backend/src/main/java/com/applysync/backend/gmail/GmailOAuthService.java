package com.applysync.backend.gmail;

import com.google.api.client.auth.oauth2.TokenResponseException;
import com.google.api.services.gmail.Gmail;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

import com.applysync.backend.model.GmailConnection;
import com.applysync.backend.repository.GmailConnectionRepository;
import java.time.LocalDateTime;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeRequestUrl;
import java.util.Collections;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import java.io.IOException;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GmailOAuthService {

    private final SecureRandom secureRandom = new SecureRandom();

    private final ConcurrentHashMap<String, OAuthState> oauthStates =
            new ConcurrentHashMap<>();

    private final HttpTransport httpTransport;
    private final JsonFactory jsonFactory;

    private final TokenEncryptionService tokenEncryptionService;
    private final GmailConnectionRepository gmailConnectionRepository;

    @Value("${app.google.client-id}")
    private String clientId;

    @Value("${app.google.client-secret}")
    private String clientSecret;

    @Value("${app.google.redirect-uri}")
    private String redirectUri;

    public GmailOAuthService(
            HttpTransport httpTransport,
            JsonFactory jsonFactory,
            TokenEncryptionService tokenEncryptionService,
            GmailConnectionRepository gmailConnectionRepository) {

        this.httpTransport = httpTransport;
        this.jsonFactory = jsonFactory;
        this.tokenEncryptionService = tokenEncryptionService;
        this.gmailConnectionRepository = gmailConnectionRepository;
    }

        public String generateAuthorizationUrl(String userId) {

            byte[] randomBytes = new byte[32];
            secureRandom.nextBytes(randomBytes);

            String state = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(randomBytes);

            oauthStates.put(state, new OAuthState(
                    userId,
                    System.currentTimeMillis()
            ));
            System.out.println("OAuth state stored. Active states: " + oauthStates.size());

            return new GoogleAuthorizationCodeRequestUrl(
                    "https://accounts.google.com/o/oauth2/v2/auth",
                    clientId,
                    redirectUri,
                    Collections.singleton(
                            "https://www.googleapis.com/auth/gmail.readonly"
                    )
            )
                    .setAccessType("offline")
                    .set("prompt", "consent")
                    .setState(state)
                    .build();
        }

    public String consumeAndValidateOAuthState(String state) {

        System.out.println("OAuth callback received. State present: "
                + (state != null && oauthStates.containsKey(state))
                + ", Active states: " + oauthStates.size());

        OAuthState oauthState = oauthStates.remove(state);

        if (oauthState == null) {
            throw new IllegalArgumentException(
                    "Invalid or already used OAuth state."
            );
        }

        long tenMinutes = 10 * 60 * 1000;

        if (System.currentTimeMillis() - oauthState.createdAt() > tenMinutes) {
            throw new IllegalArgumentException(
                    "OAuth state has expired. Please reconnect Gmail."
            );
        }

        return oauthState.userId();
    }

    public GoogleTokenResponse exchangeCodeForTokens(String code)
            throws IOException {

        System.out.println("Client ID loaded: "
                + (clientId != null && !clientId.isBlank()));

        System.out.println("Client Secret loaded: "
                + (clientSecret != null && !clientSecret.isBlank()));

        System.out.println("Client Secret has surrounding spaces: "
                + !clientSecret.equals(clientSecret.trim()));

        System.out.println("Redirect URI loaded: "
                + (redirectUri != null && !redirectUri.isBlank()));
        System.out.println("Client ID format valid: "
                + clientId.endsWith(".apps.googleusercontent.com"));

        System.out.println("Client Secret starts with GOCSPX: "
                + clientSecret.startsWith("GOCSPX-"));

        System.out.println("Client Secret length: "
                + clientSecret.length());

        try {
            return new GoogleAuthorizationCodeTokenRequest(
                    httpTransport,
                    jsonFactory,
                    "https://oauth2.googleapis.com/token",
                    clientId,
                    clientSecret,
                    code,
                    redirectUri
            ).execute();

        } catch (TokenResponseException e) {
            System.out.println("Google OAuth error: "
                    + (e.getDetails() != null
                    ? e.getDetails().getError()
                    : "Unknown"));

            System.out.println("Google OAuth description: "
                    + (e.getDetails() != null
                    ? e.getDetails().getErrorDescription()
                    : "No description"));

            System.out.println("Google OAuth response body: "
                    + e.getContent());
            System.out.println("HTTP Status Code: " + e.getStatusCode());
            System.out.println("HTTP Status Message: " + e.getStatusMessage());
            System.out.println("OAuth exception message: " + e.getMessage());

            System.out.println("Response Content-Type: "
                    + e.getHeaders().getContentType());

            System.out.println("WWW-Authenticate: "
                    + e.getHeaders().get("WWW-Authenticate"));

            System.out.println("Google response server: "
                    + e.getHeaders().get("Server"));

            throw e;
        }
    }

    public String getGmailEmail(String accessToken) throws IOException {

        Gmail gmail = new Gmail.Builder(
                httpTransport,
                jsonFactory,
                request -> request.getHeaders()
                        .setAuthorization("Bearer " + accessToken)
        )
                .setApplicationName("CareerSlate")
                .build();

        return gmail.users()
                .getProfile("me")
                .execute()
                .getEmailAddress();
    }

    public GmailConnection saveGmailConnection(
            String userId,
            String gmailEmail,
            GoogleTokenResponse tokenResponse) throws Exception {

        GmailConnection connection = gmailConnectionRepository
                .findByUserId(userId)
                .orElse(new GmailConnection());

        String refreshToken = tokenResponse.getRefreshToken();

        if (refreshToken != null && !refreshToken.isBlank()) {
            String encryptedToken =
                    tokenEncryptionService.encrypt(refreshToken);

            connection.setEncryptedRefreshToken(encryptedToken);
        } else if (connection.getEncryptedRefreshToken() == null) {
            throw new IllegalStateException(
                    "Google did not provide a refresh token. Please reconnect Gmail."
            );
        }

        connection.setUserId(userId);
        connection.setGmailEmail(gmailEmail);
        connection.setConnectedAt(LocalDateTime.now());

        return gmailConnectionRepository.save(connection);
    }

    public String getAccessToken(String userId) throws Exception {

        GmailConnection connection = gmailConnectionRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalStateException("Gmail is not connected.")
                );

        String refreshToken = tokenEncryptionService.decrypt(
                connection.getEncryptedRefreshToken()
        );

        GoogleTokenResponse tokenResponse =
                new com.google.api.client.googleapis.auth.oauth2
                        .GoogleRefreshTokenRequest(
                        httpTransport,
                        jsonFactory,
                        refreshToken,
                        clientId,
                        clientSecret
                ).execute();

        return tokenResponse.getAccessToken();
    }

    private record OAuthState(String userId, long createdAt) {}

}