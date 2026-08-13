package com.hotel.fooddelivery.dto;

import java.util.List;

public class ChatRequest {
    private Long sessionId;
    private List<MessageItem> messages;

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public List<MessageItem> getMessages() { return messages; }
    public void setMessages(List<MessageItem> messages) { this.messages = messages; }
}