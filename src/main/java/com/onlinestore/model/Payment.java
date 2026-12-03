package com.onlinestore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Payment {
    private final String id;
    private final String orderId;
    private final BigDecimal amount;
    private PaymentStatus status;
    private String gatewayReference;
    private final LocalDateTime createdAt;
    public Payment(String id, String orderId, BigDecimal amount) {
        this.id = Objects.requireNonNull(id);
        this.orderId = Objects.requireNonNull(orderId);
        this.amount = Objects.requireNonNull(amount);
        if (amount.signum() < 0) throw new IllegalArgumentException("Invalid payment amount.");
        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }
    public void markSuccessful(String reference) {
        requirePending();
        if (reference == null || reference.isBlank()) throw new IllegalArgumentException("Missing gateway reference.");
        gatewayReference = reference;
        status = PaymentStatus.SUCCESS;
    }
    public void markFailed() { requirePending(); status = PaymentStatus.FAILED; }
    public void markUnverified() { requirePending(); status = PaymentStatus.UNVERIFIED; }
    private void requirePending() {
        if (status != PaymentStatus.PENDING) throw new IllegalStateException("Payment already completed.");
    }
    public String getId() { return id; }
    public String getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public String getGatewayReference() { return gatewayReference; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
