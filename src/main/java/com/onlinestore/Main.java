package com.onlinestore;

import com.onlinestore.cli.ShopCLI;
import com.onlinestore.model.*;
import com.onlinestore.service.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        User admin = new User(UUID.randomUUID().toString(), "Store Admin", "admin@example.com",
                "09120000000", hasher.hash("Admin123!"), UserRole.ADMIN);
        UserService users = new UserService(admin, hasher);
        List<Category> categories = List.of(
                new Category("electronics", "Electronics", "Electronic devices"),
                new Category("books", "Books", "Printed books"),
                new Category("fashion", "Fashion", "Clothes and accessories"));
        List<Product> products = List.of(
                new Product("P100", "Wireless Mouse", "Wireless computer mouse", new BigDecimal("450000"), "electronics", 20),
                new Product("P101", "USB-C Cable", "One-meter USB-C charging cable", new BigDecimal("150000"), "electronics", 35),
                new Product("P102", "Java Basics", "Introductory programming book", new BigDecimal("380000"), "books", 10),
                new Product("P103", "T-Shirt", "Cotton T-shirt", new BigDecimal("290000"), "fashion", 15),
                new Product("P104", "Mechanical Keyboard", "Compact mechanical keyboard", new BigDecimal("1850000"), "electronics", 12),
                new Product("P105", "Bluetooth Headphones", "Wireless over-ear headphones", new BigDecimal("2290000"), "electronics", 9),
                new Product("P106", "Laptop Stand", "Adjustable aluminum laptop stand", new BigDecimal("740000"), "electronics", 18),
                new Product("P107", "Power Bank", "10000 mAh portable charger", new BigDecimal("1250000"), "electronics", 13),
                new Product("P108", "Webcam", "Full HD USB webcam", new BigDecimal("1590000"), "electronics", 7),
                new Product("P109", "Python for Beginners", "Programming guide for Python", new BigDecimal("420000"), "books", 16),
                new Product("P110", "Algorithms Handbook", "Algorithms and data structures", new BigDecimal("570000"), "books", 14),
                new Product("P111", "Clean Code", "Programming best practices", new BigDecimal("630000"), "books", 8),
                new Product("P112", "Database Fundamentals", "Relational database textbook", new BigDecimal("520000"), "books", 11),
                new Product("P113", "Computer Networks", "Introduction to computer networks", new BigDecimal("680000"), "books", 6),
                new Product("P114", "Hoodie", "Warm cotton hoodie", new BigDecimal("890000"), "fashion", 22),
                new Product("P115", "Blue Jeans", "Classic denim jeans", new BigDecimal("1150000"), "fashion", 19),
                new Product("P116", "Sneakers", "Everyday comfortable sneakers", new BigDecimal("1790000"), "fashion", 10),
                new Product("P117", "Backpack", "Everyday backpack with laptop sleeve", new BigDecimal("980000"), "fashion", 17),
                new Product("P118", "Baseball Cap", "Adjustable cotton cap", new BigDecimal("250000"), "fashion", 28),
                new Product("P119", "Jacket", "Lightweight casual jacket", new BigDecimal("2100000"), "fashion", 9));
        ProductService productService = new ProductService(users, categories, products);
        CartService cartService = new CartService(productService, users);
        OrderService orderService = new OrderService(cartService, productService, users, users);
        SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();
        PaymentService paymentService = new PaymentService(orderService, gateway);
        ReviewService reviewService = new ReviewService(orderService);
        System.out.println("DEMO ADMIN: admin@example.com / Admin123!");
        new ShopCLI(new Scanner(System.in), users, productService, cartService,
                orderService, paymentService, reviewService, gateway).start();
    }
}
