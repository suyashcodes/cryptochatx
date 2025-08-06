import { supabase } from '../supabaseClient'
import { encryptionService } from './encryption'
import { authService } from './auth'

/**
 * Messaging Service for Cryptochat X
 * Handles encrypted message sending, receiving, and real-time updates
 */
export class MessagingService {
  constructor() {
    this.messageChannel = null;
    this.onlineUsersChannel = null;
    this.messageCallbacks = [];
    this.userCallbacks = [];
  }

  /**
   * Send an encrypted message
   */
  async sendMessage(content, options = {}) {
    try {
      const currentUser = authService.getCurrentUser();
      const userKey = authService.getUserKey();

      if (!currentUser) {
        throw new Error('User not authenticated');
      }

      console.log('📤 Sending message:', content.substring(0, 50) + '...');

      let finalContent = content;
      let isEncrypted = false;

      // Encrypt message if encryption is enabled and user has a key
      if (options.encrypt && userKey) {
        try {
          finalContent = await encryptionService.encryptMessage(content, userKey);
          isEncrypted = true;
          console.log('🔐 Message encrypted');
        } catch (encError) {
          console.warn('Encryption failed, sending plain text:', encError);
        }
      }

      // Save to database
      const messageData = {
        content: finalContent,
        sender_id: currentUser.id,
        is_encrypted: isEncrypted,
        has_steganography: options.steganography || false,
        message_type: options.steganography ? 'image' : 'text',
        session_id: options.sessionId || null
      };

      const { data, error } = await supabase
        .from('messages')
        .insert([messageData])
        .select(`
          *,
          users:sender_id (
            username,
            public_key
          )
        `)
        .single();

      if (error) {
        throw error;
      }

      console.log('✅ Message saved to database');

      return {
        success: true,
        message: {
          id: data.id,
          content: content, // Return original content for local display
          sender: currentUser.username,
          senderId: currentUser.id,
          timestamp: new Date(data.created_at),
          isEncrypted,
          isHidden: options.steganography || false,
          type: options.steganography ? 'image' : 'text'
        }
      };

    } catch (error) {
      console.error('Send message error:', error);
      return {
        success: false,
        error: error.message
      };
    }
  }

  /**
   * Get recent messages and decrypt them
   */
  async getMessages(limit = 50, sessionId = null) {
    try {
      console.log('📥 Fetching messages...');

      let query = supabase
        .from('messages')
        .select(`
          *,
          users:sender_id (
            username,
            public_key
          )
        `)
        .order('created_at', { ascending: true })
        .limit(limit);

      if (sessionId) {
        query = query.eq('session_id', sessionId);
      } else {
        query = query.is('session_id', null);
      }

      const { data, error } = await query;

      if (error) {
        throw error;
      }

      const currentUser = authService.getCurrentUser();
      const userKey = authService.getUserKey();

      // Process and decrypt messages
      const processedMessages = await Promise.all(
        data.map(async (msg) => {
          let content = msg.content;

          // Decrypt message if it's encrypted and we have the key
          if (msg.is_encrypted && userKey && msg.sender_id === currentUser?.id) {
            try {
              content = await encryptionService.decryptMessage(msg.content, userKey);
              console.log('🔓 Message decrypted');
            } catch (decError) {
              console.warn('Decryption failed:', decError);
              content = '[Encrypted Message - Cannot Decrypt]';
            }
          } else if (msg.is_encrypted && msg.sender_id !== currentUser?.id) {
            // Can't decrypt messages from other users without shared keys
            content = '[🔒 Encrypted Message]';
          }

          return {
            id: msg.id,
            content,
            sender: msg.users?.username || 'Unknown',
            senderId: msg.sender_id,
            timestamp: new Date(msg.created_at),
            isEncrypted: msg.is_encrypted,
            isHidden: msg.has_steganography,
            type: msg.message_type
          };
        })
      );

      console.log(`✅ Loaded ${processedMessages.length} messages`);

      return {
        success: true,
        messages: processedMessages
      };

    } catch (error) {
      console.error('Get messages error:', error);
      return {
        success: false,
        error: error.message,
        messages: []
      };
    }
  }

