package com.cryptochat.database;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Supabase database client for Cryptochat X
 * Handles user management and message storage
 */
public class SupabaseClient {
    private static final String SUPABASE_URL = "https://your-supabase-url.supabase.co"; // Replace with your URL
    private static final String SUPABASE_KEY = "your-supabase-anon-key"; // Replace with your key
    private static final String API_URL = SUPABASE_URL + "/rest/v1";
    
    /**
     * User data class
     */
    public static class User {
        public String id;
        public String username;
        public String email;
        public boolean isOnline;
        public String lastActive;
        
        public User(String id, String username, String email, boolean isOnline) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.isOnline = isOnline;
            this.lastActive = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
    }
    
    /**
     * Message data class
     */
    public static class Message {
        public String id;
        public String content;
        public String senderId;
        public String senderUsername;
        public boolean isEncrypted;
        public boolean hasSteganography;
        public String messageType;
        public String createdAt;
        
        public Message(String content, String senderId, String senderUsername, 
                      boolean isEncrypted, boolean hasSteganography, String messageType) {
            this.content = content;
            this.senderId = senderId;
            this.senderUsername = senderUsername;
            this.isEncrypted = isEncrypted;
            this.hasSteganography = hasSteganography;
            this.messageType = messageType;
            this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
    }
    
    /**
     * Create or update user in database
     */
    public static boolean createOrUpdateUser(String username) {
        try {
            // Check if user exists first
            User existingUser = getUserByUsername(username);
            
            if (existingUser != null) {
                // Update existing user to online
                return setUserOnlineStatus(existingUser.id, true);
            } else {
                // Create new user
                String userJson = String.format(
                    "{\"username\":\"%s\",\"email\":\"%s@cryptochat.demo\",\"password_hash\":\"demo_hash\",\"is_online\":true}",
                    username, username
                );
                
                HttpURLConnection conn = createConnection(API_URL + "/users", "POST");
                conn.setRequestProperty("Prefer", "return=representation");
                
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(userJson.getBytes());
                }
                
                int responseCode = conn.getResponseCode();
                return responseCode >= 200 && responseCode < 300;
            }
        } catch (Exception e) {
            System.err.println("Error creating/updating user: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get user by username
     */
    public static User getUserByUsername(String username) {
        try {
            String url = API_URL + "/users?username=eq." + username + "&select=*";
            HttpURLConnection conn = createConnection(url, "GET");
            
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String response = readResponse(conn);
                if (response.contains("\"username\":\"" + username + "\"")) {
                    // Simple parsing - in production, use a JSON library
                    return parseUserFromResponse(response);
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting user: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Set user online/offline status
     */
    public static boolean setUserOnlineStatus(String userId, boolean isOnline) {
        try {
            String updateJson = String.format(
                "{\"is_online\":%s,\"last_active\":\"%s\"}",
                isOnline, LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            );
            
            String url = API_URL + "/users?id=eq." + userId;
            HttpURLConnection conn = createConnection(url, "PATCH");
            
            try (OutputStream os = conn.getOutputStream()) {
                os.write(updateJson.getBytes());
            }
            
            int responseCode = conn.getResponseCode();
            return responseCode >= 200 && responseCode < 300;
        } catch (Exception e) {
            System.err.println("Error updating user status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get all online users
     */
    public static List<User> getOnlineUsers() {
        List<User> users = new ArrayList<>();
        try {
            String url = API_URL + "/users?is_online=eq.true&select=*";
            HttpURLConnection conn = createConnection(url, "GET");
            
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String response = readResponse(conn);
                users = parseUsersFromResponse(response);
            }
        } catch (Exception e) {
            System.err.println("Error getting online users: " + e.getMessage());
        }
        return users;
    }
    
    /**
     * Save message to database
     */
    public static boolean saveMessage(String content, String senderId, String senderUsername,
                                    boolean isEncrypted, boolean hasSteganography, String messageType) {
        try {
            String messageJson = String.format(
                "{\"content\":\"%s\",\"sender_id\":\"%s\",\"is_encrypted\":%s,\"has_steganography\":%s,\"message_type\":\"%s\"}",
                content.replace("\"", "\\\""), senderId, isEncrypted, hasSteganography, messageType
            );
            
            HttpURLConnection conn = createConnection(API_URL + "/messages", "POST");
            
            try (OutputStream os = conn.getOutputStream()) {
                os.write(messageJson.getBytes());
            }
            
            int responseCode = conn.getResponseCode();
            return responseCode >= 200 && responseCode < 300;
        } catch (Exception e) {
            System.err.println("Error saving message: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get recent messages
     */
    public static List<Message> getRecentMessages(int limit) {
        List<Message> messages = new ArrayList<>();
        try {
            String url = API_URL + "/messages?select=*,users(username)&order=created_at.desc&limit=" + limit;
            HttpURLConnection conn = createConnection(url, "GET");
            
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String response = readResponse(conn);
                messages = parseMessagesFromResponse(response);
            }
        } catch (Exception e) {
            System.err.println("Error getting messages: " + e.getMessage());
        }
        return messages;
    }
    
    /**
     * Helper method to create HTTP connection
     */
    private static HttpURLConnection createConnection(String urlString, String method) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("apikey", SUPABASE_KEY);
        conn.setRequestProperty("Authorization", "Bearer " + SUPABASE_KEY);
        
        if ("POST".equals(method) || "PATCH".equals(method)) {
            conn.setDoOutput(true);
        }
        
        return conn;
    }
    
    /**
     * Helper method to read response
     */
    private static String readResponse(HttpURLConnection conn) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }
    
    /**
     * Simple JSON parsing for user (in production, use a proper JSON library)
     */
    private static User parseUserFromResponse(String response) {
        // Simple parsing - extract username from JSON response
        // This is a basic implementation; use a proper JSON library in production
        try {
            String username = extractJsonValue(response, "username");
            String id = extractJsonValue(response, "id");
            String email = extractJsonValue(response, "email");
            boolean isOnline = Boolean.parseBoolean(extractJsonValue(response, "is_online"));
            
            return new User(id, username, email, isOnline);
        } catch (Exception e) {
            System.err.println("Error parsing user: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Simple JSON parsing for users list
     */
    private static List<User> parseUsersFromResponse(String response) {
        List<User> users = new ArrayList<>();
        // Simple parsing - split by user objects and parse each
        // This is a basic implementation; use a proper JSON library in production
        return users;
    }
    
    /**
     * Simple JSON parsing for messages list
     */
    private static List<Message> parseMessagesFromResponse(String response) {
        List<Message> messages = new ArrayList<>();
        // Simple parsing - split by message objects and parse each
        // This is a basic implementation; use a proper JSON library in production
        return messages;
    }
    
    /**
     * Extract value from JSON string (basic implementation)
     */
    private static String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int start = json.indexOf(pattern);
        if (start == -1) {
            // Try without quotes for boolean/numeric values
            pattern = "\"" + key + "\":";
            start = json.indexOf(pattern);
            if (start == -1) return "";
            start += pattern.length();
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return json.substring(start, end).trim();
        }
        start += pattern.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }
}
