package com.onlinestore.model;

import java.math.BigDecimal;
import java.util.Objects;

/** Mutable part of a cart; only ShoppingCart changes its quantity. */
public class CartItem {
    private final String productId;
    private final String productName;
    private final BigDecimal unitPrice;
    private int quantity;
    public CartItem(String productId, String productName, BigDecimal unitPrice, int quantity) {
        this.productId = Objects.requireNonNull(productId);
        this.productName = Objects.requireNonNull(productName);
        this.unitPrice = Objects.requireNonNull(unitPrice);
        if (unitPrice.signum() < 0) throw new IllegalArgumentException("Invalid unit price.");
        changeQuantity(quantity);
    }
    public void increaseQuantity(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Quantity increase must be positive.");
        changeQuantity(Math.addExact(quantity, amount));
    }
    public void changeQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        this.quantity = quantity;
    }
    public BigDecimal calculateLineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
}
