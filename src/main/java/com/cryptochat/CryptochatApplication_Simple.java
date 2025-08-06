package com.cryptochat;

import com.cryptochat.client.ClientGUI;
import com.cryptochat.server.ChatServer;
import javax.swing.SwingUtilities;

/**
 * Main application entry point for Cryptochat X: StegoMessenger
 * 
 * This application provides secure communication through encrypted messaging
 * combined with steganography techniques to hide messages within images.
 * 
 * Usage:
 * - java CryptochatApplication server    (starts the chat server)
 * - java CryptochatApplication client    (starts the client GUI)
 * - java CryptochatApplication           (starts client GUI by default)
 */
public class CryptochatApplication_Simple {
    
    private static final String VERSION = "1.0.0";
    private static final int DEFAULT_PORT = 8080;
    
    public static void main(String[] args) {
        System.out.println("🔐💬 Cryptochat X: StegoMessenger v" + VERSION);
        System.out.println("Secure Communication with Steganography");
        System.out.println("========================================");
        
        if (args.length > 0) {
            String mode = args[0].toLowerCase();
            
            switch (mode) {
                case "server":
                    startServer(args);
                    break;
                case "client":
                    startClient();
                    break;
                case "help":
                case "-h":
                case "--help":
                    showHelp();
                    break;
                default:
                    System.err.println("Unknown mode: " + mode);
                    showHelp();
                    System.exit(1);
            }
        } else {
            // Default to client mode
            startClient();
        }
    }
    
    /**
     * Starts the chat server
     */
    private static void startServer(String[] args) {
        int port = DEFAULT_PORT;
        
        // Parse port from arguments if provided
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
                if (port < 1024 || port > 65535) {
                    System.err.println("Port must be between 1024 and 65535");
                    System.exit(1);
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number: " + args[1]);
                System.exit(1);
            }
        }
        
        System.out.println("Starting Cryptochat Server on port " + port + "...");
        
        try {
            ChatServer server = new ChatServer(port);
            server.start();
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Starts the client GUI
     */
    private static void startClient() {
        System.out.println("Starting Cryptochat Client...");
        
        SwingUtilities.invokeLater(() -> {
            try {
                ClientGUI clientGUI = new ClientGUI();
                clientGUI.setVisible(true);
            } catch (Exception e) {
                System.err.println("Failed to start client: " + e.getMessage());
                e.printStackTrace();
                System.exit(1);
            }
        });
    }
    
    /**
     * Shows help information
     */
    private static void showHelp() {
        System.out.println("\nUsage:");
        System.out.println("  java -jar cryptochat.jar server [port]  - Start chat server");
        System.out.println("  java -jar cryptochat.jar client         - Start client GUI");
        System.out.println("  java -jar cryptochat.jar help           - Show this help");
        System.out.println("\nExamples:");
        System.out.println("  java -jar cryptochat.jar server         - Start server on port 8080");
        System.out.println("  java -jar cryptochat.jar server 9090    - Start server on port 9090");
        System.out.println("  java -jar cryptochat.jar client         - Start client");
        System.out.println("\nFeatures:");
        System.out.println("  • Real-time encrypted messaging");
        System.out.println("  • Steganography (hide messages in images)");
        System.out.println("  • AES-256 encryption");
        System.out.println("  • Secure key exchange");
        System.out.println("  • File sharing with hidden messages");
        System.out.println("  • Supabase cloud storage integration");
        System.out.println("\nSecurity:");
        System.out.println("  • All messages are encrypted before transmission");
        System.out.println("  • Steganography provides additional layer of security");
        System.out.println("  • Session keys expire automatically");
        System.out.println("  • No plaintext storage of sensitive data");
        
        System.out.println("\n🌐 Web Interface:");
        System.out.println("  • Frontend available at: http://localhost:5173");
        System.out.println("  • Run 'npm run dev' in project directory");
        System.out.println("  • Modern React interface with encryption controls");
    }
}
