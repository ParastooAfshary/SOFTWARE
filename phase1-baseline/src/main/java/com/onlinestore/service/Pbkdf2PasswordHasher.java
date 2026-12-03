package com.onlinestore.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

public final class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int HASH_ITERATIONS = 120_000;
    @Override public String hash(String password) {
        Objects.requireNonNull(password);
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] result = deriveKey(password, salt, HASH_ITERATIONS);
        return HASH_ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(result);
    }
    @Override public boolean verify(String candidate, String encoded) {
        try {
            String[] parts = encoded.split(":", -1);
            if (parts.length != 3) return false;
            int iterations = Integer.parseInt(parts[0]);
            if (iterations < 10_000 || iterations > 500_000) return false;
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            return MessageDigest.isEqual(deriveKey(candidate, salt, iterations), expected);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
    private static byte[] deriveKey(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (java.security.GeneralSecurityException ex) {
            throw new IllegalStateException("Password hashing unavailable.", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
