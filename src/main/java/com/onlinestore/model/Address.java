package com.onlinestore.model;

import java.util.Objects;

/** Immutable address value; id only helps select a saved address. */
public final class Address {
    private final String id;
    private final String recipientName;
    private final String phone;
    private final String province;
    private final String city;
    private final String street;
    private final String postalCode;

    public Address(String id, String recipientName, String phone, String province,
                   String city, String street, String postalCode) {
        this.id = id;
        this.recipientName = recipientName;
        this.phone = phone;
        this.province = province;
        this.city = city;
        this.street = street;
        this.postalCode = postalCode;
        validate();
    }

    public void validate() {
        if (isBlank(id) || isBlank(recipientName) || isBlank(phone)
                || isBlank(province) || isBlank(city) || isBlank(street) || isBlank(postalCode)) {
            throw new IllegalArgumentException("Address fields must not be blank.");
        }
    }
    private static boolean isBlank(String value) { return value == null || value.isBlank(); }
    public String getId() { return id; }
    public String getRecipientName() { return recipientName; }
    public String getPhone() { return phone; }
    public String getProvince() { return province; }
    public String getCity() { return city; }
    public String getStreet() { return street; }
    public String getPostalCode() { return postalCode; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Address address)) return false;
        return Objects.equals(recipientName, address.recipientName)
                && Objects.equals(phone, address.phone)
                && Objects.equals(province, address.province)
                && Objects.equals(city, address.city)
                && Objects.equals(street, address.street)
                && Objects.equals(postalCode, address.postalCode);
    }
    @Override public int hashCode() {
        return Objects.hash(recipientName, phone, province, city, street, postalCode);
    }
    @Override public String toString() {
        return id + ": " + recipientName + " | " + province + ", " + city + ", " + street + " | " + postalCode;
    }
}
