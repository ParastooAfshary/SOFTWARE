package com.onlinestore.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ShoppingCart {
    private final String id;
    private final String customerId;
    private final List<CartItem> items;
    public ShoppingCart(String id, String customerId) {
        this.id = Objects.requireNonNull(id);
        this.customerId = Objects.requireNonNull(customerId);
        this.items = new ArrayList<>();
    }
    public void addProduct(Product product, int quantity) {
        Objects.requireNonNull(product);
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        CartItem existing = findItem(product.getId());
        int required = existing == null ? quantity : Math.addExact(existing.getQuantity(), quantity);
        if (!product.isAvailable(required)) throw new IllegalArgumentException("Product is inactive or stock is insufficient.");
        if (existing == null) items.add(new CartItem(product.getId(), product.getName(), product.getPrice(), quantity));
        else existing.increaseQuantity(quantity);
    }
    public void changeQuantity(String productId, int quantity) {
        CartItem item = findItem(productId);
        if (item == null) throw new IllegalArgumentException("Product is not in cart.");
        item.changeQuantity(quantity);
    }
    /** Decreases quantity; removes the row only if all remaining units were requested. */
    public void removeProduct(String productId, int quantityToRemove) {
        if (quantityToRemove <= 0) throw new IllegalArgumentException("Removal quantity must be positive.");
        CartItem item = findItem(productId);
        if (item == null) throw new IllegalArgumentException("Product is not in cart.");
        if (quantityToRemove > item.getQuantity())
            throw new IllegalArgumentException("Cannot remove more units than the cart contains (" + item.getQuantity() + ").");
        if (quantityToRemove == item.getQuantity()) items.remove(item);
        else item.changeQuantity(item.getQuantity() - quantityToRemove);
    }
    public void removeProduct(String productId) {
        if (!items.removeIf(i -> i.getProductId().equals(productId)))
            throw new IllegalArgumentException("Product is not in cart.");
    }
    public void clear() { items.clear(); }
    public BigDecimal calculateSubtotal() {
        return items.stream().map(CartItem::calculateLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public boolean isEmpty() { return items.isEmpty(); }
    /** Defensive copies prevent external callers from changing cart quantities. */
    public List<CartItem> getItems() {
        return items.stream().map(i -> new CartItem(i.getProductId(), i.getProductName(), i.getUnitPrice(), i.getQuantity())).toList();
    }
    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    private CartItem findItem(String productId) {
        for (CartItem item : items) if (item.getProductId().equals(productId)) return item;
        return null;
    }
}
