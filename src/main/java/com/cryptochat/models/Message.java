package com.cryptochat.models;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Message model representing a chat message with encryption and steganography support
 */
public class Message {
    
    public enum MessageType {
        TEXT, STEGO, FILE, SYSTEM
    }
    
    public enum EncryptionMethod {
        AES_256("AES-256"),
        XOR("XOR"),
        NONE("NONE");
        
        private final String value;
        
        EncryptionMethod(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
    }
    
    private UUID id;
    private UUID sessionId;
    private UUID senderId;
    private String senderUsername;
    private MessageType messageType;
    private String encryptedContent;
    private String plainContent; // Only used locally, never stored
    private EncryptionMethod encryptionMethod;
    private boolean hasSteganography;
    private UUID stegoFileId;
    private String messageHash;
    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    
    // Constructors
    public Message() {
        this.id = UUID.randomUUID();
        this.sentAt = LocalDateTime.now();
        this.messageType = MessageType.TEXT;
        this.encryptionMethod = EncryptionMethod.AES_256;
        this.hasSteganography = false;
    }
    
    public Message(UUID sessionId, UUID senderId, String content) {
        this();
        this.sessionId = sessionId;
        this.senderId = senderId;
        this.plainContent = content;
    }
    
    public Message(UUID sessionId, UUID senderId, String senderUsername, String content) {
        this(sessionId, senderId, content);
        this.senderUsername = senderUsername;
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(UUID sessionId) {
        this.sessionId = sessionId;
    }
    
    public UUID getSenderId() {
        return senderId;
    }
    
    public void setSenderId(UUID senderId) {
        this.senderId = senderId;
    }
    
    public String getSenderUsername() {
        return senderUsername;
    }
    
    public void setSenderUsername(String senderUsername) {
        this.senderUsername = senderUsername;
    }
    
    public MessageType getMessageType() {
        return messageType;
    }
    
    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }
    
    public String getEncryptedContent() {
        return encryptedContent;
    }
    
    public void setEncryptedContent(String encryptedContent) {
        this.encryptedContent = encryptedContent;
    }
    
    public String getPlainContent() {
        return plainContent;
    }
    
    public void setPlainContent(String plainContent) {
        this.plainContent = plainContent;
    }
    
    public EncryptionMethod getEncryptionMethod() {
        return encryptionMethod;
    }
    
    public void setEncryptionMethod(EncryptionMethod encryptionMethod) {
        this.encryptionMethod = encryptionMethod;
    }
    
    public boolean hasSteganography() {
        return hasSteganography;
    }
    
    public void setHasSteganography(boolean hasSteganography) {
        this.hasSteganography = hasSteganography;
    }
    
    public UUID getStegoFileId() {
        return stegoFileId;
    }
    
    public void setStegoFileId(UUID stegoFileId) {
        this.stegoFileId = stegoFileId;
        this.hasSteganography = (stegoFileId != null);
    }
    
    public String getMessageHash() {
        return messageHash;
    }
    
    public void setMessageHash(String messageHash) {
        this.messageHash = messageHash;
    }
    
    public LocalDateTime getSentAt() {
        return sentAt;
    }
    
    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
    
    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }
    
    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
    
    public LocalDateTime getReadAt() {
        return readAt;
    }
    
    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }
    
    // Utility methods
    public boolean isDelivered() {
        return deliveredAt != null;
    }
    
    public boolean isRead() {
        return readAt != null;
    }
    
    public void markAsDelivered() {
        if (deliveredAt == null) {
            deliveredAt = LocalDateTime.now();
        }
    }
    
    public void markAsRead() {
        if (readAt == null) {
            readAt = LocalDateTime.now();
            markAsDelivered(); // Auto-mark as delivered when read
        }
    }
    
    public boolean isSystemMessage() {
        return messageType == MessageType.SYSTEM;
    }
    
    public boolean isEncrypted() {
        return encryptionMethod != EncryptionMethod.NONE && 
               encryptedContent != null && !encryptedContent.isEmpty();
    }
    
    /**
     * Creates a system message for notifications
     */
    public static Message createSystemMessage(UUID sessionId, String content) {
        Message message = new Message(sessionId, null, content);
        message.setMessageType(MessageType.SYSTEM);
        message.setEncryptionMethod(EncryptionMethod.NONE);
        message.setSenderUsername("System");
        return message;
    }
    
    /**
     * Creates a steganography message
     */
    public static Message createStegoMessage(UUID sessionId, UUID senderId, 
                                           String senderUsername, String content, UUID stegoFileId) {
        Message message = new Message(sessionId, senderId, senderUsername, content);
        message.setMessageType(MessageType.STEGO);
        message.setStegoFileId(stegoFileId);
        return message;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Message message = (Message) o;
        return Objects.equals(id, message.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", sessionId=" + sessionId +
                ", senderId=" + senderId +
                ", senderUsername='" + senderUsername + '\'' +
                ", messageType=" + messageType +
                ", encryptionMethod=" + encryptionMethod +
                ", hasSteganography=" + hasSteganography +
                ", sentAt=" + sentAt +
                ", isDelivered=" + isDelivered() +
                ", isRead=" + isRead() +
                '}';
    }
    
    /**
     * Returns a safe string representation for logging (no content)
     */
    public String toSafeString() {
        return "Message{" +
                "id=" + id +
                ", sender='" + senderUsername + '\'' +
                ", type=" + messageType +
                ", encrypted=" + isEncrypted() +
                ", stego=" + hasSteganography +
                ", sentAt=" + sentAt +
                '}';
    }
}