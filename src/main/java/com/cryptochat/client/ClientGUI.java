package com.cryptochat.client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.Socket;

/**
 * Desktop GUI Client for Cryptochat X: StegoMessenger
 */
public class ClientGUI extends JFrame {
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JButton connectButton;
    private JButton steganographyButton;
    private JLabel statusLabel;
    
    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;
    private boolean isConnected = false;
    private String username;
    
    public ClientGUI() {
        initializeGUI();
        setupEventHandlers();
    }
    
    private void initializeGUI() {
        setTitle("Cryptochat X: StegoMessenger - Desktop Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        // Get username
        username = JOptionPane.showInputDialog(this, "Enter your username:", "Cryptochat X", JOptionPane.QUESTION_MESSAGE);
        if (username == null || username.trim().isEmpty()) {
            username = "User" + System.currentTimeMillis();
        }
        
        // Create components
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        chatArea.setBackground(new Color(240, 240, 240));
        
        messageField = new JTextField();
        sendButton = new JButton("Send Message");
        connectButton = new JButton("Connect to Server");
        steganographyButton = new JButton("Steganography Mode");
        statusLabel = new JLabel("Status: Disconnected");
        
        // Layout
        setLayout(new BorderLayout());
        
        // Top panel - connection
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Connection"));
        topPanel.add(connectButton);
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);
        
        // Center - chat area
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Chat Messages"));
        add(scrollPane, BorderLayout.CENTER);
        
        // Bottom - message input
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Send Message"));
        
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(steganographyButton);
        
        bottomPanel.add(inputPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Initial state
        sendButton.setEnabled(false);
        messageField.setEnabled(false);
        steganographyButton.setEnabled(false);
        
        // Welcome message
        appendMessage("🔐💬 Welcome to Cryptochat X: StegoMessenger");
        appendMessage("👤 Username: " + username);
        appendMessage("📡 Click 'Connect to Server' to start chatting");
        appendMessage("========================================");
    }
    
    private void setupEventHandlers() {
        connectButton.addActionListener(e -> {
            if (!isConnected) {
                connectToServer();
            } else {
                disconnectFromServer();
            }
        });
        
        sendButton.addActionListener(e -> sendMessage());
        
        messageField.addActionListener(e -> sendMessage());
        
        steganographyButton.addActionListener(e -> openSteganographyDialog());
        
        // Window closing
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                disconnectFromServer();
                System.exit(0);
            }
        });
    }
    
    private void connectToServer() {
        String serverAddress = JOptionPane.showInputDialog(this, "Enter server address:", "localhost");
        if (serverAddress == null || serverAddress.trim().isEmpty()) {
            serverAddress = "localhost";
        }
        
        String portStr = JOptionPane.showInputDialog(this, "Enter server port:", "8080");
        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException e) {
            port = 8080;
        }
        
        try {
            socket = new Socket(serverAddress, port);
            writer = new PrintWriter(socket.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            isConnected = true;
            updateUIState();
            
            // Send join message
            writer.println("JOIN:" + username);
            
            // Start receiving messages
            Thread readerThread = new Thread(this::receiveMessages);
            readerThread.setDaemon(true);
            readerThread.start();
            
            appendMessage("✅ Connected to server: " + serverAddress + ":" + port);
            
        } catch (IOException e) {
            appendMessage("❌ Failed to connect: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to connect to server:\n" + e.getMessage(), 
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void disconnectFromServer() {
        isConnected = false;
        
        try {
            if (writer != null) writer.close();
            if (reader != null) reader.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("Error disconnecting: " + e.getMessage());
        }
        
        updateUIState();
        appendMessage("🔌 Disconnected from server");
    }
    
    private void receiveMessages() {
        try {
            String message;
            while (isConnected && (message = reader.readLine()) != null) {
                processReceivedMessage(message);
            }
        } catch (IOException e) {
            if (isConnected) {
                appendMessage("❌ Connection lost: " + e.getMessage());
                SwingUtilities.invokeLater(() -> {
                    isConnected = false;
                    updateUIState();
                });
            }
        }
    }
    
    private void processReceivedMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            if (message.startsWith("CHAT:")) {
                String[] parts = message.split(":", 3);
                if (parts.length >= 3) {
                    appendMessage("💬 " + parts[1] + ": " + parts[2]);
                }
            } else if (message.startsWith("JOIN:")) {
                appendMessage("👋 " + message.substring(5));
            } else if (message.startsWith("STEGO:")) {
                appendMessage("🖼️ Steganography message received");
            } else {
                appendMessage("📡 " + message);
            }
        });
    }
    
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty() && isConnected) {
            writer.println("CHAT:" + message);
            appendMessage("📤 You: " + message);
            messageField.setText("");
        }
    }
    
    private void openSteganographyDialog() {
        JDialog stegoDialog = new JDialog(this, "Steganography Mode", true);
        stegoDialog.setSize(400, 300);
        stegoDialog.setLocationRelativeTo(this);
        
        JTextArea stegoText = new JTextArea("Enter secret message to hide in image...");
        JButton hideButton = new JButton("Hide in Image");
        JButton extractButton = new JButton("Extract from Image");
        
        stegoDialog.setLayout(new BorderLayout());
        stegoDialog.add(new JScrollPane(stegoText), BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(hideButton);
        buttonPanel.add(extractButton);
        stegoDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        hideButton.addActionListener(e -> {
            String secretMessage = stegoText.getText();
            if (!secretMessage.isEmpty()) {
                writer.println("STEGO:" + secretMessage);
                appendMessage("🖼️ Hiding message in image: " + secretMessage);
                stegoDialog.dispose();
            }
        });
        
        extractButton.addActionListener(e -> {
            appendMessage("🔍 Image steganography extraction feature coming soon!");
            stegoDialog.dispose();
        });
        
        stegoDialog.setVisible(true);
    }
    
    private void updateUIState() {
        connectButton.setText(isConnected ? "Disconnect" : "Connect to Server");
        statusLabel.setText("Status: " + (isConnected ? "Connected" : "Disconnected"));
        sendButton.setEnabled(isConnected);
        messageField.setEnabled(isConnected);
        steganographyButton.setEnabled(isConnected);
        
        if (isConnected) {
            statusLabel.setForeground(Color.GREEN);
        } else {
            statusLabel.setForeground(Color.RED);
        }
    }
    
    private void appendMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append("[" + java.time.LocalTime.now().toString().substring(0, 8) + "] " + message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
}
