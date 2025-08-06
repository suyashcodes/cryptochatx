# 🔐💬 Cryptochat X: StegoMessenger - Complete Project Documentation

## 📋 Project Overview

**Cryptochat X: StegoMessenger** is a comprehensive secure communication platform that combines:

1. **Frontend (React/JavaScript)**: Web-based user interface for chat management
2. **Backend (Java)**: Core encryption, steganography, and server functionality  
3. **Database (Supabase)**: Cloud storage for messages and user data

### 🎯 Key Features

- **Real-time Encrypted Chat**: End-to-end encrypted messaging
- **Steganography**: Hide encrypted messages inside image files
- **AES-256 Encryption**: Military-grade message security
- **Supabase Integration**: Cloud database with real-time subscriptions
- **Dual Interface**: Web frontend + Java desktop application
- **File Sharing**: Secure file transfer via steganography
- **Session Management**: Secure key exchange protocols

## 🏗️ Project Architecture

```
cryptochat-steganography/
├── Frontend (React + JavaScript)
│   ├── src/
│   │   ├── main.jsx              # Application entry point
│   │   ├── App.jsx               # Main React component
│   │   └── index.css             # Tailwind CSS styles
│   ├── index.html                # HTML template
│   ├── package.json              # Dependencies and scripts
│   ├── vite.config.js            # Vite configuration
│   └── .env                      # Environment variables
│
├── Backend (Java)
│   ├── src/main/java/com/cryptochat/
│   │   ├── CryptochatApplication.java    # Main application
│   │   ├── crypto/
│   │   │   ├── AESEncryption.java        # Encryption logic
│   │   │   └── KeyManager.java           # Key management
│   │   ├── steganography/
│   │   │   ├── SteganographyEngine.java  # Hide/extract messages
│   │   │   └── ImageProcessor.java       # Image manipulation
│   │   └── models/
│   │       ├── Message.java              # Message model
│   │       ├── User.java                 # User model
│   │       └── ChatSession.java          # Session model
│   ├── pom.xml                   # Maven dependencies
│   └── build.sh                  # Build script
│
└── Database (Supabase)
    └── supabase/migrations/
        └── 20250806050732_patient_beacon.sql  # Database schema
```

## 🚀 Setup Instructions

### Prerequisites

- **Node.js** 18+ and npm
- **Java** 11+ and Maven 3.6+
- **Supabase** account (free tier available)

### 1. Frontend Setup (React/JavaScript)

```bash
# Navigate to project directory
cd d:/JavaProject/project

# Install frontend dependencies
npm install

# Create and configure environment variables
# Edit .env file with your Supabase credentials
```

### 2. Backend Setup (Java)

```bash
# Build Java backend
./build.sh

# Or manually with Maven
mvn clean compile
```

### 3. Database Setup (Supabase)

1. **Create Supabase Project**:
   - Go to https://supabase.com
   - Create new project
   - Note your Project URL and API Key

2. **Run Database Migration**:
   ```sql
   -- Execute the SQL from: supabase/migrations/20250806050732_patient_beacon.sql
   ```

3. **Configure Environment**:
   ```bash
   # Edit .env file
   VITE_SUPABASE_URL=https://your-project.supabase.co
   VITE_SUPABASE_ANON_KEY=your-anon-key-here
   ```

## ⚙️ Configuration Files

### Frontend Environment Variables (.env)

```bash
# Supabase Configuration
VITE_SUPABASE_URL=YOUR_SUPABASE_URL_HERE
VITE_SUPABASE_ANON_KEY=YOUR_SUPABASE_ANON_KEY_HERE

# Java Backend Configuration
VITE_BACKEND_URL=http://localhost:8080

# Environment
VITE_ENV=development
```

### Java Backend Configuration

Create `src/main/resources/config.properties`:
```properties
# Supabase Configuration
supabase.url=YOUR_SUPABASE_URL
supabase.key=YOUR_SUPABASE_ANON_KEY

# Server Configuration
server.port=8080
server.host=localhost

# Encryption Settings
encryption.algorithm=AES
encryption.keysize=256
```

## 🏃‍♂️ Running the Project

### Development Mode

1. **Start Frontend Development Server**:
   ```bash
   npm run dev
   # Runs on http://localhost:5173
   ```

2. **Start Java Backend Server**:
   ```bash
   java -cp target/classes com.cryptochat.CryptochatApplication server
   # Runs on http://localhost:8080
   ```

