package com.onlinestore.service;

public interface PasswordHasher {
    String hash(String password);
    boolean verify(String candidate, String encoded);
}
