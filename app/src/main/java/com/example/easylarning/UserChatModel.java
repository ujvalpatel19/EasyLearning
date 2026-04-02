package com.example.easylarning;

public class UserChatModel {
    private String uid;
    private String username;
    private String profileImageUrl;

    public UserChatModel() {
    }

    public UserChatModel(String uid, String username, String profileImageUrl) {
        this.uid = uid;
        this.username = username;
        this.profileImageUrl = profileImageUrl;
    }

    public String getUid() {
        return uid;
    }

    public String getUsername() {
        return username;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }
}