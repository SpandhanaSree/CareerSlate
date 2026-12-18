
package com.applysync.backend.gmail;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GmailEmailProcessingService {

    private final GmailEmailClassifier classifier;
    private final GmailApplicationExtractor extractor;
    private final GmailService gmailService;

    public GmailEmailProcessingService(
            GmailEmailClassifier classifier,
            GmailApplicationExtractor extractor,
            GmailService gmailService) {

        this.classifier = classifier;
        this.extractor = extractor;
        this.gmailService = gmailService;
    }

    public List<ProcessedGmailEmail> processEmails(String userId)
            throws Exception {

        List<GmailMessageContent> emails =
                gmailService.fetchRecentEmailContents(userId);

        List<ProcessedGmailEmail> processedEmails = new ArrayList<>();

        for (GmailMessageContent email : emails) {

            GmailEmailType emailType = classifier.classify(email);

            ExtractedApplicationDetails details =
                    extractor.extract(email);

            processedEmails.add(
                    new ProcessedGmailEmail(
                            email.getId(),
                            email.getSender(),
                            email.getSubject(),
                            email.getDate(),
                            emailType,
                            details.getCompany(),
                            details.getOrganizer(),
                            details.getRole()
                    )
            );
        }

        return processedEmails;
    }
}
