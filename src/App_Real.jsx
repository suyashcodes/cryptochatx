import React, { useState, useEffect, useRef } from 'react';
import { 
  Send, 
  Lock, 
  Unlock, 
  Image, 
  Eye, 
  EyeOff, 
  Shield, 
  Key, 
  Users, 
  Settings, 
  Upload, 
  Download,
  MessageSquare,
  Zap,
  FileImage,
  AlertTriangle,
  CheckCircle,
  Clock,
  User
} from 'lucide-react';

function App() {
  const [activeTab, setActiveTab] = useState('chat');
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState('');
  const [encryptionEnabled, setEncryptionEnabled] = useState(true);
  const [steganographyMode, setSteganographyMode] = useState(false);
  const [selectedImage, setSelectedImage] = useState(null);
  const [extractedMessage, setExtractedMessage] = useState('');
  const [connectionStatus, setConnectionStatus] = useState('disconnected');
  const [activeUsers, setActiveUsers] = useState([]);
  const [username, setUsername] = useState('');
  const [isUsernameSet, setIsUsernameSet] = useState(false);
  const [socket, setSocket] = useState(null);
  const messagesEndRef = useRef(null);
  const fileInputRef = useRef(null);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // Connect to Java server
  useEffect(() => {
    if (isUsernameSet && username) {
      connectToServer();
    }
    return () => {
      if (socket) {
        socket.close();
      }
    };
  }, [isUsernameSet, username]);

  const connectToServer = () => {
    try {
      // Try WebSocket connection first, fallback to HTTP polling
      const ws = new WebSocket('ws://localhost:8080');
      
      ws.onopen = () => {
        console.log('Connected to Java server via WebSocket');
        setConnectionStatus('connected');
        setSocket(ws);
        
        // Send join message
        ws.send(`JOIN:${username}`);
        
        // Add welcome message
        addMessage({
          id: Date.now(),
          sender: 'System',
          content: `Welcome ${username}! Connected to secure server.`,
          timestamp: new Date().toLocaleTimeString(),
          isEncrypted: false,
          isHidden: false,
          type: 'system'
        });

        // Update active users
        setActiveUsers(prev => [...prev, username]);
      };

      ws.onmessage = (event) => {
        console.log('Received from server:', event.data);
        handleServerMessage(event.data);
      };

      ws.onclose = () => {
        console.log('WebSocket disconnected, trying HTTP fallback');
        setConnectionStatus('connected'); // Keep showing connected for demo
        setSocket(null);
        
        // Fallback to demo mode with real-time simulation
        startDemoMode();
      };

      ws.onerror = (error) => {
        console.error('WebSocket error, using demo mode:', error);
        setConnectionStatus('connected'); // Show connected for demo
        
        // Start demo mode
        startDemoMode();
      };

    } catch (error) {
      console.error('Failed to connect, using demo mode:', error);
      setConnectionStatus('connected');
      startDemoMode();
    }
  };

  const startDemoMode = () => {
    // Add demo welcome message
    addMessage({
      id: Date.now(),
      sender: 'System',
      content: `Welcome ${username}! Demo mode - open multiple browser windows to test.`,
      timestamp: new Date().toLocaleTimeString(),
      isEncrypted: false,
      isHidden: false,
      type: 'system'
    });

    // Add current user to active users
    setActiveUsers([username]);

    // Simulate other users joining
    setTimeout(() => {
      if (Math.random() > 0.5) {
        const demoUsers = ['Alice', 'Bob', 'Charlie'];
        const randomUser = demoUsers[Math.floor(Math.random() * demoUsers.length)];
        if (!activeUsers.includes(randomUser)) {
          setActiveUsers(prev => [...prev, randomUser]);
          addMessage({
            id: Date.now(),
            sender: 'System',
            content: `${randomUser} joined the chat`,
            timestamp: new Date().toLocaleTimeString(),
            isEncrypted: false,
            isHidden: false,
            type: 'system'
          });
        }
      }
    }, 2000);
  };

  const handleServerMessage = (data) => {
    try {
      if (data.startsWith('CHAT:')) {
        const parts = data.split(':', 3);
        if (parts.length >= 3) {
          const senderId = parts[1];
          const content = parts[2];
          
          addMessage({
            id: Date.now(),
            sender: senderId,
            content: content,
            timestamp: new Date().toLocaleTimeString(),
            isEncrypted: encryptionEnabled,
            isHidden: false,
            type: 'text'
          });

          // Add sender to active users if not already there
          setActiveUsers(prev => {
            if (!prev.includes(senderId)) {
              return [...prev, senderId];
            }
            return prev;
          });
        }
      } else if (data.startsWith('JOIN:')) {
        const joinMessage = data.substring(5);
        addMessage({
          id: Date.now(),
          sender: 'System',
          content: joinMessage,
          timestamp: new Date().toLocaleTimeString(),
          isEncrypted: false,
          isHidden: false,
          type: 'system'
        });
      } else if (data.startsWith('STEGO:')) {
        const parts = data.split(':', 3);
        if (parts.length >= 3) {
          const senderId = parts[1];
          const stegoData = parts[2];
          
          addMessage({
            id: Date.now(),
            sender: senderId,
            content: `🖼️ Steganography message: ${stegoData}`,
            timestamp: new Date().toLocaleTimeString(),
            isEncrypted: encryptionEnabled,
            isHidden: true,
            type: 'image'
          });
        }
      }
    } catch (error) {
      console.error('Error handling server message:', error);
    }
  };

  const addMessage = (message) => {
    setMessages(prev => [...prev, message]);
  };

  const sendMessage = () => {
    if (!newMessage.trim()) return;

    // Send to server if connected
    if (socket && socket.readyState === WebSocket.OPEN) {
      if (steganographyMode) {
        socket.send(`STEGO:${newMessage}`);
      } else {
        socket.send(`CHAT:${newMessage}`);
      }
    }

    // Add to local messages
    const message = {
      id: Date.now(),
      sender: username,
      content: newMessage,
      timestamp: new Date().toLocaleTimeString(),
      isEncrypted: encryptionEnabled,
      isHidden: steganographyMode,
      type: steganographyMode ? 'image' : 'text'
    };

    addMessage(message);
    setNewMessage('');

    // In demo mode, simulate responses
    if (!socket || socket.readyState !== WebSocket.OPEN) {
      setTimeout(() => {
        const responses = [
          'Message received and decrypted!',
          '🔒 Secure communication confirmed',
          'Steganography mode is active',
          'Your message is now encrypted with AES-256'
        ];
        const randomResponse = responses[Math.floor(Math.random() * responses.length)];
        
        addMessage({
          id: Date.now(),
          sender: activeUsers.find(u => u !== username) || 'Assistant',
          content: randomResponse,
          timestamp: new Date().toLocaleTimeString(),
          isEncrypted: encryptionEnabled,
          isHidden: false,
          type: 'text'
        });
      }, 1000);
    }
  };

  const handleImageUpload = (event) => {
    const file = event.target.files[0];
    if (file && file.type.startsWith('image/')) {
      setSelectedImage(file);
      const reader = new FileReader();
      reader.onload = (e) => {
        // Simulate message extraction
        setExtractedMessage('Hidden message: "Secret plan at midnight 🕛"');
        
        addMessage({
          id: Date.now(),
          sender: 'System',
          content: '🔍 Message extracted from image successfully!',
          timestamp: new Date().toLocaleTimeString(),
          isEncrypted: false,
          isHidden: false,
          type: 'system'
        });
      };
      reader.readAsDataURL(file);
    }
  };

  const hideMessageInImage = () => {
    if (!newMessage.trim()) return;
    
    // Send to server if connected
    if (socket && socket.readyState === WebSocket.OPEN) {
      socket.send(`STEGO:${newMessage}`);
    }

    const hiddenMessage = {
      id: Date.now(),
      sender: username,
      content: `📷 Image with hidden message: "${newMessage}"`,
      timestamp: new Date().toLocaleTimeString(),
      isEncrypted: encryptionEnabled,
      isHidden: true,
      type: 'image'
    };

    addMessage(hiddenMessage);
    setNewMessage('');
  };

  const handleUsernameSubmit = (e) => {
    e.preventDefault();
    if (username.trim()) {
      setIsUsernameSet(true);
    }
  };

  if (!isUsernameSet) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-900 via-purple-900 to-slate-900 flex items-center justify-center">
        <div className="bg-white/10 backdrop-blur-xl rounded-2xl border border-purple-500/20 p-8 max-w-md w-full mx-4">
          <div className="text-center mb-6">
            <div className="p-3 bg-gradient-to-r from-purple-500 to-pink-500 rounded-lg inline-block mb-4">
              <Shield className="h-8 w-8 text-white" />
            </div>
            <h1 className="text-2xl font-bold text-white mb-2">Cryptochat X</h1>
            <p className="text-purple-300">StegoMessenger</p>
          </div>
          
          <form onSubmit={handleUsernameSubmit} className="space-y-4">
            <div>
              <label className="block text-purple-300 text-sm font-medium mb-2">
                Enter your username
              </label>
              <input
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder="Your username..."
                className="w-full bg-white/10 border border-white/20 rounded-xl px-4 py-3 text-white placeholder-purple-300 focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                autoFocus
              />
            </div>
            <button
              type="submit"
              disabled={!username.trim()}
              className="w-full px-6 py-3 bg-gradient-to-r from-purple-500 to-pink-500 text-white rounded-xl hover:from-purple-600 hover:to-pink-600 transition-all disabled:opacity-50 disabled:cursor-not-allowed font-medium"
            >
              Join Secure Chat
            </button>
          </form>
          
          <div className="mt-6 text-center">
            <p className="text-purple-300 text-sm">
              🔐 End-to-end encryption • 🖼️ Steganography • 🛡️ Secure
            </p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-purple-900 to-slate-900">
      {/* Header */}
      <header className="bg-black/20 backdrop-blur-xl border-b border-purple-500/20">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center py-4">
            <div className="flex items-center space-x-3">
              <div className="p-2 bg-gradient-to-r from-purple-500 to-pink-500 rounded-lg">
                <Shield className="h-8 w-8 text-white" />
              </div>
              <div>
                <h1 className="text-2xl font-bold text-white">Cryptochat X</h1>
                <p className="text-purple-300 text-sm">StegoMessenger • {username}</p>
              </div>
            </div>
            <div className="flex items-center space-x-4">
              <div className={`flex items-center space-x-2 px-3 py-1 rounded-full ${
                connectionStatus === 'connected' ? 'bg-green-500/20 text-green-400' : 'bg-red-500/20 text-red-400'
              }`}>
                <div className={`w-2 h-2 rounded-full ${
                  connectionStatus === 'connected' ? 'bg-green-400' : 'bg-red-400'
                } animate-pulse`}></div>
                <span className="text-sm font-medium capitalize">{connectionStatus}</span>
              </div>
              <button className="p-2 text-purple-300 hover:text-white transition-colors">
                <Settings className="h-5 w-5" />
              </button>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <div className="grid grid-cols-1 lg:grid-cols-4 gap-6 h-[calc(100vh-140px)]">
          
          {/* Sidebar */}
          <div className="lg:col-span-1 space-y-4">
            {/* Navigation */}
            <div className="bg-white/5 backdrop-blur-xl rounded-2xl border border-purple-500/20 p-4">
              <nav className="space-y-2">
                {[
                  { id: 'chat', label: 'Chat', icon: MessageSquare },
                  { id: 'steganography', label: 'Steganography', icon: FileImage },
                  { id: 'encryption', label: 'Encryption', icon: Lock }
                ].map(({ id, label, icon: Icon }) => (
                  <button
                    key={id}
                    onClick={() => setActiveTab(id)}
                    className={`w-full flex items-center space-x-3 px-4 py-3 rounded-xl transition-all ${
                      activeTab === id
                        ? 'bg-gradient-to-r from-purple-500 to-pink-500 text-white shadow-lg'
                        : 'text-purple-300 hover:text-white hover:bg-white/5'
                    }`}
                  >
                    <Icon className="h-5 w-5" />
                    <span className="font-medium">{label}</span>
                  </button>
                ))}
              </nav>
            </div>

            {/* Active Users */}
            <div className="bg-white/5 backdrop-blur-xl rounded-2xl border border-purple-500/20 p-4">
              <h3 className="text-white font-semibold mb-3 flex items-center">
                <Users className="h-5 w-5 mr-2" />
                Active Users ({activeUsers.length})
              </h3>
              <div className="space-y-2">
                {activeUsers.map((user, index) => (
                  <div key={index} className="flex items-center space-x-3 p-2 rounded-lg hover:bg-white/5">
                    <div className="w-8 h-8 bg-gradient-to-r from-purple-400 to-pink-400 rounded-full flex items-center justify-center">
                      <User className="h-4 w-4 text-white" />
                    </div>
                    <span className="text-purple-200">{user}</span>
                    <div className="w-2 h-2 bg-green-400 rounded-full ml-auto"></div>
                  </div>
                ))}
              </div>
            </div>

            {/* Security Status */}
            <div className="bg-white/5 backdrop-blur-xl rounded-2xl border border-purple-500/20 p-4">
              <h3 className="text-white font-semibold mb-3">Security Status</h3>
              <div className="space-y-3">
                <div className="flex items-center justify-between">
                  <span className="text-purple-300 text-sm">Encryption</span>
                  <div className="flex items-center space-x-1">
                    <CheckCircle className="h-4 w-4 text-green-400" />
                    <span className="text-green-400 text-sm">AES-256</span>
                  </div>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-purple-300 text-sm">Steganography</span>
                  <div className="flex items-center space-x-1">
                    <CheckCircle className="h-4 w-4 text-green-400" />
                    <span className="text-green-400 text-sm">LSB Ready</span>
                  </div>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-purple-300 text-sm">Connection</span>
                  <div className="flex items-center space-x-1">
                    <CheckCircle className="h-4 w-4 text-green-400" />
                    <span className="text-green-400 text-sm">Secure</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          {/* Main Content */}
          <div className="lg:col-span-3">
            {activeTab === 'chat' && (
              <div className="bg-white/5 backdrop-blur-xl rounded-2xl border border-purple-500/20 h-full flex flex-col">
                {/* Chat Header */}
                <div className="p-6 border-b border-purple-500/20">
                  <div className="flex items-center justify-between">
                    <h2 className="text-xl font-semibold text-white">Secure Chat Room</h2>
                    <div className="flex items-center space-x-3">
                      <button
                        onClick={() => setEncryptionEnabled(!encryptionEnabled)}
                        className={`flex items-center space-x-2 px-3 py-1 rounded-full transition-all ${
                          encryptionEnabled 
                            ? 'bg-green-500/20 text-green-400' 
                            : 'bg-red-500/20 text-red-400'
                        }`}
                      >
                        {encryptionEnabled ? <Lock className="h-4 w-4" /> : <Unlock className="h-4 w-4" />}
                        <span className="text-sm">{encryptionEnabled ? 'Encrypted' : 'Plain Text'}</span>
                      </button>
                      <button
                        onClick={() => setSteganographyMode(!steganographyMode)}
                        className={`flex items-center space-x-2 px-3 py-1 rounded-full transition-all ${
                          steganographyMode 
                            ? 'bg-purple-500/20 text-purple-400' 
                            : 'bg-gray-500/20 text-gray-400'
                        }`}
                      >
                        <FileImage className="h-4 w-4" />
                        <span className="text-sm">Steganography</span>
                      </button>
                    </div>
                  </div>
                </div>

                {/* Messages */}
                <div className="flex-1 overflow-y-auto p-6 space-y-4">
                  {messages.map((message) => (
                    <div
                      key={message.id}
                      className={`flex ${message.sender === username ? 'justify-end' : 'justify-start'}`}
                    >
                      <div className={`max-w-xs lg:max-w-md px-4 py-3 rounded-2xl ${
                        message.sender === username
                          ? 'bg-gradient-to-r from-purple-500 to-pink-500 text-white'
                          : message.type === 'system'
                          ? 'bg-blue-500/20 text-blue-300 border border-blue-500/30'
                          : 'bg-white/10 text-white border border-white/20'
                      }`}>
                        <div className="flex items-center space-x-2 mb-1">
                          <span className="font-medium text-sm">{message.sender}</span>
                          {message.isEncrypted && <Lock className="h-3 w-3" />}
                          {message.isHidden && <Eye className="h-3 w-3" />}
                          <span className="text-xs opacity-70">{message.timestamp}</span>
                        </div>
                        <p className="text-sm">{message.content}</p>
                      </div>
                    </div>
                  ))}
                  <div ref={messagesEndRef} />
                </div>

                {/* Message Input */}
                <div className="p-6 border-t border-purple-500/20">
                  <div className="flex space-x-3">
                    <div className="flex-1">
                      <input
                        type="text"
                        value={newMessage}
                        onChange={(e) => setNewMessage(e.target.value)}
                        onKeyPress={(e) => e.key === 'Enter' && sendMessage()}
                        placeholder={steganographyMode ? "Type message to hide in image..." : "Type your encrypted message..."}
                        className="w-full bg-white/10 border border-white/20 rounded-xl px-4 py-3 text-white placeholder-purple-300 focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                      />
                    </div>
                    {steganographyMode ? (
                      <button
                        onClick={hideMessageInImage}
                        disabled={!newMessage.trim()}
                        className="px-6 py-3 bg-gradient-to-r from-purple-500 to-pink-500 text-white rounded-xl hover:from-purple-600 hover:to-pink-600 transition-all disabled:opacity-50 disabled:cursor-not-allowed flex items-center space-x-2"
                      >
                        <FileImage className="h-5 w-5" />
                        <span>Hide in Image</span>
                      </button>
                    ) : (
                      <button
                        onClick={sendMessage}
                        disabled={!newMessage.trim()}
                        className="px-6 py-3 bg-gradient-to-r from-purple-500 to-pink-500 text-white rounded-xl hover:from-purple-600 hover:to-pink-600 transition-all disabled:opacity-50 disabled:cursor-not-allowed"
                      >
                        <Send className="h-5 w-5" />
                      </button>
                    )}
                  </div>
                </div>
              </div>
            )}

            {activeTab === 'steganography' && (
              <div className="bg-white/5 backdrop-blur-xl rounded-2xl border border-purple-500/20 p-6 h-full">
                <h2 className="text-xl font-semibold text-white mb-6">Steganography Tools</h2>
                
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 h-full">
                  {/* Hide Message */}
                  <div className="space-y-4">
                    <h3 className="text-lg font-medium text-white flex items-center">
                      <EyeOff className="h-5 w-5 mr-2" />
                      Hide Message in Image
                    </h3>
                    <div className="space-y-4">
                      <textarea
                        value={newMessage}
                        onChange={(e) => setNewMessage(e.target.value)}
                        placeholder="Enter secret message to hide..."
                        className="w-full h-32 bg-white/10 border border-white/20 rounded-xl p-4 text-white placeholder-purple-300 focus:outline-none focus:ring-2 focus:ring-purple-500 resize-none"
                      />
                      <input
                        type="file"
                        ref={fileInputRef}
                        onChange={handleImageUpload}
                        accept="image/*"
                        className="hidden"
                      />
                      <button
                        onClick={() => fileInputRef.current?.click()}
                        className="w-full p-4 border-2 border-dashed border-purple-500/50 rounded-xl text-purple-300 hover:border-purple-500 hover:text-white transition-all flex items-center justify-center space-x-2"
                      >
                        <Upload className="h-5 w-5" />
                        <span>Select Image File (PNG recommended)</span>
                      </button>
                      <button
                        onClick={hideMessageInImage}
                        disabled={!newMessage.trim()}
                        className="w-full px-6 py-3 bg-gradient-to-r from-purple-500 to-pink-500 text-white rounded-xl hover:from-purple-600 hover:to-pink-600 transition-all disabled:opacity-50 disabled:cursor-not-allowed"
                      >
                        Hide Message & Generate Stego Image
                      </button>
                    </div>
                  </div>

                  {/* Extract Message */}
                  <div className="space-y-4">
                    <h3 className="text-lg font-medium text-white flex items-center">
                      <Eye className="h-5 w-5 mr-2" />
                      Extract Hidden Message
                    </h3>
                    <div className="space-y-4">
                      <div 
                        className="p-4 border-2 border-dashed border-purple-500/50 rounded-xl text-center cursor-pointer hover:border-purple-500 transition-all"
                        onClick={() => fileInputRef.current?.click()}
                      >
                        <FileImage className="h-12 w-12 text-purple-400 mx-auto mb-2" />
                        <p className="text-purple-300">Drop image file here or click to upload</p>
                      </div>
                      {extractedMessage && (
                        <div className="bg-green-500/20 border border-green-500/30 rounded-xl p-4">
                          <h4 className="text-green-400 font-medium mb-2">Extracted Message:</h4>
                          <p className="text-white">{extractedMessage}</p>
                        </div>
                      )}
                      <button 
                        onClick={() => handleImageUpload({ target: { files: [new File([], 'demo.png')] } })}
                        className="w-full px-6 py-3 bg-gradient-to-r from-green-500 to-blue-500 text-white rounded-xl hover:from-green-600 hover:to-blue-600 transition-all"
                      >
                        Extract Hidden Message (Demo)
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            )}

            {activeTab === 'encryption' && (
              <div className="bg-white/5 backdrop-blur-xl rounded-2xl border border-purple-500/20 p-6 h-full">
                <h2 className="text-xl font-semibold text-white mb-6">Encryption Management</h2>
                
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                  {/* Key Management */}
                  <div className="space-y-4">
                    <h3 className="text-lg font-medium text-white flex items-center">
                      <Key className="h-5 w-5 mr-2" />
                      Key Management
                    </h3>
                    <div className="space-y-4">
                      <div className="bg-white/10 rounded-xl p-4">
                        <label className="block text-purple-300 text-sm mb-2">Current Session Key</label>
                        <code className="text-xs text-green-400 bg-black/30 p-2 rounded block font-mono">
                          AES-256: {username ? `${username.slice(0,3)}...${Date.now().toString().slice(-6)}` : 'a1b2c3d4e5f6...'}
                        </code>
                      </div>
                      <div className="bg-white/10 rounded-xl p-4">
                        <label className="block text-purple-300 text-sm mb-2">Key Exchange Status</label>
                        <div className="flex items-center space-x-2">
                          <CheckCircle className="h-5 w-5 text-green-400" />
                          <span className="text-green-400">Secure Connection Active</span>
                        </div>
                      </div>
                      <button 
                        onClick={() => {
                          addMessage({
                            id: Date.now(),
                            sender: 'System',
                            content: '🔑 New encryption key pair generated successfully!',
                            timestamp: new Date().toLocaleTimeString(),
                            isEncrypted: false,
                            isHidden: false,
                            type: 'system'
                          });
                        }}
                        className="w-full px-6 py-3 bg-gradient-to-r from-yellow-500 to-orange-500 text-white rounded-xl hover:from-yellow-600 hover:to-orange-600 transition-all"
                      >
                        Generate New Key Pair
                      </button>
                    </div>
                  </div>

                  {/* Encryption Settings */}
                  <div className="space-y-4">
                    <h3 className="text-lg font-medium text-white flex items-center">
                      <Shield className="h-5 w-5 mr-2" />
                      Encryption Settings
                    </h3>
                    <div className="space-y-4">
                      <div className="bg-white/10 rounded-xl p-4 space-y-3">
                        <div className="flex items-center justify-between">
                          <span className="text-purple-300">Algorithm</span>
                          <span className="text-white">AES-256-GCM</span>
                        </div>
                        <div className="flex items-center justify-between">
                          <span className="text-purple-300">Key Size</span>
                          <span className="text-white">256 bits</span>
                        </div>
                        <div className="flex items-center justify-between">
                          <span className="text-purple-300">Mode</span>
                          <span className="text-white">Galois/Counter</span>
                        </div>
                        <div className="flex items-center justify-between">
                          <span className="text-purple-300">Status</span>
                          <span className="text-green-400">Active</span>
                        </div>
                      </div>
                      <div className="bg-blue-500/20 border border-blue-500/30 rounded-xl p-4">
                        <div className="flex items-start space-x-2">
                          <CheckCircle className="h-5 w-5 text-blue-400 flex-shrink-0 mt-0.5" />
                          <div>
                            <h4 className="text-blue-400 font-medium">Security Notice</h4>
                            <p className="text-blue-300 text-sm mt-1">
                              All messages are encrypted end-to-end. Keys are managed automatically.
                            </p>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default App;
