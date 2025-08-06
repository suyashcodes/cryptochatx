package com.cryptochat.server;

import java.io.*;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.List;
import java.util.ArrayList;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.cryptochat.database.SupabaseClient;

/**
 * Chat Server for Cryptochat X: StegoMessenger
 * Handles multiple client connections and HTTP/WebSocket communication
 */
public class ChatServer {
    private final int port;
    private ServerSocket serverSocket;
    private HttpServer httpServer;
    private boolean isRunning = false;
    private ExecutorService threadPool;
    private ConcurrentHashMap<String, ClientHandler> clients;
    private List<String> chatHistory;
    
    public ChatServer(int port) {
        this.port = port;
        this.clients = new ConcurrentHashMap<>();
        this.threadPool = Executors.newCachedThreadPool();
        this.chatHistory = new ArrayList<>();
    }
    
    public void start() throws IOException {
        // Start HTTP server for frontend communication
        startHttpServer();
        
        // Start socket server for desktop clients
        startSocketServer();
    }
    
    private void startHttpServer() throws IOException {
        httpServer = HttpServer.create(new InetSocketAddress(port), 0);
        
        // CORS handler for frontend
        httpServer.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                // Add CORS headers
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                
                String method = exchange.getRequestMethod();
                String path = exchange.getRequestURI().getPath();
                
                if ("OPTIONS".equals(method)) {
                    exchange.sendResponseHeaders(200, 0);
                    exchange.close();
                    return;
                }
                
                if ("/messages".equals(path) && "GET".equals(method)) {
                    handleGetMessages(exchange);
                } else if ("/send".equals(path) && "POST".equals(method)) {
                    handleSendMessage(exchange);
                } else if ("/users".equals(path) && "GET".equals(method)) {
                    handleGetUsers(exchange);
                } else {
                    // Default response
                    String response = "Cryptochat X Server is running!";
                    exchange.sendResponseHeaders(200, response.length());
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes());
                    os.close();
                }
            }
        });
        
        httpServer.setExecutor(threadPool);
        httpServer.start();
        
        System.out.println("✅ HTTP Server started on port " + port);
        System.out.println("🌐 Frontend API available at: http://localhost:" + port);
    }
    
    private void startSocketServer() {
        Thread socketThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port + 1); // Use port+1 for socket connections
                isRunning = true;
                
                System.out.println("✅ Socket Server started on port " + (port + 1));
                System.out.println("�️ Desktop clients connect to: localhost:" + (port + 1));
                System.out.println("🔄 Press Ctrl+C to stop server\n");
                
                while (isRunning) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        String clientId = "client_" + System.currentTimeMillis();
                        
                        ClientHandler clientHandler = new ClientHandler(clientSocket, clientId, this);
                        clients.put(clientId, clientHandler);
                        
                        threadPool.execute(clientHandler);
                        
                        System.out.println("🔗 Desktop client connected: " + clientId);
                        System.out.println("👥 Total clients: " + clients.size() + "\n");
                        
                    } catch (IOException e) {
                        if (isRunning) {
                            System.err.println("❌ Error accepting client: " + e.getMessage());
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Failed to start socket server: " + e.getMessage());
            }
        });
        
        socketThread.start();
    }
    
    private void handleGetMessages(HttpExchange exchange) throws IOException {
        try {
            // Get messages from Supabase
            List<SupabaseClient.Message> supabaseMessages = SupabaseClient.getRecentMessages(50);
            
            StringBuilder json = new StringBuilder();
            json.append("[");
            
            for (int i = 0; i < supabaseMessages.size(); i++) {
                if (i > 0) json.append(",");
                SupabaseClient.Message msg = supabaseMessages.get(i);
                json.append(String.format(
                    "{\"id\":\"%s\",\"content\":\"%s\",\"sender\":\"%s\",\"timestamp\":\"%s\",\"encrypted\":%s,\"steganography\":%s}",
                    msg.id, msg.content.replace("\"", "\\\""), msg.senderUsername, msg.createdAt, msg.isEncrypted, msg.hasSteganography
                ));
            }
            
            // Fallback to local chat history if Supabase fails
            if (supabaseMessages.isEmpty() && !chatHistory.isEmpty()) {
                for (int i = 0; i < chatHistory.size(); i++) {
                    if (i > 0) json.append(",");
                    json.append(chatHistory.get(i));
                }
            }
            
            json.append("]");
            
            String response = json.toString();
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
            
        } catch (Exception e) {
            System.err.println("Error getting messages: " + e.getMessage());
            // Fallback to local messages
            StringBuilder json = new StringBuilder();
            json.append("[");
            for (int i = 0; i < chatHistory.size(); i++) {
                if (i > 0) json.append(",");
                json.append(chatHistory.get(i));
            }
            json.append("]");
            
            String response = json.toString();
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }
    
    private void handleSendMessage(HttpExchange exchange) throws IOException {
        // Read request body
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes());
        
        // Simple message format: {"sender":"username","content":"message","encrypted":true,"steganography":false}
        System.out.println("📨 Received from frontend: " + body);
        
        try {
            // Parse message data (simple parsing - use JSON library in production)
            String sender = extractJsonValue(body, "sender");
            String content = extractJsonValue(body, "content");
            boolean encrypted = Boolean.parseBoolean(extractJsonValue(body, "encrypted"));
            boolean steganography = Boolean.parseBoolean(extractJsonValue(body, "steganography"));
            
            // Get or create user in Supabase
            SupabaseClient.createOrUpdateUser(sender);
            SupabaseClient.User user = SupabaseClient.getUserByUsername(sender);
            
            if (user != null) {
                // Save message to Supabase
                boolean saved = SupabaseClient.saveMessage(
                    content, user.id, sender, encrypted, steganography, steganography ? "image" : "text"
                );
                
                if (saved) {
                    System.out.println("✅ Message saved to Supabase database");
                } else {
                    System.out.println("⚠️ Failed to save to Supabase, storing locally");
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
        }
        
        // Store message in local history as backup
        chatHistory.add(body);
        
        // Broadcast to connected desktop clients
        for (ClientHandler client : clients.values()) {
            client.sendMessage("FRONTEND:" + body);
        }
        
        // Send confirmation
        String response = "{\"status\":\"success\",\"message\":\"Message received and stored\"}";
        exchange.sendResponseHeaders(200, response.length());
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
    
    private void handleGetUsers(HttpExchange exchange) throws IOException {
        try {
            // Get online users from Supabase
            List<SupabaseClient.User> onlineUsers = SupabaseClient.getOnlineUsers();
            
            StringBuilder json = new StringBuilder();
            json.append("[");
            
            for (int i = 0; i < onlineUsers.size(); i++) {
                if (i > 0) json.append(",");
                SupabaseClient.User user = onlineUsers.get(i);
                json.append("\"").append(user.username).append("\"");
            }
            
            // Also include connected desktop clients
            for (String clientId : clients.keySet()) {
                if (onlineUsers.size() > 0 || json.length() > 1) json.append(",");
                json.append("\"Desktop_").append(clientId).append("\"");
            }
            
            json.append("]");
            
            String response = json.toString();
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
            
            System.out.println("👥 Users requested: " + onlineUsers.size() + " online + " + clients.size() + " desktop clients");
            
        } catch (Exception e) {
            System.err.println("Error getting users: " + e.getMessage());
            // Fallback to local clients only
            StringBuilder json = new StringBuilder();
            json.append("[");
            int i = 0;
            for (String clientId : clients.keySet()) {
                if (i > 0) json.append(",");
                json.append("\"Desktop_").append(clientId).append("\"");
                i++;
            }
            json.append("]");
            
            String response = json.toString();
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }
    
    /**
     * Extract value from JSON string (basic implementation)
     */
    private String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int start = json.indexOf(pattern);
        if (start == -1) {
            // Try without quotes for boolean values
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
    
    public void stop() {
        System.out.println("\n🛑 Shutting down server...");
        isRunning = false;
        
        // Stop HTTP server
        if (httpServer != null) {
            httpServer.stop(0);
        }
        
        // Close socket clients
        for (ClientHandler client : clients.values()) {
            client.disconnect();
        }
        clients.clear();
        
        threadPool.shutdown();
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing server: " + e.getMessage());
        }
        
        System.out.println("✅ Server stopped");
    }
    
    public void broadcastMessage(String message, String senderId) {
        System.out.println("📢 Broadcasting from " + senderId + ": " + 
            (message.length() > 50 ? message.substring(0, 50) + "..." : message));
        
        List<String> disconnected = new ArrayList<>();
        
        for (String clientId : clients.keySet()) {
            if (!clientId.equals(senderId)) {
                ClientHandler client = clients.get(clientId);
                if (!client.sendMessage(message)) {
                    disconnected.add(clientId);
                }
            }
        }
        
        for (String clientId : disconnected) {
            removeClient(clientId);
        }
    }
    
    private void broadcastToSocketClients(String message) {
        for (ClientHandler client : clients.values()) {
            client.sendMessage(message);
        }
    }
    
    public void removeClient(String clientId) {
        ClientHandler client = clients.remove(clientId);
        if (client != null) {
            client.disconnect();
            System.out.println("🔌 Client disconnected: " + clientId);
            System.out.println("👥 Total clients: " + clients.size() + "\n");
        }
    }
    
    public List<String> getConnectedClients() {
        return new ArrayList<>(clients.keySet());
    }
    
    /**
     * Main method to start the server
     */
    public static void main(String[] args) {
        ChatServer server = new ChatServer(8080);
        
        // Add shutdown hook to gracefully stop server
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
        }));
        
        try {
            System.out.println("🚀 Starting Cryptochat X Server with Supabase integration...");
            server.start();
        } catch (IOException e) {
            System.err.println("❌ Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
