package com.onlinestore.model;

import java.util.Objects;

public final class PaymentResult {
    private final String paymentId;
    private final boolean verified;
    private final String gatewayReference;
    private final String message;
    public PaymentResult(String paymentId, boolean verified, String gatewayReference, String message) {
        this.paymentId = Objects.requireNonNull(paymentId);
        this.verified = verified;
        this.gatewayReference = gatewayReference == null ? "" : gatewayReference;
        this.message = message == null ? "" : message;
    }
    public String getPaymentId() { return paymentId; }
    public boolean isVerified() { return verified; }
    public String getGatewayReference() { return gatewayReference; }
    public String getMessage() { return message; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PaymentResult r)) return false;
        return verified == r.verified && paymentId.equals(r.paymentId)
                && gatewayReference.equals(r.gatewayReference) && message.equals(r.message);
    }
    @Override public int hashCode() { return Objects.hash(paymentId, verified, gatewayReference, message); }
}
