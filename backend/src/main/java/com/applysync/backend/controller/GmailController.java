package com.applysync.backend.controller;

import java.net.URI;

import com.applysync.backend.gmail.GmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

import com.applysync.backend.gmail.GmailOAuthService;
import com.applysync.backend.repository.UserRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import com.applysync.backend.gmail.GmailEmailResponse;
import com.applysync.backend.gmail.GmailService;
import java.util.List;

@RestController
@RequestMapping("/api/gmail")
public class GmailController {

        private final GmailOAuthService gmailOAuthService;
        private final UserRepository userRepository;
    private final GmailService gmailService;

    public GmailController(
            GmailOAuthService gmailOAuthService,
            UserRepository userRepository,
            GmailService gmailService) {

        this.gmailOAuthService = gmailOAuthService;
        this.userRepository = userRepository;
        this.gmailService = gmailService;
    }

        @GetMapping("/connect")
        public Map<String, String> connectGmail() {

            String email = SecurityContextHolder.getContext()
                    .getAuthentication()
                    .getPrincipal()
                    .toString();

            String userId = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"))
                    .getId();

            String authorizationUrl =
                    gmailOAuthService.generateAuthorizationUrl(userId);

            return Map.of("authorizationUrl", authorizationUrl);
        }

        @GetMapping("/oauth2/callback")
        public ResponseEntity<String> gmailCallback(
                @RequestParam(required = false) String code,
                @RequestParam(required = false) String state,
                @RequestParam(required = false) String error) throws Exception {

            if (error != null) {
                return ResponseEntity.badRequest()
                        .body("Gmail authorization was cancelled or denied.");
            }

            if (state == null || state.isBlank()
                    || code == null || code.isBlank()) {
                return ResponseEntity.badRequest()
                        .body("Missing OAuth state or authorization code.");
            }

            String userId =
                    gmailOAuthService.consumeAndValidateOAuthState(state);

            var tokenResponse =
                    gmailOAuthService.exchangeCodeForTokens(code);

            String gmailEmail =
                    gmailOAuthService.getGmailEmail(tokenResponse.getAccessToken());

            gmailOAuthService.saveGmailConnection(
                    userId,
                    gmailEmail,
                    tokenResponse
            );

            return ResponseEntity.status(302)
                    .location(URI.create("http://localhost:5173/profile?gmail=connected"))
                    .build();
        }

    @GetMapping("/emails")
    public ResponseEntity<List<GmailEmailResponse>> getGmailEmails() throws Exception {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal().toString();

        String userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();

        List<GmailEmailResponse> emails =
                gmailService.fetchRecentEmailDetails(userId);

        return ResponseEntity.ok(emails);
    }
    }
