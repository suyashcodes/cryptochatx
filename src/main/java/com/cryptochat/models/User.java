package com.cryptochat.models;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * User model representing a chat participant
 */
public class User {
    private UUID id;
    private String username;
    private String email;
    private String passwordHash;
    private String publicKey;
    private LocalDateTime createdAt;
    private LocalDateTime lastActive;
    private boolean isOnline;
    
    // Constructors
    public User() {
        this.id = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
        this.lastActive = LocalDateTime.now();
        this.isOnline = false;
    }
    
    public User(String username, String email) {
        this();
        this.username = username;
        this.email = email;
    }
    
    public User(UUID id, String username, String email, String passwordHash) {
        this(username, email);
        this.id = id;
        this.passwordHash = passwordHash;
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getPublicKey() {
        return publicKey;
    }
    
    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getLastActive() {
        return lastActive;
    }
    
    public void setLastActive(LocalDateTime lastActive) {
        this.lastActive = lastActive;
    }
    
    public boolean isOnline() {
        return isOnline;
    }
    
    public void setOnline(boolean online) {
        isOnline = online;
    }
    
    // Utility methods
    public void updateLastActive() {
        this.lastActive = LocalDateTime.now();
    }
    
    public boolean isValidForRegistration() {
        return username != null && !username.trim().isEmpty() &&
               email != null && !email.trim().isEmpty() &&
               passwordHash != null && !passwordHash.trim().isEmpty();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id) &&
               Objects.equals(username, user.username);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, username);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", isOnline=" + isOnline +
                ", lastActive=" + lastActive +
                '}';
    }
    
    /**
     * Returns a safe string representation without sensitive data
     */
    public String toSafeString() {
        return "User{" +
                "username='" + username + '\'' +
                ", isOnline=" + isOnline +
                '}';
    }
}