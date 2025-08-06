# 🔐💬 Cryptochat X: StegoMessenger

A secure communication tool that combines encrypted messaging with steganography, allowing users to hide encrypted messages inside image files.

## 🎯 Features

- **Real-time Chat**: Socket-based client-server communication
- **AES Encryption**: Military-grade message encryption
- **Steganography**: Hide messages inside PNG images using LSB technique
- **Supabase Integration**: Cloud database for chat history and user management
- **Swing GUI**: Professional desktop interface
- **File Sharing**: Send encrypted files embedded in images
- **Session Management**: Secure key exchange and session handling

## 🛠️ Prerequisites

- Java 11 or higher
- Maven 3.6+
- Supabase account (free tier available)
- Internet connection for Supabase integration

## 📦 Project Structure

```
cryptochat-steganography/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── cryptochat/
│                   ├── CryptochatApplication.java
│                   ├── client/
│                   │   ├── ChatClient.java
│                   │   └── ClientGUI.java
│                   ├── server/
│                   │   ├── ChatServer.java
│                   │   └── ClientHandler.java
│                   ├── crypto/
│                   │   ├── AESEncryption.java
│                   │   └── KeyManager.java
│                   ├── steganography/
│                   │   ├── SteganographyEngine.java
│                   │   └── ImageProcessor.java
│                   ├── database/
│                   │   ├── SupabaseClient.java
│                   │   └── ChatRepository.java
│                   ├── models/
│                   │   ├── Message.java
│                   │   ├── User.java
│                   │   └── ChatSession.java
│                   └── utils/
│                       ├── NetworkUtils.java
│                       └── FileUtils.java
├── database/
│   └── schema.sql
├── pom.xml
├── build.sh
└── README.md
```

## 🚀 Quick Start

### 1. Clone and Setup
```bash
# Extract the project files
# Navigate to project directory
cd cryptochat-steganography
```

### 2. Configure Supabase
1. Create a Supabase project at https://supabase.com
2. Run the SQL schema from `database/schema.sql`
3. Get your Supabase URL and API key
4. Create `src/main/resources/config.properties`:
```properties
supabase.url=YOUR_SUPABASE_URL
supabase.key=YOUR_SUPABASE_ANON_KEY
```

### 3. Build and Run
```bash
# Make build script executable
chmod +x build.sh

# Build the project
./build.sh

# Run the server
java -cp target/classes com.cryptochat.CryptochatApplication server

# Run the client (in another terminal)
java -cp target/classes com.cryptochat.CryptochatApplication client
```

## 🔧 Usage

### Starting a Chat Session
1. Run the server application
2. Run one or more client applications
3. Connect clients to server (localhost:8080 by default)
4. Exchange encryption keys securely
5. Start chatting with steganography!

### Sending Stego Messages
1. Type your message in the chat
2. Click "Hide in Image" button
3. Select a PNG image file
4. Message gets encrypted and hidden in the image
5. Image is sent to other participants
6. Recipients can extract and decrypt the hidden message

### Extracting Hidden Messages
1. Receive an image file
2. Right-click and select "Extract Hidden Message"
3. Enter decryption key if prompted
4. Hidden message is revealed

## 🔐 Security Features

- **AES-256 Encryption**: All messages encrypted before steganography
- **Secure Key Exchange**: Diffie-Hellman key exchange protocol
- **LSB Steganography**: Messages hidden in least significant bits
- **Session Management**: Temporary keys that expire after session
- **Database Encryption**: Chat history encrypted in Supabase

## 🧪 Testing

The project includes corruption mode and detection features:
- Test with various image sizes
- Simulate network interruptions
- Test encryption/decryption with different keys
- Verify steganography capacity limits

## 📋 Dependencies

- Java Swing (GUI)
- Java Socket API (Networking)
- Java Crypto API (Encryption)
- Java ImageIO (Image processing)
- HTTP Client (Supabase integration)
- JSON processing library

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

This project is for educational purposes. Use responsibly and in accordance with local laws.

## ⚠️ Disclaimer

This tool is designed for educational and legitimate security research purposes. Users are responsible for complying with applicable laws and regulations.