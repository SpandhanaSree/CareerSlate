
package com.applysync.backend.gmail;

public class ExtractedApplicationDetails {

    private final String company;
    private final String organizer;
    private final String role;

    public ExtractedApplicationDetails(
            String company,
            String organizer,
            String role) {

        this.company = company;
        this.organizer = organizer;
        this.role = role;
    }

    // Retain compatibility with existing two-argument usage.
    public ExtractedApplicationDetails(String company, String role) {
        this(company, "", role);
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
