# 🚀 How to Use Cryptochat X: StegoMessenger Platform

## 📋 Complete Setup & Communication Guide

### 🎯 **What You Currently Have:**
- ✅ **Frontend Interface** - Running at http://localhost:5173/
- ✅ **Java Backend Code** - Ready to compile and run
- ⏳ **Supabase Database** - Needs configuration
- ⏳ **Communication Setup** - Needs connection between components

---

## 🏗️ **Platform Architecture Overview**

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web Frontend  │    │   Java Server   │    │   Supabase DB   │
│  (React/JS)     │◄──►│   (Backend)     │◄──►│   (Cloud)       │
│  localhost:5173 │    │  localhost:8080 │    │   Remote        │
└─────────────────┘    └─────────────────┘    └─────────────────┘
        ▲                        ▲                        ▲
        │                        │                        │
   ┌─────────┐             ┌─────────┐             ┌─────────┐
   │ User A  │             │ Server  │             │Messages │
   │ Browser │             │Handles  │             │Users    │
   └─────────┘             │Crypto   │             │Sessions │
                           │& Stego  │             └─────────┘
                           └─────────┘
```

---

## 🚀 **Step-by-Step Setup Guide**

### **Step 1: Set Up Supabase Database**

1. **Create Supabase Project:**
   ```bash
   # Go to https://supabase.com
   # Sign up/login and create new project
   # Note down: Project URL and API Key
   ```

2. **Configure Environment:**
   ```bash
   # Edit your .env file
   VITE_SUPABASE_URL=https://your-project-id.supabase.co
   VITE_SUPABASE_ANON_KEY=your-anon-key-here
   ```

3. **Create Database Tables:**
   ```sql
   -- Run this SQL in Supabase SQL Editor
   
   -- Users table
   CREATE TABLE users (
     id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
     username VARCHAR(50) UNIQUE NOT NULL,
     email VARCHAR(100) UNIQUE NOT NULL,
     public_key TEXT,
     created_at TIMESTAMP DEFAULT NOW(),
     last_seen TIMESTAMP DEFAULT NOW(),
     is_online BOOLEAN DEFAULT FALSE
   );

   -- Chat sessions table
   CREATE TABLE chat_sessions (
     id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
     name VARCHAR(100) NOT NULL,
     created_by UUID REFERENCES users(id),
     created_at TIMESTAMP DEFAULT NOW(),
     is_active BOOLEAN DEFAULT TRUE
   );

   -- Messages table
   CREATE TABLE messages (
     id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
     session_id UUID REFERENCES chat_sessions(id),
     sender_id UUID REFERENCES users(id),
     content TEXT NOT NULL,
     is_encrypted BOOLEAN DEFAULT TRUE,
     is_hidden_in_image BOOLEAN DEFAULT FALSE,
     image_url TEXT,
     message_type VARCHAR(20) DEFAULT 'text',
     created_at TIMESTAMP DEFAULT NOW()
   );

   -- Session participants table
   CREATE TABLE session_participants (
     session_id UUID REFERENCES chat_sessions(id),
     user_id UUID REFERENCES users(id),
     joined_at TIMESTAMP DEFAULT NOW(),
     PRIMARY KEY (session_id, user_id)
   );
   ```

### **Step 2: Build and Start Java Backend**

```bash
# Navigate to project directory
cd "d:\JavaProject\project"

# Compile Java code
javac -cp "lib/*" src/main/java/com/cryptochat/**/*.java -d target/classes

# Or use Maven if pom.xml is properly configured
mvn clean compile

# Start the server
java -cp target/classes com.cryptochat.CryptochatApplication server

# Should see:
# 🔐💬 Cryptochat X: StegoMessenger v1.0.0
# Starting Cryptochat Server on port 8080...
```

### **Step 3: Connect Frontend to Backend**

The frontend is already configured to connect to `http://localhost:8080`. Once your Java server is running, they'll communicate automatically.

---

## 💬 **How to Communicate with Others**

### **Method 1: Web-to-Web Communication**

1. **Share Your Server:**
   ```bash
   # Your friends need to access your frontend
   # Option A: Local network
   npm run dev -- --host
   # Then share: http://your-ip:5173

   # Option B: Deploy frontend online
   npm run build
   # Deploy 'dist' folder to Netlify/Vercel
   ```