3. **Start Java Desktop Client** (Optional):
   ```bash
   java -cp target/classes com.cryptochat.CryptochatApplication client
   ```

### Production Build

```bash
# Build frontend for production
npm run build

# Build Java backend
mvn clean package

# Deploy built files to your server
```

## 🔧 Key Technologies & Dependencies

### Frontend (JavaScript/React)
- **React 18.3.1**: Component-based UI framework
- **Vite 5.4.2**: Fast build tool and dev server
- **Tailwind CSS 3.4.1**: Utility-first CSS framework
- **Lucide React 0.344.0**: Icon library
- **ESLint**: Code linting and formatting

### Backend (Java)
- **Java 11+**: Core runtime
- **Maven**: Build and dependency management
- **Java Swing**: Desktop GUI (optional)
- **Java Crypto API**: Encryption/decryption
- **HTTP Client**: Supabase integration

### Database (Supabase)
- **PostgreSQL**: Core database
- **Real-time Subscriptions**: Live updates
- **Row Level Security**: Data protection
- **REST API**: Database access
- **Authentication**: User management

## 📡 API Endpoints & Communication

### Frontend ↔ Backend Communication
```javascript
// Frontend calls to Java backend
const API_BASE = process.env.VITE_BACKEND_URL || 'http://localhost:8080';

// Example API calls
POST /api/messages/encrypt     // Encrypt message
POST /api/messages/decrypt     // Decrypt message
POST /api/steganography/hide   // Hide message in image
POST /api/steganography/extract // Extract message from image
GET  /api/sessions/:id         // Get chat session
```

### Backend ↔ Supabase Communication
```java
// Java backend to Supabase
GET    /rest/v1/messages       // Fetch messages
POST   /rest/v1/messages       // Store new message
GET    /rest/v1/users          // Get user data
POST   /rest/v1/chat_sessions  // Create session
```

## 🔐 Security Implementation

### Message Encryption Flow
1. **User Input**: Plain text message
2. **AES Encryption**: Message encrypted with session key
3. **Steganography**: Encrypted message hidden in image
4. **Transmission**: Image sent via secure channel
5. **Extraction**: Recipient extracts hidden message
6. **Decryption**: Message decrypted with shared key

### Key Management
- **Session Keys**: Temporary, generated per chat session
- **Master Keys**: Stored securely, used for key derivation
- **Key Exchange**: Diffie-Hellman protocol for secure sharing

## 🧪 Testing the Application

### Frontend Testing
```bash
# Run linting
npm run lint

# Preview production build
npm run preview
```

### Backend Testing
```bash
# Run Java tests
mvn test

# Test encryption/decryption
java -cp target/classes com.cryptochat.crypto.AESEncryption

# Test steganography
java -cp target/classes com.cryptochat.steganography.SteganographyEngine
```

### Integration Testing
1. Start both frontend and backend
2. Create test messages
3. Verify encryption/decryption
4. Test steganography with various image sizes
5. Check Supabase data persistence

## 🔍 Troubleshooting

### Common Issues

1. **Supabase Connection Failed**:
   - Verify URL and API key in .env
   - Check network connectivity
   - Ensure Supabase project is active

2. **Frontend Build Errors**:
   - Clear node_modules and reinstall
   - Check Node.js version compatibility
   - Verify all dependencies are installed

3. **Java Compilation Issues**:
   - Ensure Java 11+ is installed
   - Check Maven configuration
   - Verify all dependencies in pom.xml

4. **Image Steganography Problems**:
   - Use PNG format only
   - Check image size limits
   - Verify image permissions

## 📚 Additional Resources

### Documentation Links
- [Supabase Documentation](https://supabase.com/docs)
- [React Documentation](https://react.dev)
- [Vite Documentation](https://vitejs.dev)
- [Java Cryptography Architecture](https://docs.oracle.com/javase/8/docs/technotes/guides/security/crypto/CryptoSpec.html)

### Security Best Practices
- Regularly rotate encryption keys
- Use HTTPS in production
- Implement proper input validation
- Monitor for suspicious activities
- Keep dependencies updated

## 🤝 Contributing

1. Fork the repository
2. Create feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push to branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

## 📄 License

This project is for educational purposes. Use responsibly and in accordance with local laws regarding encryption and privacy.

---

**Status**: ✅ Successfully migrated from TypeScript to JavaScript  
**Last Updated**: August 6, 2025
