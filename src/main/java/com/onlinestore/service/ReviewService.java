package com.onlinestore.service;

import com.onlinestore.model.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ReviewService {
    private final Map<String, Review> reviews;
    private final CustomerOrderReader orderService;
    public ReviewService(CustomerOrderReader orderService) {
        this.reviews = new LinkedHashMap<>();
        this.orderService = Objects.requireNonNull(orderService);
    }
    public Review addReview(String customerId, String productId, int rating, String comment) {
        String canonicalProductId = orderService.getCustomerOrders(customerId).stream()
                .filter(order -> order.getStatus() == OrderStatus.PAID)
                .flatMap(order -> order.getItems().stream())
                .filter(item -> item.getProductId().equalsIgnoreCase(productId.trim()))
                .map(OrderItem::getProductId)
                .findFirst().orElse(null);
        if (canonicalProductId == null) throw new SecurityException(
                "Only products from your successfully PAID orders can be reviewed. "
                + "Check Orders/Payments; creating an order alone does not count as a completed purchase.");
        Review review = new Review(UUID.randomUUID().toString(), canonicalProductId, customerId, rating, comment);
        reviews.put(review.getId(), review);
        return review;
    }
    public List<Review> getProductReviews(String productId) {
        return reviews.values().stream().filter(r -> r.getProductId().equalsIgnoreCase(productId)).toList();
    }
}
