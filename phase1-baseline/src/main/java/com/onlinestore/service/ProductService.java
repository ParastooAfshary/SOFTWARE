package com.onlinestore.service;

import com.onlinestore.model.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ProductService implements ProductLookup {
    private final Map<String, Product> products;
    private final Map<String, Category> categories;
    private final AdminAccess userService;

    public ProductService(AdminAccess userService, List<Category> initialCategories, List<Product> initialProducts) {
        this.userService = Objects.requireNonNull(userService);
        this.products = new LinkedHashMap<>();
        this.categories = new LinkedHashMap<>();
        for (Category category : initialCategories) {
            if (categories.putIfAbsent(category.getId(), category) != null)
                throw new IllegalArgumentException("Duplicate category ID.");
        }
        for (Product product : initialProducts) {
            if (!categories.containsKey(product.getCategoryId())) throw new IllegalArgumentException("Unknown product category.");
            if (products.putIfAbsent(product.getId(), product) != null)
                throw new IllegalArgumentException("Duplicate product ID.");
        }
    }
    public List<Product> searchProducts(ProductFilter filter) {
        Objects.requireNonNull(filter);
        return products.values().stream().filter(filter::matches)
                .sorted(Comparator.comparing(Product::getName)).toList();
    }
    public List<Product> getProductsByCategory(String categoryId) {
        if (!categories.containsKey(categoryId)) throw new IllegalArgumentException("Category not found.");
        return searchProducts(new ProductFilter("", categoryId, null, null));
    }
    public Product getProduct(String productId) {
        Product product = products.get(productId);
        if (product == null && productId != null)
            product = products.values().stream().filter(p -> p.getId().equalsIgnoreCase(productId.trim()))
                    .findFirst().orElse(null);
        if (product == null) throw new IllegalArgumentException("Product not found.");
        return product;
    }
    public Product createProduct(String adminSessionId, Product product) {
        userService.requireAdmin(adminSessionId);
        Objects.requireNonNull(product);
        if (!categories.containsKey(product.getCategoryId())) throw new IllegalArgumentException("Category not found.");
        if (products.containsKey(product.getId())) throw new IllegalArgumentException("Duplicate product ID.");
        products.put(product.getId(), product);
        return product;
    }
    public void updateProduct(String adminSessionId, String productId, String name,
                              String description, BigDecimal price, String categoryId) {
        userService.requireAdmin(adminSessionId);
        if (!categories.containsKey(categoryId)) throw new IllegalArgumentException("Category not found.");
        getProduct(productId).updateDetails(name, description, price, categoryId);
    }
    public void deactivateProduct(String adminSessionId, String productId) {
        userService.requireAdmin(adminSessionId);
        getProduct(productId).deactivate();
    }
    public void updateStock(String adminSessionId, String productId, int quantity) {
        userService.requireAdmin(adminSessionId);
        getProduct(productId).adjustStock(quantity);
    }
    /** Read-only category list (seeded in Main); creation was not a required use case. */
    public List<Category> getCategories() { return List.copyOf(categories.values()); }
}
