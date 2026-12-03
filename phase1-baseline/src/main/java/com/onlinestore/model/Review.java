package com.onlinestore.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Review {
    private final String id;
    private final String productId;
    private final String customerId;
    private final int rating;
    private final String comment;
    private final LocalDateTime createdAt;
    public Review(String id, String productId, String customerId, int rating, String comment) {
        this.id = Objects.requireNonNull(id);
        this.productId = Objects.requireNonNull(productId);
        this.customerId = Objects.requireNonNull(customerId);
        this.rating = rating;
        this.comment = comment == null ? "" : comment.trim();
        this.createdAt = LocalDateTime.now();
        validate();
    }
    public void validate() {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be between 1 and 5.");
    }
    public String getId() { return id; }
    public String getProductId() { return productId; }
    public String getCustomerId() { return customerId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
