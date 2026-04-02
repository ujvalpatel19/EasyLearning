package com.example.easylarning;

import com.google.firebase.Timestamp;

public class SubmissionNav {

    private String problemId;
    private String language;
    private Timestamp date;
    private String code;
    private String title;

    public SubmissionNav() {
        // Empty constructor needed for Firebase
    }

    public SubmissionNav(String problemId, String language, Timestamp date, String code) {
        this.problemId = problemId;
        this.language = language;
        this.date = date;
        this.code = code;
    }

    public String getProblemId() {
        return problemId;
    }

    public void setProblemId(String problemId) {
        this.problemId = problemId;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Timestamp getDate() {
        return date;
    }

    public void setDate(Timestamp date) {
        this.date = date;
    }

    public String getCode() {
        return code;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public void setCode(String code) {
        this.code = code;
    }

    // Method to convert timestamp to readable date format
    public String getFormattedDate() {
        return new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(date.toDate());
    }
}