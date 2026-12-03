package com.onlinestore.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class User {
    private final String id;
    private String fullName;
    private final String email;
    private String phone;
    private String passwordHash;
    private final UserRole role;
    private boolean active;
    private final List<Address> addresses;

    public User(String id, String fullName, String email, String phone, String passwordHash, UserRole role) {
        if (isBlank(id) || isBlank(fullName) || isBlank(email) || isBlank(phone) || isBlank(passwordHash))
            throw new IllegalArgumentException("Required user fields are missing.");
        this.id = id;
        this.fullName = fullName.trim();
        this.email = email.trim().toLowerCase(java.util.Locale.ROOT);
        this.phone = phone.trim();
        this.passwordHash = passwordHash;
        this.role = Objects.requireNonNull(role);
        this.active = true;
        this.addresses = new ArrayList<>();
    }
    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
    public void updateProfile(String fullName, String phone) {
        if (isBlank(fullName) || isBlank(phone)) throw new IllegalArgumentException("Name and phone are required.");
        this.fullName = fullName.trim();
        this.phone = phone.trim();
    }
    public void changePassword(String passwordHash) {
        if (isBlank(passwordHash)) throw new IllegalArgumentException("Password hash is required.");
        this.passwordHash = passwordHash;
    }
    public void addAddress(Address address) {
        Objects.requireNonNull(address);
        if (addresses.stream().anyMatch(a -> a.getId().equals(address.getId())))
            throw new IllegalArgumentException("Address ID already exists.");
        addresses.add(address);
    }
    public void updateAddress(String addressId, Address address) {
        Objects.requireNonNull(address);
        for (int i = 0; i < addresses.size(); i++) {
            if (addresses.get(i).getId().equals(addressId)) {
                if (!addressId.equals(address.getId())) throw new IllegalArgumentException("Address ID cannot change.");
                addresses.set(i, address);
                return;
            }
        }
        throw new IllegalArgumentException("Address not found.");
    }
    public void removeAddress(String addressId) {
        if (!addresses.removeIf(a -> a.getId().equals(addressId)))
            throw new IllegalArgumentException("Address not found.");
    }
    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPasswordHash() { return passwordHash; }
    public UserRole getRole() { return role; }
    public boolean isActive() { return active; }
    public List<Address> getAddresses() { return List.copyOf(addresses); }
}
