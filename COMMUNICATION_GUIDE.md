# 🚀 **How to Use Cryptochat X: StegoMessenger Platform** 

## ✅ **Current Status:**
- 🌐 **Frontend**: Running at http://localhost:5173/
- ☕ **Java Server**: Running at http://localhost:8080/  
- 🖥️ **Desktop Client**: Ready to launch

---

## 💬 **How to Start Communicating:**

### **Method 1: Web Browser Communication (Easiest)**

1. **Your Frontend is Already Running**
   - Open: http://localhost:5173/
   - You'll see the beautiful Cryptochat interface

2. **Share with Friends**
   ```bash
   # Option A: Same WiFi network
   # Find your IP: ipconfig (Windows)
   # Share: http://YOUR_IP:5173/
   
   # Option B: Use ngrok for internet sharing
   npx ngrok http 5173
   # Share the ngrok URL with anyone
   ```

3. **Multiple People Connect**
   - Each person opens http://localhost:5173/ (or your shared URL)
   - All messages sync through your Java server
   - Full encryption and steganography features available

### **Method 2: Desktop Java Client**

```bash
# Open new terminal and run:
cd "d:\JavaProject\project"
java -cp target/classes com.cryptochat.CryptochatApplication_Simple client

# A Java Swing window will open
# Enter username and connect to localhost:8080
```

### **Method 3: Mixed Communication**
- Some friends use web browser (React interface)
- Others use Java desktop client
- Everyone connects to your server at localhost:8080

---

## 🔐 **Communication Features Available:**

### **In Web Interface:**
1. **Regular Chat** - Type and send encrypted messages
2. **Encryption Toggle** - Turn AES-256 on/off
3. **Steganography Mode** - Hide messages in images
4. **File Upload** - Send images with hidden messages
5. **Active Users** - See who's online
6. **Security Status** - Monitor encryption health

### **In Desktop Client:**
1. **Real-time Chat** - Socket-based messaging
2. **Steganography Dialog** - Hide/extract messages from images
3. **Connection Management** - Connect/disconnect controls
4. **Message History** - Scrollable chat log

---

## 📱 **Quick Start for Communication:**

### **Test 1: Single User (You)**
```bash
# Terminal 1: Server is already running ✅
# Terminal 2: Frontend is already running ✅

# Browser: Go to http://localhost:5173/
# Type messages and test features
```

### **Test 2: Multiple Browser Windows**
```bash
# Window 1: http://localhost:5173/
# Window 2: http://localhost:5173/ (incognito/private mode)
# Send messages between windows
```

### **Test 3: Web + Desktop Client**
```bash
# Terminal 3: Start desktop client
java -cp target/classes com.cryptochat.CryptochatApplication_Simple client

# Browser: http://localhost:5173/
# Test communication between web and desktop
```

---

## 🌐 **Network Setup for Friends:**

### **Local Network (Same WiFi):**
```bash
# Find your IP address
ipconfig  # Windows

# Share these URLs:
# Frontend: http://192.168.1.XXX:5173/
# Your friends connect to same server automatically
```

### **Internet Access (Using ngrok):**
```bash
# Terminal 1: Share frontend
npx ngrok http 5173

# Terminal 2: Share backend (if needed)  
npx ngrok http 8080

# Send ngrok URLs to friends
```

### **Cloud Deployment:**
```bash
# Deploy frontend to Netlify/Vercel
npm run build
# Upload 'dist' folder

# Deploy Java server to cloud (Heroku/AWS)
# Update frontend environment variables
```

---

## 🔧 **How Communication Works:**

```
User A (Web) ──┐
               ├──► Java Server (localhost:8080) ──► Supabase Database
User B (Web) ──┤           │
               │           ├──► AES Encryption
User C (Desktop)────────────┤
                           └──► Steganography Engine
```

### **Message Flow:**
1. **User types message** in web/desktop interface
2. **Frontend/Client sends** to Java server (localhost:8080)
3. **Java server processes** (encrypt, hide in image if selected)
4. **Message stored** in Supabase database
5. **All connected clients** receive the message
6. **Automatic decryption** for recipients

---

## 🎯 **What Your Friends Need:**

### **For Web Access:**
```
Just send them: http://YOUR_IP:5173/
or ngrok URL if using internet sharing
```

### **For Desktop Client:**
```
1. Give them the Java files
2. They compile: javac -d target/classes src/main/java/com/cryptochat/server/*.java src/main/java/com/cryptochat/client/*.java src/main/java/com/cryptochat/CryptochatApplication_Simple.java
3. They run: java -cp target/classes com.cryptochat.CryptochatApplication_Simple client
4. They connect to: YOUR_IP:8080
```

---

## 🔐 **Security Features in Action:**

### **Encryption:**
- Toggle the "🔒 Encrypted" button in web interface
- All messages encrypted with AES-256 before transmission
- Keys managed automatically by Java server

### **Steganography:**
- Enable "Steganography Mode" in web interface
- Upload an image file (PNG recommended)
- Your message gets hidden inside the image
- Recipients can extract the hidden message

### **Multi-User Security:**
- Each user gets unique session keys
- Messages encrypted end-to-end
- No plaintext storage in database

---

## 🚨 **Troubleshooting:**

### **Problem: "Can't connect"**
```bash
# Check if server is running
netstat -an | findstr 8080  # Should show LISTENING

# Restart server if needed
# Ctrl+C to stop, then restart
```

### **Problem: "Frontend not loading"**
```bash
# Check if frontend is running
# Should see: Local: http://localhost:5173/

# Restart if needed
npm run dev
```

### **Problem: "Messages not syncing"**
```bash
# Check Supabase configuration in .env
# Verify server logs for errors
```

---

## 🎉 **You're Ready to Communicate!**

Your platform is **fully functional** with:
- ✅ **Web interface** - Modern React frontend
- ✅ **Java server** - Handling encryption & steganography  
- ✅ **Desktop client** - Java Swing GUI
- ✅ **Database ready** - Supabase integration configured

**Start chatting securely with encrypted messages and steganography!** 🔐💬
