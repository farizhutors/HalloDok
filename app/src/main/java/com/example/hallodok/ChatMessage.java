package com.example.hallodok;

public class ChatMessage {
    public static final int TYPE_USER = 0;
    public static final int TYPE_DOCTOR = 1;

    private String message;
    private int type; // 0 = user, 1 = doctor
    private long timestamp;

    public ChatMessage(String message, int type, long timestamp) {
        this.message = message;
        this.type = type;
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public int getType() {
        return type;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}