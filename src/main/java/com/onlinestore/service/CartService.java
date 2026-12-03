package com.onlinestore.service;

import com.onlinestore.model.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class CartService implements CartAccess {
    private final Map<String, ShoppingCart> carts;
    private final ProductLookup productService;
    private final CustomerAccess userService;
    public CartService(ProductLookup productService, CustomerAccess userService) {
        this.carts = new LinkedHashMap<>();
        this.productService = Objects.requireNonNull(productService);
        this.userService = Objects.requireNonNull(userService);
    }
    public ShoppingCart getCart(String customerId) {
        userService.requireCustomer(customerId);
        return carts.computeIfAbsent(customerId, id -> new ShoppingCart(UUID.randomUUID().toString(), id));
    }
    public void addProduct(String customerId, String productId, int quantity) {
        Product product = productService.getProduct(productId);
        getCart(customerId).addProduct(product, quantity);
    }
    public void changeQuantity(String customerId, String productId, int quantity) {
        ShoppingCart cart = getCart(customerId);
        Product product = productService.getProduct(productId);
        if (!cart.getItems().stream().anyMatch(item -> item.getProductId().equals(product.getId())))
            throw new IllegalArgumentException("Product is not in cart.");
        if (!product.isAvailable(quantity)) throw new IllegalArgumentException("Invalid quantity or insufficient stock.");
        cart.changeQuantity(product.getId(), quantity);
    }
    public void removeProduct(String customerId, String productId, int quantityToRemove) {
        Product product = productService.getProduct(productId);
        getCart(customerId).removeProduct(product.getId(), quantityToRemove);
    }
    // Kept for compatibility with existing project clients; the CLI uses the quantity-aware overload.
    public void removeProduct(String customerId, String productId) { getCart(customerId).removeProduct(productId); }
    public void clearCart(String customerId) { getCart(customerId).clear(); }
}
