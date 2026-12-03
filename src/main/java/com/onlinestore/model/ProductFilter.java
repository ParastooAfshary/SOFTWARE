package com.onlinestore.model;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

public final class ProductFilter {
    private final String keyword;
    private final String categoryId;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;
    public ProductFilter(String keyword, String categoryId, BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice != null && minPrice.signum() < 0 || maxPrice != null && maxPrice.signum() < 0
                || minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0)
            throw new IllegalArgumentException("Invalid price range.");
        this.keyword = keyword == null ? "" : keyword.trim();
        this.categoryId = categoryId == null ? "" : categoryId.trim();
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }
    public boolean matches(Product product) {
        if (product == null || !product.isActive()) return false;
        String text = (product.getName() + " " + product.getDescription()).toLowerCase(Locale.ROOT);
        return (keyword.isBlank() || text.contains(keyword.toLowerCase(Locale.ROOT)))
                && (categoryId.isBlank() || product.getCategoryId().equals(categoryId))
                && (minPrice == null || product.getPrice().compareTo(minPrice) >= 0)
                && (maxPrice == null || product.getPrice().compareTo(maxPrice) <= 0);
    }
    public String getKeyword() { return keyword; }
    public String getCategoryId() { return categoryId; }
    public BigDecimal getMinPrice() { return minPrice; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductFilter f)) return false;
        return keyword.equals(f.keyword) && categoryId.equals(f.categoryId)
                && Objects.equals(minPrice, f.minPrice) && Objects.equals(maxPrice, f.maxPrice);
    }
    @Override public int hashCode() { return Objects.hash(keyword, categoryId, minPrice, maxPrice); }
}
