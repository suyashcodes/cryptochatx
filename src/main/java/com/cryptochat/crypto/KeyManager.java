package com.cryptochat.crypto;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Key management system for handling encryption keys and key exchange
 * Supports session-based keys with automatic expiration
 */
public class KeyManager {
    
    private static final int DEFAULT_KEY_EXPIRY_HOURS = 24;
    private static final int MAX_KEYS_PER_SESSION = 10;
    
    private final Map<UUID, SessionKeyInfo> sessionKeys;
    private final SecureRandom secureRandom;
    
    /**
     * Internal class to store key information with metadata
     */
    private static class SessionKeyInfo {
        final SecretKey key;
        final LocalDateTime createdAt;
        final LocalDateTime expiresAt;
        final String keyHash;
        boolean isActive;
        
        SessionKeyInfo(SecretKey key, int expiryHours) {
            this.key = key;
            this.createdAt = LocalDateTime.now();
            this.expiresAt = createdAt.plusHours(expiryHours);
            this.keyHash = generateKeyHash(key);
            this.isActive = true;
        }
        
        boolean isExpired() {
            return LocalDateTime.now().isAfter(expiresAt);
        }
        
        boolean isValid() {
            return isActive && !isExpired();
        }
        
        private String generateKeyHash(SecretKey key) {
            return AESEncryption.generateMessageHash(
                Base64.getEncoder().encodeToString(key.getEncoded())
            );
        }
    }
    
    public KeyManager() {
        this.sessionKeys = new HashMap<>();
        this.secureRandom = new SecureRandom();
    }
    
    /**
     * Generate a new session key
     */
    public UUID generateSessionKey() {
        return generateSessionKey(DEFAULT_KEY_EXPIRY_HOURS);
    }
    
    /**
     * Generate a new session key with custom expiry
     */
    public UUID generateSessionKey(int expiryHours) {
        UUID sessionId = UUID.randomUUID();
        SecretKey key = AESEncryption.generateKey();
        SessionKeyInfo keyInfo = new SessionKeyInfo(key, expiryHours);
        
        sessionKeys.put(sessionId, keyInfo);
        
        // Clean up old keys to prevent memory leaks
        cleanupExpiredKeys();
        
        return sessionId;
    }
    
    /**
     * Import an existing key for a session
     */
    public UUID importSessionKey(SecretKey key) {
        return importSessionKey(key, DEFAULT_KEY_EXPIRY_HOURS);
    }
    
    /**
     * Import an existing key with custom expiry
     */
    public UUID importSessionKey(SecretKey key, int expiryHours) {
        UUID sessionId = UUID.randomUUID();
        SessionKeyInfo keyInfo = new SessionKeyInfo(key, expiryHours);
        
        sessionKeys.put(sessionId, keyInfo);
        return sessionId;
    }
    
