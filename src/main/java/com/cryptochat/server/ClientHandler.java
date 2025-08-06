package com.cryptochat.server;

import java.io.*;
import java.net.Socket;

/**
 * Handles individual client connections on the server
 */
public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private String clientId;
    private ChatServer server;
    private BufferedReader reader;
    private PrintWriter writer;
    private boolean isConnected = true;
    
    public ClientHandler(Socket socket, String clientId, ChatServer server) {
        this.clientSocket = socket;
        this.clientId = clientId;
        this.server = server;
        
        try {
            this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.writer = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            System.err.println("Error setting up client handler: " + e.getMessage());
            disconnect();
        }
    }
    
    @Override
    public void run() {
        try {
            String message;
            while (isConnected && (message = reader.readLine()) != null) {
                processMessage(message);
            }
        } catch (IOException e) {
            System.out.println("Client " + clientId + " disconnected");
        } finally {
            disconnect();
            server.removeClient(clientId);
        }
    }
    
    private void processMessage(String message) {
        try {
            // Simple message format: TYPE:CONTENT
            if (message.startsWith("CHAT:")) {
                String chatMessage = message.substring(5);
                System.out.println("📝 " + clientId + ": " + chatMessage);
                server.broadcastMessage("CHAT:" + clientId + ":" + chatMessage, clientId);
            } 
            else if (message.startsWith("JOIN:")) {
                String username = message.substring(5);
                System.out.println("👋 " + username + " joined as " + clientId);
                server.broadcastMessage("JOIN:" + username + " joined the chat", clientId);
            }
            else if (message.startsWith("STEGO:")) {
                // Handle steganography message
                String stegoData = message.substring(6);
                System.out.println("🖼️ " + clientId + " sent steganography data");
                server.broadcastMessage("STEGO:" + clientId + ":" + stegoData, clientId);
            }
            else {
                // Echo back unknown commands
                sendMessage("ERROR:Unknown command format");
            }
        } catch (Exception e) {
            System.err.println("Error processing message from " + clientId + ": " + e.getMessage());
        }
    }
    
    public boolean sendMessage(String message) {
        if (isConnected && writer != null) {
            try {
                writer.println(message);
                return !writer.checkError();
            } catch (Exception e) {
                System.err.println("Error sending message to " + clientId + ": " + e.getMessage());
                return false;
            }
        }
        return false;
    }
    
    public void disconnect() {
        isConnected = false;
        
        try {
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing connection for " + clientId + ": " + e.getMessage());
        }
    }
    
    public String getClientId() {
        return clientId;
    }
    
    public boolean isConnected() {
        return isConnected && !clientSocket.isClosed();
    }
}
