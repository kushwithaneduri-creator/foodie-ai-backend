package com.hotel.fooddelivery.dto;

import java.time.LocalDateTime;

public class ChatSessionSummary {
    private Long id;
    private String heading;
    private String preview;
    private LocalDateTime createdAt;

    public ChatSessionSummary(Long id, String heading, String preview, LocalDateTime createdAt) {
        this.id = id;
        this.heading = heading;
        this.preview = preview;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getHeading() { return heading; }
    public String getPreview() { return preview; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}