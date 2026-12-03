package com.onlinestore.cli;

import com.onlinestore.model.*;
import com.onlinestore.service.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.UUID;

/** Terminal interaction only; business rules are implemented in Model and Service. */
public class ShopCLI {
    private final Scanner scanner;
    private final UserService userService;
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final SimulationControl simulationControl;
    private final ReviewService reviewService;
    private Session currentSession;

    public ShopCLI(Scanner scanner, UserService userService, ProductService productService,
                   CartService cartService, OrderService orderService, PaymentService paymentService,
                   ReviewService reviewService, SimulationControl simulationControl) {
        this.simulationControl = java.util.Objects.requireNonNull(simulationControl);
        this.scanner = scanner;
        this.userService = userService;
        this.productService = productService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.reviewService = reviewService;
    }
    public void start() {
        System.out.println("==== Online Store (In-Memory Java CLI) ====");
        System.out.println("All IDs and prices are demonstration values. Data resets after exit.");
        while (true) {
            try {
                if (currentSession == null || !currentSession.isActive()) showGuestMenu();
                else if (userService.getProfile(currentSession.getUserId()).getRole() == UserRole.ADMIN) showAdminMenu();
                else showCustomerMenu();
            } catch (NoSuchElementException end) {
                System.out.println("\nInput ended; goodbye.");
                return;
            } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
    public void showGuestMenu() {
        System.out.println("\nGUEST: 1 Register | 2 Login | 3 Reset password | 4 Catalog | 0 Exit");
        switch (readChoice()) {
            case 0 -> { System.out.println("Goodbye!"); System.exit(0); }
            case 1 -> handleRegistration();
            case 2 -> handleLogin();
            case 3 -> handlePasswordReset();
            case 4 -> handleCatalog();
            default -> System.out.println("Unknown option.");
        }
    }
    public void showCustomerMenu() {
        System.out.println("\nCUSTOMER: 1 Profile | 2 Addresses | 3 Catalog | 4 Cart | 5 Checkout");
        System.out.println("          6 Payments | 7 Orders | 8 Reviews | 0 Logout");
        switch (readChoice()) {
            case 0 -> handleLogout();
            case 1 -> handleProfile();
            case 2 -> handleAddresses();
            case 3 -> handleCatalog();
            case 4 -> handleCart();
            case 5 -> handleCheckout();
            case 6 -> handlePayments();
            case 7 -> handleOrderHistory();
            case 8 -> handleReviews();
            default -> System.out.println("Unknown option.");
        }
    }
    public void showAdminMenu() {
        System.out.println("\nADMIN: 1 Catalog | 2 Manage products | 3 Manage orders | 0 Logout");
        switch (readChoice()) {
            case 0 -> handleLogout();
            case 1 -> handleCatalog();
            case 2 -> handleAdminProducts();
            case 3 -> handleAdminOrders();
            default -> System.out.println("Unknown option.");
        }
    }
    public void handleRegistration() {
        User u = userService.register(prompt("Full name"), prompt("Email"), prompt("Phone (digits)"), prompt("Password (8+ characters)"));
        System.out.println("Registered. User ID: " + u.getId() + " | Please log in.");
    }
    public void handleLogin() {
        currentSession = userService.login(prompt("Email or phone"), prompt("Password"));
        System.out.println("Logged in as " + userService.getProfile(currentSession.getUserId()).getFullName());
    }
    public void handleLogout() {
        userService.logout(currentSession.getId());
        currentSession = null;
        System.out.println("Logged out.");
    }
    public void handleProfile() {
        User u = userService.getProfile(currentUserId());
        System.out.println("Name: " + u.getFullName() + " | Email: " + u.getEmail() + " | Phone: " + u.getPhone());
        if (readInt("Edit? 1 Yes / 0 No") == 1) {
            userService.updateProfile(u.getId(), prompt("New full name"), prompt("New phone"));
            System.out.println("Profile updated.");
        }
    }
    public void handleAddresses() {
        User u = userService.getProfile(currentUserId());
        System.out.println("\nYour addresses:");
        if (u.getAddresses().isEmpty()) System.out.println("No addresses yet.");
        u.getAddresses().forEach(System.out::println);
        int option = readInt("1 Add | 2 Update | 3 Remove | 0 Back");
        switch (option) {
            case 1 -> { userService.addAddress(u.getId(), readAddress(UUID.randomUUID().toString())); System.out.println("Address added."); }
            case 2 -> { String id = prompt("Address ID to update"); userService.updateAddress(u.getId(), id, readAddress(id)); System.out.println("Address updated."); }
            case 3 -> { userService.removeAddress(u.getId(), prompt("Address ID to remove")); System.out.println("Address removed."); }
            default -> { }
        }
    }
    public void handleCatalog() {
        System.out.println("\nAvailable products by category:");
        for (Category category : productService.getCategories()) {
            List<Product> categoryProducts = productService.getProductsByCategory(category.getId());
            System.out.println("\n[" + category.getName() + "]  ID: " + category.getId()
                    + "  (" + categoryProducts.size() + " products)");
            printProducts(categoryProducts);
        }
        System.out.println("\nSearch filters are optional. Press ENTER to skip any filter.");
        String keyword = prompt("Keyword (press Enter for all products)");
        String categoryInput = prompt("Category name or ID (e.g. Fashion/fashion; Enter = all)");
        String categoryId = categoryInput;
        if (!categoryInput.isBlank()) {
            categoryId = productService.getCategories().stream()
                    .filter(c -> c.getName().equalsIgnoreCase(categoryInput) || c.getId().equalsIgnoreCase(categoryInput))
                    .map(Category::getId).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown category. Use one of the listed names or IDs."));
        }
        BigDecimal min = optionalMoney("Minimum price (blank = any)");
        BigDecimal max = optionalMoney("Maximum price (blank = any)");
        List<Product> products = productService.searchProducts(new ProductFilter(keyword, categoryId, min, max));
        printProducts(products);
        if (products.isEmpty()) return;
        String id = prompt("Product ID for details (blank = back)");
        if (id.isBlank()) return;
        Product product = productService.getProduct(id);
        if (!product.isActive()) throw new IllegalArgumentException("Product is unavailable.");
        printProduct(product);
        List<Review> reviews = reviewService.getProductReviews(id);
        if (reviews.isEmpty()) System.out.println("No reviews yet.");
        for (Review review : reviews) System.out.println("Rating " + review.getRating() + "/5: " + review.getComment());
        if (currentSession != null && currentSession.isActive()
                && userService.getProfile(currentUserId()).getRole() == UserRole.CUSTOMER) {
            if (readInt("Add to cart? 1 Yes / 0 No") == 1) {
                cartService.addProduct(currentUserId(), id, readInt("Quantity"));
                System.out.println("Added to cart.");
            }
        }
    }
    public void handleCart() {
        ShoppingCart cart = cartService.getCart(currentUserId());
        printCart(cart);
        int option = readInt("1 Add | 2 Change quantity | 3 Remove | 4 Clear | 0 Back");
        switch (option) {
            case 1 -> { cartService.addProduct(currentUserId(), prompt("Product ID"), readInt("Quantity")); System.out.println("Added."); }
            case 2 -> { cartService.changeQuantity(currentUserId(), prompt("Product ID"), readInt("New positive quantity")); System.out.println("Updated."); }
            case 3 -> {
                String productId = prompt("Product ID to reduce/remove");
                Product product = productService.getProduct(productId);
                CartItem cartItem = cart.getItems().stream()
                        .filter(i -> i.getProductId().equals(product.getId())).findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Product is not in cart."));
                System.out.println("Current quantity: " + cartItem.getQuantity());
                int count = readInt("How many units to remove?");
                cartService.removeProduct(currentUserId(), product.getId(), count);
                System.out.println("Removed " + count + " unit(s); remaining: "
                        + (cartItem.getQuantity() - count));
            }
            case 4 -> { cartService.clearCart(currentUserId()); System.out.println("Cart cleared."); }
            default -> { }
        }
    }
    public void handleCheckout() {
        printCart(cartService.getCart(currentUserId()));
        List<Address> addresses = userService.getProfile(currentUserId()).getAddresses();
        if (addresses.isEmpty()) { System.out.println("Please add a shipping address first."); return; }
        addresses.forEach(System.out::println);
        String addressId = prompt("Select address ID");
        Order order = orderService.prepareOrder(currentUserId(), addressId);
        System.out.println("Order created: " + order.getId() + " | Total: " + order.getTotalAmount());
        System.out.println("Cart cleared. COPY the Order ID above. Open Payments to pay for this order.");
    }
    public void handlePayments() {
        List<Order> orders = orderService.getCustomerOrders(currentUserId());
        printOrders(orders);
        if (orders.isEmpty()) return;
        System.out.println("The Order IDs above were created by Checkout. Only PENDING_PAYMENT / PAYMENT_FAILED orders can be paid.");
        String orderId = prompt("Copy an Order ID from the list above (blank = back)");
        if (orderId.isBlank()) return;
        Order order = orderService.getOrderForCustomer(currentUserId(), orderId);
        if (order.getStatus() == OrderStatus.PAID) { System.out.println("Order already paid."); return; }
        int simulation = readInt("Simulate: 1 Success | 2 Failed | 3 Unverified");
        String outcome = switch (simulation) { case 1 -> "SUCCESS"; case 2 -> "FAILED"; case 3 -> "UNVERIFIED"; default -> throw new IllegalArgumentException("Invalid simulation choice."); };
        simulationControl.setNextOutcome(outcome);
        Payment payment = order.getStatus() == OrderStatus.PAYMENT_FAILED
                ? paymentService.retryPayment(currentUserId(), orderId)
                : paymentService.startPayment(currentUserId(), orderId);
        System.out.println("Payment ID: " + payment.getId() + " | Payment: " + payment.getStatus()
                + " | Order: " + order.getStatus());
    }
    public void handleOrderHistory() {
        List<Order> orders = orderService.getCustomerOrders(currentUserId());
        printOrders(orders);
        if (orders.isEmpty()) return;
        String id = prompt("Order ID for details (blank = back)");
        if (!id.isBlank()) printOrderDetails(orderService.getOrderForCustomer(currentUserId(), id));
    }
    public void handleReviews() {
        List<Order> paidOrders = orderService.getCustomerOrders(currentUserId()).stream()
                .filter(order -> order.getStatus() == OrderStatus.PAID).toList();
        if (paidOrders.isEmpty()) {
            System.out.println("You have no paid orders. Finish a successful payment before writing a review.");
            return;
        }
        System.out.println("Products eligible for a review (from your PAID orders):");
        paidOrders.stream().flatMap(order -> order.getItems().stream())
                .map(item -> item.getProductId() + " | " + item.getProductName())
                .distinct().forEach(System.out::println);
        String productId = prompt("Product ID to review (case-insensitive)");
        int rating = readInt("Rating (1-5)");
        Review review = reviewService.addReview(currentUserId(), productId, rating, prompt("Comment"));
        System.out.println("Review submitted: " + review.getId());
    }
    public void handleAdminProducts() {
        System.out.println("1 List | 2 Create | 3 Edit | 4 Deactivate | 5 Update stock | 0 Back");
        int option = readChoice();
        String sessionId = currentSession.getId();
        switch (option) {
            case 1 -> printProducts(productService.searchProducts(new ProductFilter("", "", null, null)));
            case 2 -> {
                Product product = new Product(UUID.randomUUID().toString(), prompt("Name"), prompt("Description"),
                        money("Price"), prompt("Category ID"), readInt("Stock"));
                productService.createProduct(sessionId, product);
                System.out.println("Created product ID: " + product.getId());
            }
            case 3 -> {
                String id = prompt("Product ID");
                productService.updateProduct(sessionId, id, prompt("New name"), prompt("Description"),
                        money("New price"), prompt("Category ID"));
                System.out.println("Product updated.");
            }
            case 4 -> { productService.deactivateProduct(sessionId, prompt("Product ID")); System.out.println("Deactivated."); }
            case 5 -> { productService.updateStock(sessionId, prompt("Product ID"), readInt("New stock")); System.out.println("Stock updated."); }
            default -> { }
        }
    }
    public void handleAdminOrders() {
        System.out.println("1 All orders | 2 Filter by status | 3 Order details | 0 Back");
        String sessionId = currentSession.getId();
        switch (readChoice()) {
            case 1 -> printOrders(orderService.getAllOrders(sessionId));
            case 2 -> {
                OrderStatus status = OrderStatus.valueOf(prompt("PENDING_PAYMENT / PAID / PAYMENT_FAILED").toUpperCase());
                printOrders(orderService.filterOrdersByStatus(sessionId, status));
            }
            case 3 -> printOrderDetails(orderService.getOrderForAdmin(sessionId, prompt("Order ID")));
            default -> { }
        }
    }
    public int readChoice() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException ex) { return -1; }
    }
    private String currentUserId() {
        if (currentSession == null || !currentSession.isActive()) throw new SecurityException("Login required.");
        return currentSession.getUserId();
    }
    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }
    private int readInt(String label) {
        try { return Integer.parseInt(prompt(label)); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Please enter a whole number."); }
    }
    private BigDecimal money(String label) {
        try { return new BigDecimal(prompt(label)); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Please enter a valid amount."); }
    }
    private BigDecimal optionalMoney(String label) {
        String input = prompt(label);
        if (input.isBlank()) return null;
        try { return new BigDecimal(input); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Please enter a valid amount."); }
    }
    private Address readAddress(String id) {
        return new Address(id, prompt("Recipient"), prompt("Phone"), prompt("Province"),
                prompt("City"), prompt("Street / details"), prompt("Postal code"));
    }
    private void handlePasswordReset() {
        String token = userService.requestPasswordReset(prompt("Registered email or phone"));
        System.out.println("DEMO ONLY - reset token: " + token);
        if (readInt("Use token now? 1 Yes / 0 No") == 1) {
            userService.resetPassword(prompt("Reset token"), prompt("New password"));
            currentSession = null;
            System.out.println("Password changed. Please sign in again.");
        }
    }
    private void printProducts(List<Product> products) {
        if (products.isEmpty()) { System.out.println("No matching products."); return; }
        for (Product p : products) System.out.println(p.getId() + " | " + p.getName()
                + " | Category: " + p.getCategoryId() + " | Price: " + p.getPrice()
                + " | Stock: " + p.getStockQuantity());
    }
    private void printProduct(Product p) {
        System.out.println("\n" + p.getName() + " | " + p.getId() + "\n" + p.getDescription()
                + "\nPrice: " + p.getPrice() + " | Stock: " + p.getStockQuantity()
                + " | Category: " + p.getCategoryId());
    }
    private void printCart(ShoppingCart cart) {
        System.out.println("\nCart:");
        for (CartItem item : cart.getItems()) System.out.println(item.getProductId() + " | " + item.getProductName()
                + " | " + item.getQuantity() + " x " + item.getUnitPrice() + " = " + item.calculateLineTotal());
        System.out.println("Subtotal (captured when added, checkout rechecks price): " + cart.calculateSubtotal());
    }
    private void printOrders(List<Order> orders) {
        if (orders.isEmpty()) { System.out.println("No orders."); return; }
        for (Order o : orders) System.out.println(o.getId() + " | " + o.getStatus() + " | " + o.getTotalAmount());
    }
    private void printOrderDetails(Order order) {
        System.out.println("Order " + order.getId() + " | Customer: " + order.getCustomerId()
                + " | " + order.getStatus() + " | " + order.getCreatedAt());
        order.getItems().forEach(i -> System.out.println(i.getProductName() + " x" + i.getQuantity()
                + " @ " + i.getUnitPrice() + " = " + i.calculateLineTotal()));
        System.out.println("Shipping address: " + order.getShippingAddress());
        System.out.println("Total: " + order.getTotalAmount());
    }
}
