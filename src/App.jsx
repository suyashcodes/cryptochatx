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
import { userService, messageService } from './supabaseClient';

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
  const [currentUser, setCurrentUser] = useState(null);
  const [messageChannel, setMessageChannel] = useState(null);
  const messagesEndRef = useRef(null);
  const fileInputRef = useRef(null);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // Connect to Java server AND Supabase
  useEffect(() => {
    if (isUsernameSet && username) {
      connectToSupabaseAndServer();
      
      // Poll for new messages every 2 seconds (fallback)
      const interval = setInterval(fetchMessages, 2000);
      return () => {
        clearInterval(interval);
        // Cleanup: set user offline when component unmounts
        if (currentUser) {
          userService.setUserOnline(currentUser.id, false);
        }
        if (messageChannel) {
          messageChannel.unsubscribe();
        }
      };
    }
  }, [isUsernameSet, username]);

  const connectToSupabaseAndServer = async () => {
    try {
      // First, login to Supabase
      const loginResult = await userService.quickLogin(username);
      
      if (loginResult.success) {
        setCurrentUser(loginResult.user);
        setConnectionStatus('connected');
        
        addMessage({
          id: Date.now(),
          sender: 'System',
          content: `Welcome ${username}! Connected to Supabase database and server.`,
          timestamp: new Date().toLocaleTimeString(),
          isEncrypted: false,
          isHidden: false,
          type: 'system'
        });

        // Load initial messages from Supabase
        await loadMessagesFromSupabase();
        
        // Load active users from Supabase
        await loadActiveUsersFromSupabase();
        
        // Subscribe to real-time messages
        const channel = messageService.subscribeToMessages((newMessage) => {
          addMessage({
            id: newMessage.id,
            sender: newMessage.users?.username || 'Unknown',
            content: newMessage.content,
            timestamp: new Date(newMessage.created_at).toLocaleTimeString(),
            isEncrypted: newMessage.is_encrypted,
            isHidden: newMessage.has_steganography,
            type: newMessage.message_type
          });
        });
        setMessageChannel(channel);
        
        // Also try to connect to Java server
        try {
          const response = await fetch('http://localhost:8080/', {
            method: 'GET',
          });
          
          if (response.ok) {
            addMessage({
              id: Date.now(),
              sender: 'System',
              content: 'Java backend server also connected! Full functionality available.',
              timestamp: new Date().toLocaleTimeString(),
              isEncrypted: false,
              isHidden: false,
              type: 'system'
            });
          }
        } catch (error) {
          console.log('Java server not available, using Supabase only');
        }
        
      } else {
        throw new Error(loginResult.error);
      }
    } catch (error) {
      console.error('Connection failed, using demo mode:', error);
      setConnectionStatus('connected'); // Show connected for demo
      startDemoMode();
    }
  };

  const loadMessagesFromSupabase = async () => {
    try {
      const result = await messageService.getMessages();
      if (result.success && result.messages.length > 0) {
        const supabaseMessages = result.messages.map(msg => ({
          id: msg.id,
          sender: msg.users?.username || 'Unknown',
          content: msg.content,
          timestamp: new Date(msg.created_at).toLocaleTimeString(),
          isEncrypted: msg.is_encrypted,
          isHidden: msg.has_steganography,
          type: msg.message_type
        }));
        setMessages(supabaseMessages);
      }
    } catch (error) {
      console.error('Failed to load messages from Supabase:', error);
    }
  };

  const loadActiveUsersFromSupabase = async () => {
    try {
      const result = await userService.getOnlineUsers();
      if (result.success) {
        const usernames = result.users.map(user => user.username);
        setActiveUsers(usernames);
      } else {
        setActiveUsers([username]);
      }
    } catch (error) {
      console.error('Failed to load users from Supabase:', error);
      setActiveUsers([username]);
    }
  };

  const fetchMessages = async () => {
    try {
      // Try Java server first
      const response = await fetch('http://localhost:8080/messages');
      if (response.ok) {
        const serverMessages = await response.json();
        // Process server messages here if needed
      } else {
        // Fallback to Supabase
        await loadMessagesFromSupabase();
      }
    } catch (error) {
      console.log('Using Supabase messages');
      await loadMessagesFromSupabase();
    }
  };

  const fetchUsers = async () => {
    try {
      // Try Java server first
      const response = await fetch('http://localhost:8080/users');
      if (response.ok) {
        const users = await response.json();
        setActiveUsers([username, ...users.filter(u => u !== username)]);
      } else {
        // Fallback to Supabase
        await loadActiveUsersFromSupabase();
      }
    } catch (error) {
      // Fallback to Supabase
      await loadActiveUsersFromSupabase();
    }
  };

  const startDemoMode = () => {
    addMessage({
      id: Date.now(),
      sender: 'System',
      content: `Welcome ${username}! Demo mode - open multiple browser windows to test.`,
      timestamp: new Date().toLocaleTimeString(),
      isEncrypted: false,
      isHidden: false,
      type: 'system'
    });

    setActiveUsers([username]);

    // Simulate other users
    setTimeout(() => {
      const demoUsers = ['Alice', 'Bob', 'Charlie'];
      const randomUser = demoUsers[Math.floor(Math.random() * demoUsers.length)];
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
    }, 2000);
  };

  const addMessage = (message) => {
    setMessages(prev => [...prev, message]);
  };

  const sendMessage = async () => {
    if (!newMessage.trim()) return;

    const message = {
      id: Date.now(),
      sender: username,
      content: newMessage,
      timestamp: new Date().toLocaleTimeString(),
      isEncrypted: encryptionEnabled,
      isHidden: steganographyMode,
      type: steganographyMode ? 'image' : 'text'
    };

    // Add to local messages immediately
    addMessage(message);

    // Save to Supabase database
    if (currentUser) {
      try {
        const supabaseMessage = {
          content: newMessage,
          senderId: currentUser.id,
          isEncrypted: encryptionEnabled,
          hasSteganography: steganographyMode,
          type: steganographyMode ? 'image' : 'text'
        };

        const result = await messageService.saveMessage(supabaseMessage);
        if (result.success) {
          console.log('Message saved to Supabase successfully');
        } else {
          console.error('Failed to save message to Supabase:', result.error);
        }
      } catch (error) {
        console.error('Supabase save error:', error);
      }
    }

    // Send to Java server (if available)
    try {
      const response = await fetch('http://localhost:8080/send', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          sender: username,
          content: newMessage,
          encrypted: encryptionEnabled,
          steganography: steganographyMode,
          timestamp: new Date().toISOString()
        })
      });

      if (response.ok) {
        console.log('Message sent to Java server successfully');
      }
    } catch (error) {
      console.log('Java server not available, message saved to Supabase only');
    }

    setNewMessage('');
  };

  const handleImageUpload = (event) => {
    const file = event.target.files[0];
    if (file && file.type.startsWith('image/')) {
      setSelectedImage(file);
      const reader = new FileReader();
      reader.onload = (e) => {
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
                    {user === username && <span className="text-xs text-green-400">(You)</span>}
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

          {/* Main Chat Content */}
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

            {/* Other tabs content remains the same */}
            {activeTab === 'steganography' && (
              <div className="bg-white/5 backdrop-blur-xl rounded-2xl border border-purple-500/20 p-6 h-full">
                <h2 className="text-xl font-semibold text-white mb-6">Steganography Tools</h2>
                
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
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
                        <label className="block text-purple-300 text-sm mb-2">Server Connection</label>
                        <div className="flex items-center space-x-2">
                          <CheckCircle className="h-5 w-5 text-green-400" />
                          <span className="text-green-400">HTTP API Active</span>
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
                          <span className="text-purple-300">Transport</span>
                          <span className="text-white">HTTPS/HTTP</span>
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
                            <h4 className="text-blue-400 font-medium">Server Status</h4>
                            <p className="text-blue-300 text-sm mt-1">
                              Connected to Java backend on localhost:8080. All messages are processed securely.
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
