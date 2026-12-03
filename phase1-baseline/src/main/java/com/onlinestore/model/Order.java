package com.onlinestore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Order {
    private final String id;
    private final String customerId;
    private final List<OrderItem> items;
    private final Address shippingAddress;
    private final BigDecimal totalAmount;
    private OrderStatus status;
    private final LocalDateTime createdAt;
    public Order(String id, String customerId, List<OrderItem> items, Address shippingAddress) {
        this.id = Objects.requireNonNull(id);
        this.customerId = Objects.requireNonNull(customerId);
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("Order must have at least one item.");
        this.items = List.copyOf(items);
        this.shippingAddress = Objects.requireNonNull(shippingAddress);
        this.totalAmount = calculateTotal();
        this.status = OrderStatus.PENDING_PAYMENT;
        this.createdAt = LocalDateTime.now();
    }
    public BigDecimal calculateTotal() {
        return items.stream().map(OrderItem::calculateLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public void markPaid() {
        if (status == OrderStatus.PAID) throw new IllegalStateException("Order already paid.");
        status = OrderStatus.PAID;
    }
    public void markPaymentFailed() {
        if (status == OrderStatus.PAID) throw new IllegalStateException("A paid order cannot fail.");
        status = OrderStatus.PAYMENT_FAILED;
    }
    public boolean canRetryPayment() { return status == OrderStatus.PAYMENT_FAILED; }
    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public List<OrderItem> getItems() { return items; }
    public Address getShippingAddress() { return shippingAddress; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
