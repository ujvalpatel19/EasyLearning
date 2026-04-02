package com.example.easylarning;

public class ViewUser {
    private String username;
    private String email;
    private boolean isOnline;
    private String lastOnline;

    public ViewUser(String username, String email, boolean isOnline, String lastOnline) {
        this.username = username;
        this.email = email;
        this.isOnline = isOnline;
        this.lastOnline = lastOnline;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public boolean isOnline() {
        return isOnline;
    }

    public String getLastOnline() {
        return lastOnline;
    }
}