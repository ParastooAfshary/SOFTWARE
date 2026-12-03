package com.onlinestore.model;

import java.math.BigDecimal;
import java.util.Objects;

public final class OrderItem {
    private final String productId;
    private final String productName;
    private final BigDecimal unitPrice;
    private final int quantity;
    public OrderItem(String productId, String productName, BigDecimal unitPrice, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        if (Objects.requireNonNull(unitPrice).signum() < 0) throw new IllegalArgumentException("Invalid price.");
        this.productId = Objects.requireNonNull(productId);
        this.productName = Objects.requireNonNull(productName);
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }
    public BigDecimal calculateLineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof OrderItem i)) return false;
        return quantity == i.quantity && productId.equals(i.productId)
                && productName.equals(i.productName) && unitPrice.compareTo(i.unitPrice) == 0;
    }
    @Override public int hashCode() { return Objects.hash(productId, productName, unitPrice.stripTrailingZeros(), quantity); }
}
