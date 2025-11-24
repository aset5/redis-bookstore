package com.bookstore.model;

import java.time.LocalDateTime;

public class UserSession {
    private String sessionId;
    private String userId;
    private String username;
    private LocalDateTime createdAt;
    private LocalDateTime lastActivity;
    private boolean active;

    public UserSession() {
        this.createdAt = LocalDateTime.now();
        this.lastActivity = LocalDateTime.now();
        this.active = true;
    }

    public UserSession(String sessionId, String userId, String username) {
        this();
        this.sessionId = sessionId;
        this.userId = userId;
        this.username = username;
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastActivity() { return lastActivity; }
    public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public void updateActivity() {
        this.lastActivity = LocalDateTime.now();
    }
}