import { createClient } from '@supabase/supabase-js'
import { SUPABASE_CONFIG } from './config/supabase'
import { encryptionService } from './services/encryption'

// Create Supabase client
let supabase = null;

// Initialize Supabase (will use demo mode if credentials not configured)
if (SUPABASE_CONFIG.demoMode || !SUPABASE_CONFIG.url.includes('supabase.co')) {
  console.log('🔧 Running in demo mode - replace with real Supabase credentials for production');
  // Demo mode - create mock client
  supabase = {
    auth: {
      signUp: async () => ({ data: { user: { id: 'demo-' + Date.now() } }, error: null }),
      signInWithPassword: async () => ({ data: { user: { id: 'demo-' + Date.now() } }, error: null }),
      signOut: async () => ({ error: null }),
      getUser: async () => ({ data: { user: { id: 'demo-user' } }, error: null })
    },
    from: (table) => ({
      insert: async () => ({ data: [{ id: 'demo-' + Date.now() }], error: null }),
      select: () => ({
        eq: () => ({
          single: async () => ({ data: null, error: { code: 'PGRST116' } }),
          order: () => ({
            limit: async () => ({ data: [], error: null })
          })
        }),
        order: () => ({
          limit: async () => ({ data: [], error: null })
        })
      }),
      update: () => ({
        eq: () => ({
          select: async () => ({ data: [], error: null })
        })
      })
    }),
    channel: () => ({
      on: () => ({ subscribe: () => ({}) }),
      subscribe: () => ({})
    })
  };
} else {
  supabase = createClient(SUPABASE_CONFIG.url, SUPABASE_CONFIG.anonKey);
}

export { supabase };

// User management functions
export const userService = {
  // Register a new user
  async registerUser(username, email, password) {
    try {
      // First, create the user account
      const { data: authData, error: authError } = await supabase.auth.signUp({
        email,
        password,
      })

      if (authError) throw authError

      // Then, add user details to our users table
      const { data: userData, error: userError } = await supabase
        .from('users')
        .insert([
          {
            id: authData.user.id,
            username,
            email,
            is_online: true,
            last_active: new Date().toISOString()
          }
        ])
        .select()

      if (userError) throw userError

      return { success: true, user: userData[0] }
    } catch (error) {
      console.error('Registration error:', error)
      return { success: false, error: error.message }
    }
  },

  // Login user
  async loginUser(email, password) {
    try {
      const { data, error } = await supabase.auth.signInWithPassword({
        email,
        password,
      })

      if (error) throw error

      // Update user status to online
      await this.setUserOnline(data.user.id, true)

      return { success: true, user: data.user }
    } catch (error) {
      console.error('Login error:', error)
      return { success: false, error: error.message }
    }
  },

  // Quick login with just username (for demo/testing)
  async quickLogin(username) {
    try {
      // Check if user exists
      const { data: existingUser, error: checkError } = await supabase
        .from('users')
        .select('*')
        .eq('username', username)
        .single()

      if (checkError && checkError.code !== 'PGRST116') {
        throw checkError
      }

      if (existingUser) {
        // User exists, set them online
        const { data: updatedUser, error: updateError } = await supabase
          .from('users')
          .update({ 
            is_online: true, 
            last_active: new Date().toISOString() 
          })
          .eq('id', existingUser.id)
          .select()

        if (updateError) throw updateError

        return { success: true, user: existingUser }
      } else {
        // Create new user
        const { data: newUser, error: createError } = await supabase
          .from('users')
          .insert([
            {
              username,
              email: `${username}@cryptochat.demo`, // Demo email
              password_hash: 'demo_hash', // Demo password hash
              is_online: true,
              last_active: new Date().toISOString()
            }
          ])
          .select()

        if (createError) throw createError

        return { success: true, user: newUser[0] }
      }
    } catch (error) {
      console.error('Quick login error:', error)
      return { success: false, error: error.message }
    }
  },

  // Set user online/offline status
  async setUserOnline(userId, isOnline) {
    try {
      const { error } = await supabase
        .from('users')
        .update({ 
          is_online: isOnline, 
          last_active: new Date().toISOString() 
        })
        .eq('id', userId)

      if (error) throw error
      return { success: true }
    } catch (error) {
      console.error('Set user online error:', error)
      return { success: false, error: error.message }
    }
  },

  // Get all online users
  async getOnlineUsers() {
    try {
      const { data, error } = await supabase
        .from('users')
        .select('id, username, last_active')
        .eq('is_online', true)
        .order('last_active', { ascending: false })

      if (error) throw error
      return { success: true, users: data }
    } catch (error) {
      console.error('Get online users error:', error)
      return { success: false, error: error.message, users: [] }
    }
  },

  // Logout user
  async logoutUser(userId) {
    try {
      // Set user offline
      await this.setUserOnline(userId, false)

      // Sign out from Supabase auth (if using auth)
      const { error } = await supabase.auth.signOut()
      if (error) throw error

      return { success: true }
    } catch (error) {
      console.error('Logout error:', error)
      return { success: false, error: error.message }
    }
  }
}

// Message management functions
export const messageService = {
  // Save message to database
  async saveMessage(message) {
    try {
      const { data, error } = await supabase
        .from('messages')
        .insert([
          {
            content: message.content,
            sender_id: message.senderId,
            session_id: message.sessionId || null,
            is_encrypted: message.isEncrypted || false,
            has_steganography: message.hasSteganography || false,
            message_type: message.type || 'text'
          }
        ])
        .select('*, users(username)')

      if (error) throw error
      return { success: true, message: data[0] }
    } catch (error) {
      console.error('Save message error:', error)
      return { success: false, error: error.message }
    }
  },

  // Get messages for a session
  async getMessages(sessionId = null, limit = 50) {
    try {
      let query = supabase
        .from('messages')
        .select('*, users(username)')
        .order('created_at', { ascending: true })
        .limit(limit)

      if (sessionId) {
        query = query.eq('session_id', sessionId)
      } else {
        query = query.is('session_id', null) // Get global messages
      }

      const { data, error } = await query

      if (error) throw error
      return { success: true, messages: data }
    } catch (error) {
      console.error('Get messages error:', error)
      return { success: false, error: error.message, messages: [] }
    }
  },

  // Subscribe to real-time messages
  subscribeToMessages(callback, sessionId = null) {
    const channel = supabase
      .channel('messages')
      .on(
        'postgres_changes',
        {
          event: 'INSERT',
          schema: 'public',
          table: 'messages',
          filter: sessionId ? `session_id=eq.${sessionId}` : 'session_id=is.null'
        },
        (payload) => {
          callback(payload.new)
        }
      )
      .subscribe()

    return channel
  }
}

// Session management functions
export const sessionService = {
  // Create a new chat session
  async createSession(sessionName, createdBy) {
    try {
      const { data, error } = await supabase
        .from('chat_sessions')
        .insert([
          {
            session_name: sessionName,
            created_by: createdBy,
            session_key_hash: 'demo_key_hash' // Demo key hash
          }
        ])
        .select()

      if (error) throw error
      return { success: true, session: data[0] }
    } catch (error) {
      console.error('Create session error:', error)
      return { success: false, error: error.message }
    }
  },

  // Join a session
  async joinSession(sessionId, userId) {
    try {
      const { data, error } = await supabase
        .from('session_participants')
        .insert([
          {
            session_id: sessionId,
            user_id: userId,
            joined_at: new Date().toISOString()
          }
        ])
        .select()

      if (error) throw error
      return { success: true }
    } catch (error) {
      console.error('Join session error:', error)
      return { success: false, error: error.message }
    }
  }
}
