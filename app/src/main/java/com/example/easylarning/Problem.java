package com.example.easylarning;

import java.io.Serializable;
import java.util.Map;

public class Problem implements Serializable {
    private String id;
    private String slug;
    private String title;
    private String difficulty;
    private String content;
    private Map<String, String> answers;

    // Default constructor required for calls to DataSnapshot.getValue(Problem.class)
    public Problem() {}

    public Problem(String id, String slug, String title, String difficulty, String content, Map<String, String> answers) {
        this.id = id;
        this.slug = slug;
        this.title = title;
        this.difficulty = difficulty;
        this.content = content;
        this.answers = answers;
    }

    // Getter and Setter methods
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Map<String, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<String, String> answers) {
        this.answers = answers;
    }
}