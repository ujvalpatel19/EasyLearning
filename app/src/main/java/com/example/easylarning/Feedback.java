package com.example.easylarning;

public class Feedback {
    private float rating;
    private String reviewMessage;
    private String uid;
    private String username;  // New field for username

    // Constructors, getters and setters
    public Feedback() {}

    public Feedback(float rating, String reviewMessage, String uid, String username) {
        this.rating = rating;
        this.reviewMessage = reviewMessage;
        this.uid = uid;
        this.username = username;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getReviewMessage() {
        return reviewMessage;
    }

    public void setReviewMessage(String reviewMessage) {
        this.reviewMessage = reviewMessage;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
