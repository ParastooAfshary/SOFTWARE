package com.onlinestore.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class PasswordResetToken {
    private final String token;
    private final String userId;
    private final LocalDateTime expiresAt;
    private boolean used;
    public PasswordResetToken(String token, String userId, LocalDateTime expiresAt) {
        this.token = Objects.requireNonNull(token);
        this.userId = Objects.requireNonNull(userId);
        this.expiresAt = Objects.requireNonNull(expiresAt);
        this.used = false;
    }
    public boolean isValid(LocalDateTime now) { return !used && now.isBefore(expiresAt); }
    public void markUsed() { if (used) throw new IllegalStateException("Token already used."); used = true; }
    public String getToken() { return token; }
    public String getUserId() { return userId; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public boolean isUsed() { return used; }
}
