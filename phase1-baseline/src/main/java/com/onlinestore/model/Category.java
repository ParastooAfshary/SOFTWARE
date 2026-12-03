package com.onlinestore.model;

public class Category {
    private final String id;
    private String name;
    private final String description;
    public Category(String id, String name, String description) {
        if (id == null || id.isBlank() || name == null || name.isBlank())
            throw new IllegalArgumentException("Category ID and name are required.");
        this.id = id; this.name = name.trim(); this.description = description == null ? "" : description;
    }
    public void rename(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Category name is required.");
        this.name = name.trim();
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}
