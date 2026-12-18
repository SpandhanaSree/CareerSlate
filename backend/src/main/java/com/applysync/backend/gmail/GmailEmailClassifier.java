package com.applysync.backend.gmail;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class GmailEmailClassifier {

    public GmailEmailType classify(GmailMessageContent email) {

        String subject = email.getSubject() == null
                ? ""
                : email.getSubject();

        String body = email.getBody() == null
                ? ""
                : email.getBody();

        String content = (subject + " " + body)
                .toLowerCase(Locale.ROOT);

        // 1. Rejection
        if (containsAny(content,
                "unfortunately",
                "not moving forward",
                "not be moving forward",
                "application was unsuccessful",
                "decided not to proceed",
                "regret to inform")) {

            return GmailEmailType.REJECTED;
        }

        // 2. Offer
        if (containsAny(content,
                "offer letter",
                "job offer",
                "employment offer",
                "pleased to offer",
                "congratulations on your offer")) {

            return GmailEmailType.OFFER;
        }

        // 3. Interview
        if (containsAny(content,
                "interview invitation",
                "interview scheduled",
                "schedule an interview",
                "interview round",
                "technical interview",
                "interview process")) {

            return GmailEmailType.INTERVIEW;
        }

        // 4. Assessment
        if (containsAny(content,
                "online assessment",
                "coding assessment",
                "assessment invitation",
                "technical assessment",
                "coding test",
                "hackerrank",
                "assessment link")) {

            return GmailEmailType.ASSESSMENT;
        }

        // 5. Application received
        if (containsAny(content,
                "application received",
                "thank you for applying",
                "successfully applied",
                "application submitted",
                "received your application",
                "application confirmation")) {

            return GmailEmailType.APPLIED;
        }

        return GmailEmailType.OTHER;
    }

    private boolean containsAny(String content, String... keywords) {

        for (String keyword : keywords) {

            if (content.contains(keyword)) {
                return true;
            }
        }

        return false;
    }
}