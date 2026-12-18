
package com.applysync.backend.gmail;

import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GmailApplicationExtractor {

    public ExtractedApplicationDetails extract(GmailMessageContent email) {

        String subject = safe(email.getSubject());
        String body = safe(email.getBody());

        String combinedText = subject + "\n" + body;

        String company = extractCompany(combinedText);

        String organizer = extractOrganizer(body);

        if (organizer.isBlank()) {
            organizer = extractOrganizerFromSender(email.getSender());
        }

        String role = extractRole(combinedText);

        return new ExtractedApplicationDetails(company, organizer, role);
    }

    private String extractCompany(String text) {

        String[] companyPatterns = {
                "(?i)\\bInfosys\\s+Springboard\\b",
                "(?i)\\bWipro\\b"
        };

        for (String regex : companyPatterns) {

            Matcher matcher = Pattern.compile(regex).matcher(text);

            if (matcher.find()) {

                String company = clean(matcher.group());

                if (company.equalsIgnoreCase("wipro")) {
                    return "Wipro";
                }

                if (company.equalsIgnoreCase("infosys springboard")) {
                    return "Infosys Springboard";
                }

                return company;
            }
        }

        String[] labeledPatterns = {
                "(?im)^\\s*(?:company|organization|employer)\\s*:\\s*([^\\r\\n]+)"
        };

        for (String regex : labeledPatterns) {

            Matcher matcher = Pattern.compile(regex).matcher(text);

            if (matcher.find()) {
                return clean(matcher.group(1));
            }
        }

        return "";
    }

    private String extractOrganizer(String text) {

        String[] patterns = {
                "(?i)\\bGreetings\\s+from\\s+\\*?(InspireLeap\\s+Pvt\\.?\\s*Ltd\\.?)\\*?",
                "(?i)\\b(InspireLeap\\s+Pvt\\.?\\s*Ltd\\.?)\\b",
                "(?im)^\\s*(?:organizer|program organizer|conducted by)\\s*:\\s*([^\\r\\n]+)"
        };

        for (String regex : patterns) {

            Matcher matcher = Pattern.compile(regex).matcher(text);

            if (matcher.find()) {
                String organizer = clean(matcher.group(1));

                if (!organizer.isBlank()) {
                    return "InspireLeap Pvt. Ltd.";
                }
            }
        }

        return "";
    }

    private String extractOrganizerFromSender(String sender) {

        if (sender == null || sender.isBlank()) {
            return "";
        }

        String normalizedSender = sender.toLowerCase();

        if (normalizedSender.contains("@inspireleapin.com")
                || normalizedSender.contains("@inspireleap.in")) {

            return "InspireLeap Pvt. Ltd.";
        }

        return "";
    }

    private String extractRole(String text) {

        String[] patterns = {
                "(?i)\\bposition\\s+(?:of|for)\\s+([^\\r\\n,.|]+)",
                "(?i)\\brole\\s*:\\s*([^\\r\\n,.|]+)",
                "(?i)\\bjob\\s+title\\s*:\\s*([^\\r\\n,.|]+)",
                "(?i)\\bdesignation\\s*:\\s*([^\\r\\n,.|]+)"
        };

        for (String regex : patterns) {

            Matcher matcher = Pattern.compile(regex).matcher(text);

            if (matcher.find()) {
                return clean(matcher.group(1));
            }
        }

        return "";
    }

    private String clean(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("*", "")
                .replaceAll("(?i)\\b(at|with|regarding)\\s*$", "")
                .replaceAll("\\s+", " ")
                .replaceAll("[\\s:;|,.]+$", "")
                .trim();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
