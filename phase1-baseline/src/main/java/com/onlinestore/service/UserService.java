package com.onlinestore.service;

import com.onlinestore.model.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** Authentication, user accounts, sessions and password reset; all storage is in-memory. */
public class UserService implements CustomerAccess, AdminAccess {
    private final Map<String, User> users;
    private final Map<String, Session> sessions;
    private final Map<String, PasswordResetToken> resetTokens;
    private final PasswordHasher passwordHasher;

    public UserService(User initialAdmin, PasswordHasher passwordHasher) {
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.users = new LinkedHashMap<>();
        this.sessions = new LinkedHashMap<>();
        this.resetTokens = new LinkedHashMap<>();
        if (initialAdmin != null) {
            if (initialAdmin.getRole() != UserRole.ADMIN) throw new IllegalArgumentException("Initial user must be admin.");
            users.put(initialAdmin.getId(), initialAdmin);
        }
    }

    public User register(String fullName, String email, String phone, String password) {
        AccountValidation.validateEmail(email);
        AccountValidation.validatePhone(phone);
        AccountValidation.validatePassword(password);
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Name required.");
        if (findByIdentifier(email) != null || findByIdentifier(phone) != null)
            throw new IllegalArgumentException("Email or phone already exists.");
        User user = new User(UUID.randomUUID().toString(), fullName, email, phone,
                passwordHasher.hash(password), UserRole.CUSTOMER);
        users.put(user.getId(), user);
        return user;
    }
    public Session login(String identifier, String password) {
        User user = findByIdentifier(identifier);
        if (user == null || !user.isActive() || password == null || !passwordHasher.verify(password, user.getPasswordHash()))
            throw new IllegalArgumentException("Incorrect credentials.");
        Session session = new Session(UUID.randomUUID().toString(), user.getId());
        sessions.put(session.getId(), session);
        return session;
    }
    public void logout(String sessionId) {
        Session session = sessions.get(sessionId);
        if (session == null || !session.isActive()) throw new IllegalArgumentException("Session is invalid.");
        session.invalidate();
    }
    /** A CLI demonstration prints this token; production systems would deliver it securely. */
    public String requestPasswordReset(String identifier) {
        User user = findByIdentifier(identifier);
        if (user == null || !user.isActive()) throw new IllegalArgumentException("Account not found.");
        String token = UUID.randomUUID().toString();
        resetTokens.put(token, new PasswordResetToken(token, user.getId(), LocalDateTime.now().plusMinutes(15)));
        return token;
    }
    public void resetPassword(String token, String newPassword) {
        AccountValidation.validatePassword(newPassword);
        PasswordResetToken resetToken = resetTokens.get(token);
        if (resetToken == null || !resetToken.isValid(LocalDateTime.now()))
            throw new IllegalArgumentException("Reset token is invalid or expired.");
        User user = users.get(resetToken.getUserId());
        user.changePassword(passwordHasher.hash(newPassword));
        resetToken.markUsed();
        for (Session session : sessions.values()) {
            if (session.getUserId().equals(user.getId())) session.invalidate();
        }
    }
    public User getProfile(String userId) { return requireActiveUser(userId); }
    public void updateProfile(String userId, String fullName, String phone) {
        User user = requireActiveUser(userId);
        AccountValidation.validatePhone(phone);
        for (User candidate : users.values()) {
            if (!candidate.getId().equals(userId) && candidate.getPhone().equals(phone.trim()))
                throw new IllegalArgumentException("Phone already exists.");
        }
        user.updateProfile(fullName, phone);
    }
    public void addAddress(String userId, Address address) { requireActiveUser(userId).addAddress(address); }
    public void updateAddress(String userId, String addressId, Address address) {
        requireActiveUser(userId).updateAddress(addressId, address);
    }
    public void removeAddress(String userId, String addressId) { requireActiveUser(userId).removeAddress(addressId); }
    public User requireAdmin(String sessionId) {
        Session session = sessions.get(sessionId);
        if (session == null || !session.isActive()) throw new SecurityException("Admin login required.");
        User user = users.get(session.getUserId());
        if (user == null || !user.isActive() || user.getRole() != UserRole.ADMIN)
            throw new SecurityException("Access denied: admin only.");
        return user;
    }
    /** Extra guard used by services accepting customerId instead of a session token. */
    public User requireCustomer(String customerId) {
        User user = requireActiveUser(customerId);
        if (user.getRole() != UserRole.CUSTOMER) throw new SecurityException("Customer account required.");
        return user;
    }
    private User requireActiveUser(String userId) {
        User user = users.get(userId);
        if (user == null || !user.isActive()) throw new SecurityException("User not available.");
        boolean hasSession = sessions.values().stream()
                .anyMatch(s -> s.isActive() && s.getUserId().equals(userId));
        if (!hasSession) throw new SecurityException("Sign in first.");
        return user;
    }
    private User findByIdentifier(String identifier) {
        if (identifier == null) return null;
        String normalized = identifier.trim();
        return users.values().stream().filter(u -> u.getEmail().equalsIgnoreCase(normalized)
                || u.getPhone().equals(normalized)).findFirst().orElse(null);
    }
}
