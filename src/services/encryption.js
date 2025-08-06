/**
 * Encryption Service for Cryptochat X
 * Handles AES-256 encryption/decryption for secure messaging
 */

export class EncryptionService {
  constructor() {
    this.algorithm = 'AES-GCM';
    this.keyLength = 256;
  }

  /**
   * Generate a new encryption key for the user
   */
  async generateKey() {
    try {
      const key = await window.crypto.subtle.generateKey(
        {
          name: this.algorithm,
          length: this.keyLength,
        },
        true, // extractable
        ['encrypt', 'decrypt']
      );
      
      // Export key to store in user profile
      const exportedKey = await window.crypto.subtle.exportKey('jwk', key);
      return {
        key,
        exportedKey: JSON.stringify(exportedKey)
      };
    } catch (error) {
      console.error('Error generating encryption key:', error);
      throw error;
    }
  }

  /**
   * Import a key from stored JWK format
   */
  async importKey(jwkString) {
    try {
      const jwk = JSON.parse(jwkString);
      const key = await window.crypto.subtle.importKey(
        'jwk',
        jwk,
        {
          name: this.algorithm,
          length: this.keyLength,
        },
        true,
        ['encrypt', 'decrypt']
      );
      return key;
    } catch (error) {
      console.error('Error importing encryption key:', error);
      throw error;
    }
  }

  /**
   * Encrypt a message
   */
  async encryptMessage(message, key) {
    try {
      const encoder = new TextEncoder();
      const data = encoder.encode(message);
      
      // Generate a random IV for each message
      const iv = window.crypto.getRandomValues(new Uint8Array(12));
      
      const encrypted = await window.crypto.subtle.encrypt(
        {
          name: this.algorithm,
          iv: iv,
        },
        key,
        data
      );

      // Combine IV and encrypted data
      const encryptedArray = new Uint8Array(encrypted);
      const combined = new Uint8Array(iv.length + encryptedArray.length);
      combined.set(iv, 0);
      combined.set(encryptedArray, iv.length);

      // Convert to base64 for storage/transmission
      return btoa(String.fromCharCode(...combined));
    } catch (error) {
      console.error('Error encrypting message:', error);
      throw error;
    }
  }

  /**
   * Decrypt a message
   */
  async decryptMessage(encryptedMessage, key) {
    try {
      // Convert from base64
      const combined = new Uint8Array(
        atob(encryptedMessage).split('').map(char => char.charCodeAt(0))
      );

      // Extract IV and encrypted data
      const iv = combined.slice(0, 12);
      const encryptedData = combined.slice(12);

      const decrypted = await window.crypto.subtle.decrypt(
        {
          name: this.algorithm,
          iv: iv,
        },
        key,
        encryptedData
      );

      const decoder = new TextDecoder();
      return decoder.decode(decrypted);
    } catch (error) {
      console.error('Error decrypting message:', error);
      return '[Decryption Failed]';
    }
  }

  /**
   * Generate a session key for room-based encryption
   */
  async generateSessionKey() {
    const keyData = window.crypto.getRandomValues(new Uint8Array(32));
    const key = await window.crypto.subtle.importKey(
      'raw',
      keyData,
      { name: this.algorithm },
      true,
      ['encrypt', 'decrypt']
    );
    
    const exportedKey = await window.crypto.subtle.exportKey('jwk', key);
    return {
      key,
      sessionKey: JSON.stringify(exportedKey)
    };
  }

  /**
   * Simple key derivation for demo purposes
   */
  async deriveKeyFromPassword(password, salt) {
    const encoder = new TextEncoder();
    const passwordData = encoder.encode(password);
    const saltData = encoder.encode(salt);

    const baseKey = await window.crypto.subtle.importKey(
      'raw',
      passwordData,
      'PBKDF2',
      false,
      ['deriveBits', 'deriveKey']
    );

    const key = await window.crypto.subtle.deriveKey(
      {
        name: 'PBKDF2',
        salt: saltData,
        iterations: 100000,
        hash: 'SHA-256',
      },
      baseKey,
      { name: this.algorithm, length: 256 },
      true,
      ['encrypt', 'decrypt']
    );

    return key;
  }
}

// Export singleton instance
export const encryptionService = new EncryptionService();
