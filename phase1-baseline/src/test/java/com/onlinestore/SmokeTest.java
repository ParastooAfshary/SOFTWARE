package com.onlinestore;

import com.onlinestore.model.*;
import com.onlinestore.service.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Dependency-free executable integration tests: run with java -ea com.onlinestore.SmokeTest. */
public class SmokeTest {
    private static int checks = 0;
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
    private static void fails(Runnable action, String message) {
        checks++;
        try { action.run(); }
        catch (IllegalArgumentException | IllegalStateException | SecurityException expected) { return; }
        throw new AssertionError("Expected failure: " + message);
    }
    private record App(UserService users, ProductService products, CartService carts, OrderService orders,
                       PaymentService payments, ReviewService reviews, SimulationControl simulation, String adminSession) { }
    private static App app() {
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        User admin = new User(UUID.randomUUID().toString(), "Admin", "admin@example.com", "09120000000",
                hasher.hash("Admin123!"), UserRole.ADMIN);
        UserService users = new UserService(admin, hasher);
        ProductService products = new ProductService(users,
                List.of(new Category("C1", "Books", ""), new Category("EMPTY", "Empty", "")),
                List.of(new Product("P1", "Java Book", "Intro book", new BigDecimal("100"), "C1", 5),
                        new Product("P2", "Java 2", "Second book", new BigDecimal("200"), "C1", 2)));
        CartService carts = new CartService(products, users);
        OrderService orders = new OrderService(carts, products, users, users);
        SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();
        PaymentService payments = new PaymentService(orders, gateway);
        return new App(users, products, carts, orders, payments, new ReviewService(orders), gateway,
                users.login("admin@example.com", "Admin123!").getId());
    }
    private static User signup(App a, String suffix) {
        User user = a.users.register("Student " + suffix, suffix + "@mail.com", "0912" + suffix, "testpass123");
        a.users.login(user.getEmail(), "testpass123");
        a.users.addAddress(user.getId(), new Address("A" + suffix, "Student", "09120000000",
                "Tehran", "Tehran", "Azadi", "1111111111"));
        return user;
    }
    public static void main(String[] args) {
        App a = app();
        User alice = signup(a, "1111111");
        User bob = signup(a, "2222222");
        check(new Address("A1", "N", "1", "P", "C", "S", "Z").equals(
                new Address("A2", "N", "1", "P", "C", "S", "Z")),
                "address equality uses values rather than storage ID");
        fails(() -> a.users.register("Again", alice.getEmail(), "09123334444", "password123"), "duplicate email");
        fails(() -> a.users.login(alice.getEmail(), "wrongPassword"), "wrong password");
        fails(() -> a.users.register("Bad", "bad", "09123339999", "password123"), "bad email");
        check(a.products.getProductsByCategory("EMPTY").isEmpty(), "empty category");
        check(a.products.searchProducts(new ProductFilter("no match", "", null, null)).isEmpty(), "no matches");
        check(a.products.searchProducts(new ProductFilter("java", "C1", new BigDecimal("90"),
                new BigDecimal("120"))).size() == 1, "search criteria");
        fails(() -> a.products.createProduct(a.users.login(alice.getEmail(), "testpass123").getId(),
                new Product("PX", "Invalid", "", BigDecimal.ONE, "C1", 1)), "admin required");
        fails(() -> a.products.updateStock(a.adminSession, "P1", -1), "negative stock");
        fails(() -> a.carts.addProduct(alice.getId(), "P1", 0), "nonpositive count");
        a.carts.addProduct(alice.getId(), "P1", 2);
        a.carts.addProduct(alice.getId(), "P1", 1);
        check(a.carts.getCart(alice.getId()).getItems().size() == 1, "cart not duplicated");
        check(a.carts.getCart(alice.getId()).getItems().get(0).getQuantity() == 3, "cart count sums");
        a.carts.removeProduct(alice.getId(), "p1", 1);
        check(a.carts.getCart(alice.getId()).getItems().get(0).getQuantity() == 2,
                "partial removal leaves remaining quantity");
        fails(() -> a.carts.removeProduct(alice.getId(), "p1", 0), "zero removal rejected");
        fails(() -> a.carts.removeProduct(alice.getId(), "p1", 3), "excess removal rejected");
        check(a.carts.getCart(alice.getId()).getItems().get(0).getQuantity() == 2,
                "failed removal leaves cart unchanged");
        a.carts.addProduct(alice.getId(), "p1", 1);
        check(a.products.getProduct("p1").getId().equals("P1"), "case-insensitive product lookup");
        fails(() -> a.carts.changeQuantity(alice.getId(), "P1", 6), "stock check");
        check(a.carts.getCart(alice.getId()).getItems().get(0).getQuantity() == 3, "failed change not applied");
        // Returned item must be detached: caller cannot mutate actual cart contents.
        a.carts.getCart(alice.getId()).getItems().get(0).changeQuantity(1);
        check(a.carts.getCart(alice.getId()).getItems().get(0).getQuantity() == 3, "defensive cart copy");
        fails(() -> a.orders.prepareOrder(alice.getId(), "not-my-address"), "address ownership");
        fails(() -> a.reviews.addReview(alice.getId(), "P1", 5, "good"), "must buy before reviewing");
        Order order = a.orders.prepareOrder(alice.getId(), "A1111111");
        check(a.carts.getCart(alice.getId()).isEmpty(), "cart cleared after checkout");
        check(order.getTotalAmount().compareTo(new BigDecimal("300")) == 0, "correct total");
        a.products.updateProduct(a.adminSession, "P1", "Java Book 2", "New", new BigDecimal("999"), "C1");
        check(order.getTotalAmount().compareTo(new BigDecimal("300")) == 0, "immutable order price snapshot");
        fails(() -> a.orders.getOrderForCustomer(bob.getId(), order.getId()), "cross-account order read");
        check(a.orders.getAllOrders(a.adminSession).size() == 1, "admin sees all orders");
        a.simulation.setNextOutcome("FAILED");
        Payment failed = a.payments.startPayment(alice.getId(), order.getId());
        check(failed.getStatus() == PaymentStatus.FAILED && order.getStatus() == OrderStatus.PAYMENT_FAILED,
                "failed payment not paid");
        a.simulation.setNextOutcome("UNVERIFIED");
        Payment unverified = a.payments.retryPayment(alice.getId(), order.getId());
        check(unverified.getStatus() == PaymentStatus.UNVERIFIED && order.getStatus() != OrderStatus.PAID,
                "unverified payment not paid");
        a.simulation.setNextOutcome("SUCCESS");
        Payment success = a.payments.retryPayment(alice.getId(), order.getId());
        check(success.getStatus() == PaymentStatus.SUCCESS && order.getStatus() == OrderStatus.PAID,
                "successful verified payment");
        check(!success.getId().equals(failed.getId()), "retry uses a new transaction");
        fails(() -> a.payments.retryPayment(alice.getId(), order.getId()), "cannot pay a paid order twice");
        fails(() -> a.reviews.addReview(bob.getId(), "P1", 5, "invalid"), "another user not buyer");
        fails(() -> a.reviews.addReview(alice.getId(), "P1", 6, "invalid"), "rating outside bounds");
        a.reviews.addReview(alice.getId(), "p1", 5, "Great");
        check(a.reviews.getProductReviews("P1").size() == 1, "valid purchased review");
        check(a.orders.filterOrdersByStatus(a.adminSession, OrderStatus.PAID).size() == 1, "admin status filter");
        Address original = order.getShippingAddress();
        a.users.updateAddress(alice.getId(), "A1111111", new Address("A1111111", "New",
                "09120000000", "Tehran", "Tehran", "New Street", "2222222222"));
        check(order.getShippingAddress().equals(original), "order address snapshot unaffected");
        a.products.deactivateProduct(a.adminSession, "P1");
        check(a.products.searchProducts(new ProductFilter("", "", null, null)).size() == 1,
                "deactivated product hidden");
        fails(() -> a.carts.addProduct(bob.getId(), "P1", 1), "deactivated product cannot be added");
        a.carts.addProduct(bob.getId(), "P2", 2);
        a.carts.removeProduct(bob.getId(), "p2", 2);
        check(a.carts.getCart(bob.getId()).isEmpty(), "removing exact quantity clears row");
        String token = a.users.requestPasswordReset(alice.getEmail());
        a.users.resetPassword(token, "newpassword123");
        fails(() -> a.users.resetPassword(token, "otherpassword123"), "single-use reset token");
        fails(() -> a.users.getProfile(alice.getId()), "reset invalidates all sessions");
        fails(() -> a.users.login(alice.getEmail(), "testpass123"), "old password no longer works");
        Session newSession = a.users.login(alice.getEmail(), "newpassword123");
        a.users.logout(newSession.getId());
        fails(() -> a.users.logout(newSession.getId()), "double logout");
        System.out.println("PASS: " + checks + " assertions / negative-path checks.");
    }
}
