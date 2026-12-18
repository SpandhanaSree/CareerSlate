
package com.applysync.backend.gmail;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePart;
import com.google.api.services.gmail.model.MessagePartHeader;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class GmailService {

    private final GmailOAuthService gmailOAuthService;
    private final HttpTransport httpTransport;
    private final JsonFactory jsonFactory;

    public GmailService(
            GmailOAuthService gmailOAuthService,
            HttpTransport httpTransport,
            JsonFactory jsonFactory) {

        this.gmailOAuthService = gmailOAuthService;
        this.httpTransport = httpTransport;
        this.jsonFactory = jsonFactory;
    }

    public Gmail createGmailClient(String userId) throws Exception {

        String accessToken = gmailOAuthService.getAccessToken(userId);

        return new Gmail.Builder(
                httpTransport,
                jsonFactory,
                request -> request.getHeaders()
                        .setAuthorization("Bearer " + accessToken)
        )
                .setApplicationName("CareerSlate")
                .build();
    }

    // Existing method: fetch job-related Gmail message IDs.
    public List<Message> fetchRecentEmails(String userId) throws Exception {

        Gmail gmail = createGmailClient(userId);

        ListMessagesResponse response = gmail.users()
                .messages()
                .list("me")
                .setMaxResults(20L)
                .setQ("newer_than:30d {application interview recruiter hiring careers assessment offer rejected rejection \"thank you for applying\" \"application received\"}")
                .execute();

        return response.getMessages() == null
                ? List.of()
                : response.getMessages();
    }

    // Existing method: fetch recent inbox email metadata.
    public List<GmailEmailResponse> fetchRecentEmailDetails(
            String userId) throws Exception {

        Gmail gmail = createGmailClient(userId);

        ListMessagesResponse response = gmail.users()
                .messages()
                .list("me")
                .setMaxResults(20L)
                .setQ("newer_than:30d")
                .execute();

        List<GmailEmailResponse> emails = new ArrayList<>();

        if (response.getMessages() == null) {
            return emails;
        }

        for (Message message : response.getMessages()) {

            Message fullMessage = gmail.users()
                    .messages()
                    .get("me", message.getId())
                    .setFormat("metadata")
                    .setMetadataHeaders(List.of("From", "Subject", "Date"))
                    .execute();

            String sender = getHeader(fullMessage, "From");
            String subject = getHeader(fullMessage, "Subject");
            String date = getHeader(fullMessage, "Date");

            emails.add(new GmailEmailResponse(
                    fullMessage.getId(),
                    sender,
                    subject,
                    date,
                    fullMessage.getSnippet()
            ));
        }

        return emails;
    }

    // New method: retrieve full content of job-related emails.
    public List<GmailMessageContent> fetchRecentEmailContents(
            String userId) throws Exception {

        Gmail gmail = createGmailClient(userId);

        List<Message> messages = fetchRecentEmails(userId);

        List<GmailMessageContent> emailContents = new ArrayList<>();

        for (Message message : messages) {

            Message fullMessage = gmail.users()
                    .messages()
                    .get("me", message.getId())
                    .setFormat("full")
                    .execute();

            String sender = getHeader(fullMessage, "From");
            String subject = getHeader(fullMessage, "Subject");
            String date = getHeader(fullMessage, "Date");

            String body = extractEmailBody(fullMessage.getPayload());

            emailContents.add(new GmailMessageContent(
                    fullMessage.getId(),
                    sender,
                    subject,
                    date,
                    fullMessage.getSnippet(),
                    body
            ));
        }

        return emailContents;
    }

    // Extract a specific email header.
    private String getHeader(Message message, String headerName) {

        if (message.getPayload() == null
                || message.getPayload().getHeaders() == null) {
            return "";
        }

        for (MessagePartHeader header :
                message.getPayload().getHeaders()) {

            if (header.getName().equalsIgnoreCase(headerName)) {
                return header.getValue();
            }
        }

        return "";
    }

    // Recursively extract the email body from MIME parts.
    private String extractEmailBody(MessagePart part) {

        if (part == null) {
            return "";
        }

        String mimeType = part.getMimeType() == null
                ? ""
                : part.getMimeType().toLowerCase();

        // Prefer plain text when available.
        if ("text/plain".equals(mimeType)
                && part.getBody() != null
                && part.getBody().getData() != null) {

            return decodeBody(part);
        }

        if (part.getParts() != null) {

            StringBuilder plainText = new StringBuilder();
            StringBuilder htmlText = new StringBuilder();

            for (MessagePart child : part.getParts()) {

                String childBody = extractEmailBody(child);

                if (childBody.isBlank()) {
                    continue;
                }

                if ("text/html".equalsIgnoreCase(child.getMimeType())) {
                    htmlText.append(childBody);
                } else {
                    plainText.append(childBody);
                }
            }

            if (!plainText.isEmpty()) {
                return plainText.toString();
            }

            if (!htmlText.isEmpty()) {
                return htmlToText(htmlText.toString());
            }
        }

        if ("text/html".equals(mimeType)
                && part.getBody() != null
                && part.getBody().getData() != null) {

            return htmlToText(decodeBody(part));
        }

        return "";
    }

    // Decode Gmail's Base64 URL-safe email body.
    private String decodeBody(MessagePart part) {

        try {
            byte[] decodedBytes = Base64.getUrlDecoder()
                    .decode(part.getBody().getData());

            return new String(decodedBytes, StandardCharsets.UTF_8);

        } catch (IllegalArgumentException exception) {
            return "";
        }
    }

    // Basic HTML-to-text conversion.
    private String htmlToText(String html) {

        if (html == null || html.isBlank()) {
            return "";
        }

        return html
                .replaceAll("(?is)<(script|style)[^>]*>.*?</\\1>", " ")
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</p\\s*>", "\n")
                .replaceAll("(?i)</div\\s*>", "\n")
                .replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n\\s*\\n+", "\n")
                .trim();
    }
}
