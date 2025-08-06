package com.cryptochat.models;

import java.time.LocalDateTime;
import java.util.*;

/**
 * ChatSession model representing a chat room with multiple participants
 */
public class ChatSession {
    private UUID id;
    private String sessionName;
    private UUID createdBy;
    private String creatorUsername;
    private String sessionKeyHash;
    private boolean isActive;
    private int maxParticipants;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Set<UUID> participantIds;
    private List<Message> messages;
    
    // Constructors
    public ChatSession() {
        this.id = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusHours(24); // Default 24 hour expiry
        this.isActive = true;
        this.maxParticipants = 10;
        this.participantIds = new HashSet<>();
        this.messages = new ArrayList<>();
        this.sessionName = "Untitled Chat";
    }
    
    public ChatSession(String sessionName, UUID createdBy) {
        this();
        this.sessionName = sessionName;
        this.createdBy = createdBy;
        this.participantIds.add(createdBy); // Creator is automatically a participant
    }
    
    public ChatSession(String sessionName, UUID createdBy, String creatorUsername) {
        this(sessionName, createdBy);
        this.creatorUsername = creatorUsername;
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getSessionName() {
        return sessionName;
    }
    
    public void setSessionName(String sessionName) {
        this.sessionName = sessionName;
    }
    
    public UUID getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getCreatorUsername() {
        return creatorUsername;
    }
    
    public void setCreatorUsername(String creatorUsername) {
        this.creatorUsername = creatorUsername;
    }
    
    public String getSessionKeyHash() {
        return sessionKeyHash;
    }
    
    public void setSessionKeyHash(String sessionKeyHash) {
        this.sessionKeyHash = sessionKeyHash;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public int getMaxParticipants() {
        return maxParticipants;
    }
    
    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public Set<UUID> getParticipantIds() {
        return new HashSet<>(participantIds);
    }
    
    public void setParticipantIds(Set<UUID> participantIds) {
        this.participantIds = new HashSet<>(participantIds);
    }
    
    public List<Message> getMessages() {
        return new ArrayList<>(messages);
    }
    
    public void setMessages(List<Message> messages) {
        this.messages = new ArrayList<>(messages);
    }
    
    // Participant management methods
    public boolean addParticipant(UUID userId) {
        if (participantIds.size() >= maxParticipants) {
            return false;
        }
        return participantIds.add(userId);
    }
    
    public boolean removeParticipant(UUID userId) {
        return participantIds.remove(userId);
    }
    
    public boolean hasParticipant(UUID userId) {
        return participantIds.contains(userId);
    }
    
    public int getParticipantCount() {
        return participantIds.size();
    }
    
    public boolean isFull() {
        return participantIds.size() >= maxParticipants;
    }
    
    public boolean isCreator(UUID userId) {
        return Objects.equals(createdBy, userId);
    }
    
    // Message management methods
    public void addMessage(Message message) {
        if (message != null && Objects.equals(message.getSessionId(), this.id)) {
            messages.add(message);
        }
    }
    
    public List<Message> getRecentMessages(int count) {
        if (messages.isEmpty()) {
            return new ArrayList<>();
        }
        
        int fromIndex = Math.max(0, messages.size() - count);
        return new ArrayList<>(messages.subList(fromIndex, messages.size()));
    }
    
    public List<Message> getMessagesSince(LocalDateTime since) {
        return messages.stream()
                .filter(msg -> msg.getSentAt().isAfter(since))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    // Session lifecycle methods
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    public void extendExpiry(int hours) {
        this.expiresAt = LocalDateTime.now().plusHours(hours);
    }
    
    public void deactivate() {
        this.isActive = false;
    }
    
    public void activate() {
        this.isActive = true;
        // Extend expiry when reactivating
        if (isExpired()) {
            extendExpiry(24);
        }
    }
    
    // Utility methods
    public boolean canAcceptNewParticipants() {
        return isActive && !isExpired() && !isFull();
    }
    
    public long getAgeInHours() {
        return java.time.Duration.between(createdAt, LocalDateTime.now()).toHours();
    }
    
    public long getTimeUntilExpiryInHours() {
        if (isExpired()) {
            return 0;
        }
        return java.time.Duration.between(LocalDateTime.now(), expiresAt).toHours();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatSession that = (ChatSession) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "ChatSession{" +
                "id=" + id +
                ", sessionName='" + sessionName + '\'' +
                ", createdBy=" + createdBy +
                ", creatorUsername='" + creatorUsername + '\'' +
                ", isActive=" + isActive +
                ", participantCount=" + getParticipantCount() +
                ", maxParticipants=" + maxParticipants +
                ", messageCount=" + messages.size() +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", isExpired=" + isExpired() +
                '}';
    }
    
    /**
     * Returns a safe string representation for public display
     */
    public String toPublicString() {
        return "ChatSession{" +
                "name='" + sessionName + '\'' +
                ", creator='" + creatorUsername + '\'' +
                ", participants=" + getParticipantCount() + "/" + maxParticipants +
                ", active=" + isActive +
                ", age=" + getAgeInHours() + "h" +
                '}';
    }
}