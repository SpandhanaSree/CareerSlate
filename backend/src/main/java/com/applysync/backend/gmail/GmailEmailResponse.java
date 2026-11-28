
package com.applysync.backend.gmail;

public class GmailEmailResponse {

    private String id;
    private String sender;
    private String subject;
    private String date;
    private String snippet;

    public GmailEmailResponse(
            String id,
            String sender,
            String subject,
            String date,
            String snippet) {

        this.id = id;
        this.sender = sender;
        this.subject = subject;
        this.date = date;
        this.snippet = snippet;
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
}
