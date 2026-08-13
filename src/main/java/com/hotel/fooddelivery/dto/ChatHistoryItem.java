package com.hotel.fooddelivery.dto;

import java.time.LocalDateTime;

public class ChatHistoryItem {
    private Long id;
    private String message;
    private String botReply;
    private LocalDateTime timestamp;

    public ChatHistoryItem(Long id, String message, String botReply, LocalDateTime timestamp) {
        this.id = id;
        this.message = message;
        this.botReply = botReply;
        this.timestamp = timestamp;
    }

    public Long getId() { return id; }
    public String getMessage() { return message; }
    public String getBotReply() { return botReply; }
    public LocalDateTime getTimestamp() { return timestamp; }
}