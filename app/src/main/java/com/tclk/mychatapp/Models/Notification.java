package com.tclk.mychatapp.Models;

import java.util.Date;

public class Notification {
    private String notificationId;
    private String title;
    private String message;
    private String type; // "message", "system", "friend_request"
    private String senderId;
    private String senderName;
    private String chatId;
    private long timestamp;
    private boolean isRead;
    private String actionData; // JSON data for specific actions

    public Notification() {}

    public Notification(String title, String message, String type, String senderId, String senderName) {
        this.title = title;
        this.message = message;
        this.type = type;
        this.senderId = senderId;
        this.senderName = senderName;
        this.timestamp = System.currentTimeMillis();
        this.isRead = false;
    }

    // Getters and setters
    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getActionData() { return actionData; }
    public void setActionData(String actionData) { this.actionData = actionData; }
}