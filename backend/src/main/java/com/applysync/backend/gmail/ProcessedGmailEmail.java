
package com.applysync.backend.gmail;

public class ProcessedGmailEmail {

    private final String emailId;
    private final String sender;
    private final String subject;
    private final String date;
    private final GmailEmailType emailType;
    private final String company;
    private final String organizer;
    private final String role;

    public ProcessedGmailEmail(
            String emailId,
            String sender,
            String subject,
            String date,
            GmailEmailType emailType,
            String company,
            String organizer,
            String role) {

        this.emailId = emailId;
        this.sender = sender;
        this.subject = subject;
        this.date = date;
        this.emailType = emailType;
        this.company = company;
        this.organizer = organizer;
        this.role = role;
    }

    public String getEmailId() {
        return emailId;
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

    public GmailEmailType getEmailType() {
        return emailType;
    }

    public String getCompany() {
        return company;
    }

    public String getOrganizer() {
        return organizer;
    }

    public String getRole() {
        return role;
    }
}
