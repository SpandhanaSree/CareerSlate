
package com.applysync.backend.gmail;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.services.gmail.Gmail;
import org.springframework.stereotype.Service;

import com.google.api.services.gmail.model.MessagePartHeader;
import java.util.ArrayList;

import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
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

            String sender = "";
            String subject = "";
            String date = "";

            if (fullMessage.getPayload() != null
                    && fullMessage.getPayload().getHeaders() != null) {

                for (MessagePartHeader header :
                        fullMessage.getPayload().getHeaders()) {

                    switch (header.getName().toLowerCase()) {
                        case "from" -> sender = header.getValue();
                        case "subject" -> subject = header.getValue();
                        case "date" -> date = header.getValue();
                    }
                }
            }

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

}
