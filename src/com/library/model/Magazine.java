package com.library.model;

public class Magazine extends LibraryItem {
    private String issueNumber;

    public Magazine(String id, String title, int year, String issueNumber) {
        super(id, title, year);
        setIssueNumber(issueNumber);
    }

    public String getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(String issueNumber) {
        if (issueNumber == null || issueNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue number cannot be blank");
        }
        this.issueNumber = issueNumber.trim();
    }

    @Override
    public String getDetails() {
        return "Type: Magazine\n"
                + "ID: " + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Issue: " + issueNumber + "\n"
                + "Year: " + getYear() + "\n"
                + "Status: " + getStatusLabel();
    }

    @Override
    public String toString() {
        return super.toString() + " | Issue: " + issueNumber;
    }
}