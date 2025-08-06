import { supabase } from '../supabaseClient'
import { encryptionService } from './encryption'

/**
 * Authentication Service for Cryptochat X
 * Handles user registration, login, and key management
 */
export class AuthService {
  constructor() {
    this.currentUser = null;
    this.userKey = null;
  }

  /**
   * Register a new user with encryption key generation
   */
  async register(username, email, password) {
    try {
      console.log('🔐 Registering new user:', username);

      // Generate encryption key for the user
      const { key, exportedKey } = await encryptionService.generateKey();

      // Create user account in Supabase Auth
      const { data: authData, error: authError } = await supabase.auth.signUp({
        email,
        password,
        options: {
          data: {
            username: username
          }
        }
      });

      if (authError) {
        throw new Error(`Registration failed: ${authError.message}`);
      }

      // Store user profile with encryption key
      const { data: userProfile, error: profileError } = await supabase
        .from('users')
        .insert([
          {
            id: authData.user.id,
            username,
            email,
            public_key: exportedKey, // Store the encryption key
            is_online: true,
            last_active: new Date().toISOString()
          }
        ])
        .select()
        .single();

      if (profileError) {
        console.error('Profile creation error:', profileError);
        // Continue anyway - the auth account was created
      }

      // Store key locally for immediate use
      this.currentUser = {
        id: authData.user.id,
        username,
        email,
        encryptionKey: exportedKey
      };
      this.userKey = key;

      console.log('✅ User registered successfully');
      return {
        success: true,
        user: this.currentUser,
        needsVerification: !authData.user.email_confirmed_at
      };

    } catch (error) {
      console.error('Registration error:', error);
      return {
        success: false,
        error: error.message
      };
    }
  }

  /**
   * Login existing user
   */
  async login(email, password) {
    try {
      console.log('🔑 Logging in user:', email);

      // Authenticate with Supabase
      const { data: authData, error: authError } = await supabase.auth.signInWithPassword({
        email,
        password
      });

      if (authError) {
        throw new Error(`Login failed: ${authError.message}`);
      }

      // Get user profile and encryption key
      const { data: userProfile, error: profileError } = await supabase
        .from('users')
        .select('*')
        .eq('id', authData.user.id)
        .single();

      if (profileError) {
        throw new Error(`Profile not found: ${profileError.message}`);
      }

      // Import the user's encryption key
      let userKey = null;
      if (userProfile.public_key) {
        try {
          userKey = await encryptionService.importKey(userProfile.public_key);
        } catch (keyError) {
          console.warn('Could not import encryption key:', keyError);
        }
      }

      // Update user online status
      await supabase
        .from('users')
        .update({
          is_online: true,
          last_active: new Date().toISOString()
        })
        .eq('id', authData.user.id);

      this.currentUser = {
        id: authData.user.id,
        username: userProfile.username,
        email: userProfile.email,
        encryptionKey: userProfile.public_key
      };
      this.userKey = userKey;

      console.log('✅ User logged in successfully');
      return {
        success: true,
        user: this.currentUser
      };

    } catch (error) {
      console.error('Login error:', error);
      return {
        success: false,
        error: error.message
      };
    }
  }

  /**
   * Quick demo login (for testing without email verification)
   */
  async quickLogin(username) {
    try {
      console.log('🚀 Quick demo login:', username);

      // Generate a demo user with encryption key
      const { key, exportedKey } = await encryptionService.generateKey();

      // Create/update demo user
      const demoUser = {
        id: `demo-${username}-${Date.now()}`,
        username,
        email: `${username}@demo.cryptochat`,
        encryptionKey: exportedKey
      };

      // Store in Supabase (or demo storage)
      try {
        await supabase.from('users').insert([
          {
            id: demoUser.id,
            username,
            email: demoUser.email,
            password_hash: 'demo_hash',
            public_key: exportedKey,
            is_online: true,
            last_active: new Date().toISOString()
          }
        ]);
      } catch (dbError) {
        console.log('Demo mode - user stored locally');
      }

      this.currentUser = demoUser;
      this.userKey = key;

      return {
        success: true,
        user: demoUser
      };

    } catch (error) {
      console.error('Quick login error:', error);
      return {
        success: false,
        error: error.message
      };
    }
  }

  /**
   * Logout user
   */
  async logout() {
    try {
      if (this.currentUser) {
        // Set user offline in database
        await supabase
          .from('users')
          .update({
            is_online: false,
            last_active: new Date().toISOString()
          })
          .eq('id', this.currentUser.id);

        // Sign out from Supabase auth
        await supabase.auth.signOut();
      }

      this.currentUser = null;
      this.userKey = null;

      return { success: true };
    } catch (error) {
      console.error('Logout error:', error);
      return { success: false, error: error.message };
    }
  }

  /**
   * Get current user info
   */
  getCurrentUser() {
    return this.currentUser;
  }

  /**
   * Get user's encryption key
   */
  getUserKey() {
    return this.userKey;
  }

  /**
   * Check if user is authenticated
   */
  isAuthenticated() {
    return this.currentUser !== null;
  }
}

// Export singleton instance
export const authService = new AuthService();
