package com.example.easylarning;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChatMessage {
    private String text;
    private boolean isSender; // True if the message is sent by the current user
    private long timestamp;
    private String senderId; // The ID of the user who sent the message
    private String receiverId; // The ID of the user who received the message

    public ChatMessage(String text, boolean isSender, long timestamp, String senderId, String receiverId) {
        this.text = text;
        this.isSender = isSender;
        this.timestamp = timestamp;
        this.senderId = senderId;
        this.receiverId = receiverId;
    }

    public String getText() {
        return text;
    }

    public boolean isSender() {
        return isSender;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }
    public String getFormattedTimestamp() {
        SimpleDateFormat formatter = new SimpleDateFormat("hh:mm a", Locale.getDefault()); // Format: hh:mm AM/PM
        return formatter.format(new Date(timestamp));
    }
}