2. **Multiple Users Access:**
   - Each user opens the web interface
   - All connect to the same Java server
   - Messages sync through Supabase database

### **Method 2: Desktop Client Communication**

```bash
# Start Java desktop client
java -cp target/classes com.cryptochat.CryptochatApplication client

# Each person runs this command
# All clients connect to the same server
```

### **Method 3: Hybrid Communication**

- Some users use web interface (React frontend)
- Others use desktop client (Java Swing)
- All communicate through the same Java server

---

## 🔐 **Communication Flow Example**

### **Scenario: Alice & Bob Chatting**

```
1. Alice opens web browser → http://localhost:5173
2. Bob opens web browser → http://localhost:5173
   (or runs Java desktop client)

3. Both connect to Java server on localhost:8080

4. Alice types message: "Meet me at 3pm"
   ↓
5. Frontend sends to Java server with encryption flag
   ↓
6. Java server encrypts with AES-256
   ↓
7. Encrypted message stored in Supabase
   ↓
8. Bob's interface receives encrypted message
   ↓
9. Java server decrypts for Bob
   ↓
10. Bob sees: "Meet me at 3pm"
```

### **With Steganography:**

```
1. Alice enables "Steganography Mode"
2. Types message: "Secret plan"
3. Selects image file
4. Java server:
   - Encrypts message
   - Hides encrypted text in image using LSB
   - Stores image in Supabase
5. Bob receives the image
6. Bob right-clicks → "Extract Hidden Message"
7. Java server extracts and decrypts
8. Bob sees: "Secret plan"
```

---

## 🌐 **Network Setup Options**

### **Option 1: Local Network (Same WiFi)**
```bash
# Find your IP address
ipconfig  # Windows
# Share this IP with friends: http://192.168.1.100:5173
```

### **Option 2: Internet Communication**
```bash
# Use ngrok for quick sharing
npx ngrok http 5173
# Share the ngrok URL with friends

# For Java server
npx ngrok http 8080
# Update frontend VITE_BACKEND_URL to ngrok URL
```

### **Option 3: Cloud Deployment**
```bash
# Deploy frontend
npm run build
# Upload to Netlify/Vercel/Firebase

# Deploy Java server to cloud (Heroku, AWS, etc.)
# Update frontend environment variables
```

---

## 🔧 **Testing Communication**

### **Test 1: Single User (You)**
```bash
# Terminal 1: Start Java server
java -cp target/classes com.cryptochat.CryptochatApplication server

# Terminal 2: Keep frontend running
npm run dev

# Browser: Go to http://localhost:5173
# Test sending messages to yourself
```

### **Test 2: Two Browsers (Simulate 2 Users)**
```bash
# Open two browser windows
# Window 1: http://localhost:5173
# Window 2: http://localhost:5173 (incognito mode)
# Send messages between windows
```

### **Test 3: Web + Desktop Client**
```bash
# Terminal 1: Java server (already running)
# Terminal 2: Start desktop client
java -cp target/classes com.cryptochat.CryptochatApplication client

# Browser: http://localhost:5173
# Test communication between web and desktop
```

---

## 🚨 **Troubleshooting Common Issues**

### **Problem: "Cannot connect to server"**
```bash
# Check if Java server is running
netstat -an | findstr 8080  # Windows
# Should show: TCP 0.0.0.0:8080 LISTENING

# Check firewall settings
# Allow Java and Node.js through firewall
```

### **Problem: "Supabase connection failed"**
```bash
# Verify .env file
cat .env  # Check URL and key are correct

# Test Supabase connection
curl -H "apikey: YOUR_KEY" "YOUR_URL/rest/v1/"
```

### **Problem: "Messages not encrypting"**
```bash
# Check Java crypto libraries
java -version  # Ensure Java 11+
# Check if unlimited crypto policy is enabled
```

---

## 🎯 **Quick Start for Friends**

**Send this to your friends:**

```
1. Download the project files
2. Install Node.js and Java
3. Run: npm install
4. Run: npm run dev
5. Open: http://localhost:5173
6. Connect to my server: [YOUR_IP]:8080
```

---

## 📱 **Mobile Access**

```bash
# Start with network access
npm run dev -- --host

# Mobile users access: http://your-ip:5173
# Interface is responsive and works on phones
```

---

This guide shows you exactly how to use your platform for secure communication with others! Start with the local testing, then expand to network communication as needed.
