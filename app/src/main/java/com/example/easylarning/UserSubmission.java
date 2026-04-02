package com.example.easylarning;

public class UserSubmission {
    private String username;
    private int submissionCount;

    public UserSubmission(String username, int submissionCount) {
        this.username = username;
        this.submissionCount = submissionCount;
    }

    public String getUsername() {
        return username;
    }

    public int getSubmissionCount() {
        return submissionCount;
    }
}
