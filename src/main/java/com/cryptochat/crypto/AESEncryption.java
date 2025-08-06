package com.cryptochat.crypto;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.security.SecureRandom;
import java.util.Base64;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * AES encryption utility for secure message encryption/decryption
 * Provides AES-256-CBC encryption with random IV for each encryption
 */
public class AESEncryption {
    
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int KEY_LENGTH = 256;
    private static final int IV_LENGTH = 16;
    
    private final SecretKey secretKey;
    private final SecureRandom secureRandom;
    
    /**
     * Constructor with existing key
     */
    public AESEncryption(SecretKey secretKey) {
        this.secretKey = secretKey;
        this.secureRandom = new SecureRandom();
    }
    
    /**
     * Constructor with password-based key derivation
     */
    public AESEncryption(String password) {
        this.secretKey = deriveKeyFromPassword(password);
        this.secureRandom = new SecureRandom();
    }
    
    /**
     * Generate a new random AES key
     */
    public static SecretKey generateKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
            keyGenerator.init(KEY_LENGTH);
            return keyGenerator.generateKey();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate AES key", e);
        }
    }
    
    /**
     * Derive AES key from password using SHA-256
     */
    public static SecretKey deriveKeyFromPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] keyBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(keyBytes, ALGORITHM);
        } catch (Exception e) {
            throw new RuntimeException("Failed to derive key from password", e);
        }
    }
    
    /**
     * Encrypt plaintext message
     * Returns Base64 encoded string with IV prepended
     */
    public String encrypt(String plaintext) {
        try {
            // Generate random IV
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            
            // Initialize cipher
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            
            // Encrypt the plaintext
            byte[] plaintextBytes = plaintext.getBytes(StandardCharsets.UTF_8);
            byte[] ciphertext = cipher.doFinal(plaintextBytes);
            
            // Combine IV and ciphertext
            byte[] combined = new byte[IV_LENGTH + ciphertext.length];
            System.arraycopy(iv, 0, combined, 0, IV_LENGTH);
            System.arraycopy(ciphertext, 0, combined, IV_LENGTH, ciphertext.length);
            
            // Return Base64 encoded result
            return Base64.getEncoder().encodeToString(combined);
            
        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }
    
    /**
     * Decrypt Base64 encoded ciphertext
     * Expects IV to be prepended to the ciphertext
     */
    public String decrypt(String encryptedText) {
        try {
            // Decode Base64
            byte[] combined = Base64.getDecoder().decode(encryptedText);
            
            if (combined.length < IV_LENGTH) {
                throw new IllegalArgumentException("Invalid encrypted text: too short");
            }
            
            // Extract IV and ciphertext
            byte[] iv = new byte[IV_LENGTH];
            byte[] ciphertext = new byte[combined.length - IV_LENGTH];
            System.arraycopy(combined, 0, iv, 0, IV_LENGTH);
            System.arraycopy(combined, IV_LENGTH, ciphertext, 0, ciphertext.length);
            
            // Initialize cipher
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            
            // Decrypt
            byte[] plaintextBytes = cipher.doFinal(ciphertext);
            return new String(plaintextBytes, StandardCharsets.UTF_8);
            
        } catch (Exception e) {
            throw new RuntimeException("Decryption failed", e);
        }
    }
    
    /**
     * Encrypt data for steganography (returns raw bytes)
     */
    public byte[] encryptBytes(byte[] data) {
        try {
            // Generate random IV
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            
            // Initialize cipher
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            
            // Encrypt the data
            byte[] ciphertext = cipher.doFinal(data);
            
            // Combine IV and ciphertext
            byte[] combined = new byte[IV_LENGTH + ciphertext.length];
            System.arraycopy(iv, 0, combined, 0, IV_LENGTH);
            System.arraycopy(ciphertext, 0, combined, IV_LENGTH, ciphertext.length);
            
            return combined;
            
        } catch (Exception e) {
            throw new RuntimeException("Byte encryption failed", e);
        }
    }
    
    /**
     * Decrypt raw bytes (for steganography)
     */
    public byte[] decryptBytes(byte[] encryptedData) {
        try {
            if (encryptedData.length < IV_LENGTH) {
                throw new IllegalArgumentException("Invalid encrypted data: too short");
            }
            
            // Extract IV and ciphertext
            byte[] iv = new byte[IV_LENGTH];
            byte[] ciphertext = new byte[encryptedData.length - IV_LENGTH];
            System.arraycopy(encryptedData, 0, iv, 0, IV_LENGTH);
            System.arraycopy(encryptedData, IV_LENGTH, ciphertext, 0, ciphertext.length);
            
            // Initialize cipher
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            
            // Decrypt
            return cipher.doFinal(ciphertext);
            
        } catch (Exception e) {
            throw new RuntimeException("Byte decryption failed", e);
        }
    }
    
    /**
     * Get the key as Base64 string for storage/transmission
     */
    public String getKeyAsString() {
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }
    
    /**
     * Create AESEncryption from Base64 key string
     */
    public static AESEncryption fromKeyString(String keyString) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(keyString);
            SecretKey key = new SecretKeySpec(keyBytes, ALGORITHM);
            return new AESEncryption(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create AESEncryption from key string", e);
        }
    }
    
    /**
     * Generate hash of the message for integrity verification
     */
    public static String generateMessageHash(String message) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hashBytes = digest.digest(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate message hash", e);
        }
    }
    
    /**
     * Verify message hash
     */
    public static boolean verifyMessageHash(String message, String expectedHash) {
        try {
            String actualHash = generateMessageHash(message);
            return actualHash.equals(expectedHash);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Simple XOR encryption for lightweight operations
     */
    public static class XORCipher {
        
        public static String encrypt(String plaintext, String key) {
            if (key == null || key.isEmpty()) {
                throw new IllegalArgumentException("Key cannot be null or empty");
            }
            
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < plaintext.length(); i++) {
                char plaintextChar = plaintext.charAt(i);
                char keyChar = key.charAt(i % key.length());
                char encryptedChar = (char) (plaintextChar ^ keyChar);
                result.append(encryptedChar);
            }
            
            return Base64.getEncoder().encodeToString(result.toString().getBytes(StandardCharsets.UTF_8));
        }
        
        public static String decrypt(String encryptedText, String key) {
            if (key == null || key.isEmpty()) {
                throw new IllegalArgumentException("Key cannot be null or empty");
            }
            
            try {
                byte[] decodedBytes = Base64.getDecoder().decode(encryptedText);
                String decodedText = new String(decodedBytes, StandardCharsets.UTF_8);
                
                StringBuilder result = new StringBuilder();
                for (int i = 0; i < decodedText.length(); i++) {
                    char encryptedChar = decodedText.charAt(i);
                    char keyChar = key.charAt(i % key.length());
                    char decryptedChar = (char) (encryptedChar ^ keyChar);
                    result.append(decryptedChar);
                }
                
                return result.toString();
            } catch (Exception e) {
                throw new RuntimeException("XOR decryption failed", e);
            }
        }
    }
}