package com.onlinestore.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Session {
    private final String id;
    private final String userId;
    private boolean active;
    private final LocalDateTime createdAt;
    public Session(String id, String userId) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }
    public void invalidate() { active = false; }
    public boolean isActive() { return active; }
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
