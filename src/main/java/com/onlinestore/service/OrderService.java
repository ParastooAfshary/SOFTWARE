package com.onlinestore.service;

import com.onlinestore.model.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class OrderService implements CustomerOrderReader, PaymentOrderAccess {
    private final Map<String, Order> orders;
    private final CartAccess cartService;
    private final ProductLookup productService;
    private final CustomerAccess userService;
    private final AdminAccess adminAccess;
    public OrderService(CartAccess cartService, ProductLookup productService, CustomerAccess userService, AdminAccess adminAccess) {
        this.adminAccess = Objects.requireNonNull(adminAccess);
        this.orders = new LinkedHashMap<>();
        this.cartService = Objects.requireNonNull(cartService);
        this.productService = Objects.requireNonNull(productService);
        this.userService = Objects.requireNonNull(userService);
    }
    public Order prepareOrder(String customerId, String addressId) {
        User user = userService.requireCustomer(customerId);
        Address address = user.getAddresses().stream().filter(a -> a.getId().equals(addressId))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Address not found in your account."));
        ShoppingCart cart = cartService.getCart(customerId);
        if (cart.isEmpty()) throw new IllegalArgumentException("Cart is empty.");
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            Product product = productService.getProduct(item.getProductId());
            if (!product.isAvailable(item.getQuantity()))
                throw new IllegalArgumentException("Product is inactive or stock changed: " + product.getName());
            orderItems.add(new OrderItem(product.getId(), product.getName(), product.getPrice(), item.getQuantity()));
        }
        Order order = new Order(UUID.randomUUID().toString(), customerId, orderItems, address);
        orders.put(order.getId(), order);
        cart.clear();
        return order;
    }
    public List<Order> getCustomerOrders(String customerId) {
        userService.requireCustomer(customerId);
        return orders.values().stream().filter(o -> o.getCustomerId().equals(customerId)).toList();
    }
    public Order getOrderForCustomer(String customerId, String orderId) {
        userService.requireCustomer(customerId);
        Order order = orders.get(orderId);
        if (order == null || !order.getCustomerId().equals(customerId))
            throw new SecurityException("Order unavailable for this customer.");
        return order;
    }
    public List<Order> getAllOrders(String adminSessionId) {
        adminAccess.requireAdmin(adminSessionId);
        return List.copyOf(orders.values());
    }
    public List<Order> filterOrdersByStatus(String adminSessionId, OrderStatus status) {
        adminAccess.requireAdmin(adminSessionId);
        Objects.requireNonNull(status);
        return orders.values().stream().filter(o -> o.getStatus() == status).toList();
    }
    public Order findOrderForPayment(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) throw new IllegalArgumentException("Order not found.");
        return order;
    }
    public Order getOrderForAdmin(String adminSessionId, String orderId) {
        adminAccess.requireAdmin(adminSessionId);
        Order order = orders.get(orderId);
        if (order == null) throw new IllegalArgumentException("Order not found.");
        return order;
    }
}
