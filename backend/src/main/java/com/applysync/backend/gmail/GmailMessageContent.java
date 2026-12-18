
package com.applysync.backend.gmail;

public class GmailMessageContent {

    private String id;
    private String sender;
    private String subject;
    private String date;
    private String snippet;
    private String body;

    public GmailMessageContent(
            String id,
            String sender,
            String subject,
            String date,
            String snippet,
            String body) {

        this.id = id;
        this.sender = sender;
        this.subject = subject;
        this.date = date;
        this.snippet = snippet;
        this.body = body;
    }

    public String getId() {
        return id;
    }

    public String getSender() {
        return sender;
    }

    public String getSubject() {
        return subject;
    }

    public String getDate() {
        return date;
    }

    public String getSnippet() {
        return snippet;
    }

    public String getBody() {
        return body;
    }
}
