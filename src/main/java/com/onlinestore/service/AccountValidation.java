package com.onlinestore.service;

final class AccountValidation {
    private AccountValidation() {}
    static void validateEmail(String email) {
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Invalid email.");
    }
    static void validatePhone(String phone) {
        if (phone == null || !phone.trim().matches("^\\+?[0-9]{7,15}$"))
            throw new IllegalArgumentException("Phone must be 7-15 digits, optional leading +.");
    }
    static void validatePassword(String password) {
        if (password == null || password.length() < 8)
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
    }
}