    /**
     * Import key from Base64 string
     */
    public UUID importSessionKeyFromString(String keyString) {
        try {
            SecretKey key = new javax.crypto.spec.SecretKeySpec(
                Base64.getDecoder().decode(keyString), "AES"
            );
            return importSessionKey(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to import key from string", e);
        }
    }
    
    /**
     * Get encryption instance for a session
     */
    public AESEncryption getEncryption(UUID sessionId) {
        SessionKeyInfo keyInfo = sessionKeys.get(sessionId);
        if (keyInfo == null) {
            throw new IllegalArgumentException("Session key not found: " + sessionId);
        }
        
        if (!keyInfo.isValid()) {
            throw new IllegalStateException("Session key is expired or inactive: " + sessionId);
        }
        
        return new AESEncryption(keyInfo.key);
    }
    
    /**
     * Get key as Base64 string for sharing
     */
    public String getKeyAsString(UUID sessionId) {
        SessionKeyInfo keyInfo = sessionKeys.get(sessionId);
        if (keyInfo == null) {
            throw new IllegalArgumentException("Session key not found: " + sessionId);
        }
        
        if (!keyInfo.isValid()) {
            throw new IllegalStateException("Session key is expired or inactive: " + sessionId);
        }
        
        return Base64.getEncoder().encodeToString(keyInfo.key.getEncoded());
    }
    
    /**
     * Get key hash for verification
     */
    public String getKeyHash(UUID sessionId) {
        SessionKeyInfo keyInfo = sessionKeys.get(sessionId);
        if (keyInfo == null) {
            throw new IllegalArgumentException("Session key not found: " + sessionId);
        }
        
        return keyInfo.keyHash;
    }
    
    /**
     * Check if session key exists and is valid
     */
    public boolean isValidSession(UUID sessionId) {
        SessionKeyInfo keyInfo = sessionKeys.get(sessionId);
        return keyInfo != null && keyInfo.isValid();
    }
    
    /**
     * Extend session key expiry
     */
    public boolean extendSession(UUID sessionId, int additionalHours) {
        SessionKeyInfo keyInfo = sessionKeys.get(sessionId);
        if (keyInfo == null || !keyInfo.isActive) {
            return false;
        }
        
        // Create new key info with extended expiry
        SessionKeyInfo extendedKeyInfo = new SessionKeyInfo(keyInfo.key, 
            (int) ChronoUnit.HOURS.between(LocalDateTime.now(), keyInfo.expiresAt) + additionalHours);
        sessionKeys.put(sessionId, extendedKeyInfo);
        
        return true;
    }
    
    /**
     * Deactivate a session key
     */
    public boolean deactivateSession(UUID sessionId) {
        SessionKeyInfo keyInfo = sessionKeys.get(sessionId);
        if (keyInfo == null) {
            return false;
        }
        
        keyInfo.isActive = false;
        return true;
    }
    
    /**
     * Remove a session key completely
     */
    public boolean removeSession(UUID sessionId) {
        return sessionKeys.remove(sessionId) != null;
    }
    
    /**
     * Get session information
     */
    public Map<String, Object> getSessionInfo(UUID sessionId) {
        SessionKeyInfo keyInfo = sessionKeys.get(sessionId);
        if (keyInfo == null) {
            return null;
        }
        
        Map<String, Object> info = new HashMap<>();
        info.put("sessionId", sessionId.toString());
        info.put("createdAt", keyInfo.createdAt.toString());
        info.put("expiresAt", keyInfo.expiresAt.toString());
        info.put("isActive", keyInfo.isActive);
        info.put("isExpired", keyInfo.isExpired());
        info.put("isValid", keyInfo.isValid());
        info.put("keyHash", keyInfo.keyHash);
        
        return info;
    }
    
    /**
     * List all active sessions
     */
    public Map<UUID, Map<String, Object>> getActiveSessions() {
        Map<UUID, Map<String, Object>> activeSessions = new HashMap<>();
        
        for (Map.Entry<UUID, SessionKeyInfo> entry : sessionKeys.entrySet()) {
            if (entry.getValue().isValid()) {
                activeSessions.put(entry.getKey(), getSessionInfo(entry.getKey()));
            }
        }
        
        return activeSessions;
    }
    
    /**
     * Clean up expired keys
     */
    public int cleanupExpiredKeys() {
        int removedCount = 0;
        
        sessionKeys.entrySet().removeIf(entry -> {
            if (entry.getValue().isExpired()) {
                removedCount++;
                return true;
            }
            return false;
        });
        
        return removedCount;
    }
    
    /**
     * Generate a simple key exchange token
     */
    public String generateKeyExchangeToken(UUID sessionId) {
        SessionKeyInfo keyInfo = sessionKeys.get(sessionId);
        if (keyInfo == null || !keyInfo.isValid()) {
            throw new IllegalArgumentException("Invalid session for key exchange");
        }
        
        // Create a simple token with session ID and key hash
        String tokenData = sessionId.toString() + ":" + keyInfo.keyHash;
        return Base64.getEncoder().encodeToString(tokenData.getBytes());
    }
    
    /**
     * Verify key exchange token
     */
    public boolean verifyKeyExchangeToken(String token, UUID sessionId) {
        try {
            String tokenData = new String(Base64.getDecoder().decode(token));
            String[] parts = tokenData.split(":");
            
            if (parts.length != 2) {
                return false;
            }
            
            UUID tokenSessionId = UUID.fromString(parts[0]);
            String tokenKeyHash = parts[1];
            
            if (!tokenSessionId.equals(sessionId)) {
                return false;
            }
            
            SessionKeyInfo keyInfo = sessionKeys.get(sessionId);
            return keyInfo != null && keyInfo.keyHash.equals(tokenKeyHash);
            
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Generate a one-time pad for extra security
     */
    public String generateOneTimePad(int length) {
        byte[] pad = new byte[length];
        secureRandom.nextBytes(pad);
        return Base64.getEncoder().encodeToString(pad);
    }
    
    /**
     * Get statistics about key management
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        int totalKeys = sessionKeys.size();
        int activeKeys = 0;
        int expiredKeys = 0;
        
        for (SessionKeyInfo keyInfo : sessionKeys.values()) {
            if (keyInfo.isValid()) {
                activeKeys++;
            } else if (keyInfo.isExpired()) {
                expiredKeys++;
            }
        }
        
        stats.put("totalKeys", totalKeys);
        stats.put("activeKeys", activeKeys);
        stats.put("expiredKeys", expiredKeys);
        stats.put("inactiveKeys", totalKeys - activeKeys - expiredKeys);
        
        return stats;
    }
}