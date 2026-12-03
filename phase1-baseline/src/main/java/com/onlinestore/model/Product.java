package com.onlinestore.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Product {
    private final String id;
    private String name;
    private String description;
    private BigDecimal price;
    private String categoryId;
    private boolean active;
    private int stockQuantity;

    public Product(String id, String name, String description, BigDecimal price, String categoryId, int stockQuantity) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Product ID required.");
        this.id = id;
        this.active = true;
        updateDetails(name, description, price, categoryId);
        adjustStock(stockQuantity);
    }
    public void updateDetails(String name, String description, BigDecimal price, String categoryId) {
        if (name == null || name.isBlank() || categoryId == null || categoryId.isBlank())
            throw new IllegalArgumentException("Name and category required.");
        if (Objects.requireNonNull(price, "Price required").signum() < 0)
            throw new IllegalArgumentException("Price must not be negative.");
        this.name = name.trim(); this.description = description == null ? "" : description;
        this.price = price; this.categoryId = categoryId;
    }
    public void deactivate() { this.active = false; }
    public void adjustStock(int newQuantity) {
        if (newQuantity < 0) throw new IllegalArgumentException("Stock must not be negative.");
        this.stockQuantity = newQuantity;
    }
    public boolean isAvailable(int quantity) { return active && quantity > 0 && quantity <= stockQuantity; }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getCategoryId() { return categoryId; }
    public boolean isActive() { return active; }
    public int getStockQuantity() { return stockQuantity; }
}
