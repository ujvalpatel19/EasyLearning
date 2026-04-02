package com.example.easylarning;

public class User {
    private String id;
    private String name;
    private boolean isOnline;
    private String lastOnline;

    // Constructor
    public User(String id, String name, boolean isOnline, String lastOnline) {
        this.id = id;
        this.name = name;
        this.isOnline = isOnline;
        this.lastOnline = lastOnline;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isOnline() {
        return isOnline;
    }

    public String getLastOnline() {
        return lastOnline;
    }
}