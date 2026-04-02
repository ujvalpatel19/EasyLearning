package com.example.easylarning;

public class Submission {
    private String code;
    private String date;
    private String difficulty;
    private String language;
    private String problemId;
    private String userId;

    public Submission(String code, String date, String difficulty, String language, String problemId, String userId) {
        this.code = code;
        this.date = date;
        this.difficulty = difficulty;
        this.language = language;
        this.problemId = problemId;
        this.userId = userId;
    }

}