  /**
   * Get online users
   */
  async getOnlineUsers() {
    try {
      const { data, error } = await supabase
        .from('users')
        .select('id, username, last_active')
        .eq('is_online', true)
        .order('last_active', { ascending: false });

      if (error) {
        throw error;
      }

      return {
        success: true,
        users: data.map(user => ({
          id: user.id,
          username: user.username,
          lastActive: new Date(user.last_active)
        }))
      };

    } catch (error) {
      console.error('Get online users error:', error);
      return {
        success: false,
        error: error.message,
        users: []
      };
    }
  }

  /**
   * Subscribe to real-time messages
   */
  subscribeToMessages(callback, sessionId = null) {
    try {
      console.log('🔄 Subscribing to real-time messages...');

      const channelName = sessionId ? `messages:${sessionId}` : 'messages:global';
      
      this.messageChannel = supabase
        .channel(channelName)
        .on(
          'postgres_changes',
          {
            event: 'INSERT',
            schema: 'public',
            table: 'messages',
            filter: sessionId ? `session_id=eq.${sessionId}` : 'session_id=is.null'
          },
          async (payload) => {
            console.log('📨 New message received:', payload.new);

            // Get sender info
            const { data: senderData } = await supabase
              .from('users')
              .select('username, public_key')
              .eq('id', payload.new.sender_id)
              .single();

            const currentUser = authService.getCurrentUser();
            const userKey = authService.getUserKey();

            let content = payload.new.content;

            // Try to decrypt if it's an encrypted message from current user
            if (payload.new.is_encrypted && userKey && payload.new.sender_id === currentUser?.id) {
              try {
                content = await encryptionService.decryptMessage(payload.new.content, userKey);
              } catch (decError) {
                content = '[Decryption Failed]';
              }
            } else if (payload.new.is_encrypted && payload.new.sender_id !== currentUser?.id) {
              content = '[🔒 Encrypted Message]';
            }

            const message = {
              id: payload.new.id,
              content,
              sender: senderData?.username || 'Unknown',
              senderId: payload.new.sender_id,
              timestamp: new Date(payload.new.created_at),
              isEncrypted: payload.new.is_encrypted,
              isHidden: payload.new.has_steganography,
              type: payload.new.message_type
            };

            callback(message);
          }
        )
        .subscribe();

      return this.messageChannel;

    } catch (error) {
      console.error('Subscribe to messages error:', error);
      return null;
    }
  }

  /**
   * Subscribe to online users updates
   */
  subscribeToOnlineUsers(callback) {
    try {
      console.log('👥 Subscribing to online users updates...');

      this.onlineUsersChannel = supabase
        .channel('online-users')
        .on(
          'postgres_changes',
          {
            event: '*',
            schema: 'public',
            table: 'users'
          },
          async () => {
            // Refresh online users list
            const result = await this.getOnlineUsers();
            if (result.success) {
              callback(result.users);
            }
          }
        )
        .subscribe();

      return this.onlineUsersChannel;

    } catch (error) {
      console.error('Subscribe to online users error:', error);
      return null;
    }
  }

  /**
   * Unsubscribe from all channels
   */
  unsubscribeAll() {
    try {
      if (this.messageChannel) {
        this.messageChannel.unsubscribe();
        this.messageChannel = null;
      }
      if (this.onlineUsersChannel) {
        this.onlineUsersChannel.unsubscribe();
        this.onlineUsersChannel = null;
      }
      console.log('🔕 Unsubscribed from all channels');
    } catch (error) {
      console.error('Unsubscribe error:', error);
    }
  }

  /**
   * Create a new chat session
   */
  async createChatSession(sessionName, participants = []) {
    try {
      const currentUser = authService.getCurrentUser();
      if (!currentUser) {
        throw new Error('User not authenticated');
      }

      // Generate session key for room encryption
      const { sessionKey } = await encryptionService.generateSessionKey();

      const { data, error } = await supabase
        .from('chat_sessions')
        .insert([
          {
            session_name: sessionName,
            created_by: currentUser.id,
            session_key_hash: sessionKey
          }
        ])
        .select()
        .single();

      if (error) {
        throw error;
      }

      // Add participants
      if (participants.length > 0) {
        const participantData = participants.map(userId => ({
          session_id: data.id,
          user_id: userId
        }));

        await supabase
          .from('session_participants')
          .insert(participantData);
      }

      return {
        success: true,
        session: data
      };

    } catch (error) {
      console.error('Create chat session error:', error);
      return {
        success: false,
        error: error.message
      };
    }
  }
}

// Export singleton instance
export const messagingService = new MessagingService();
