/*
  # Cryptochat X: StegoMessenger Database Schema

  1. New Tables
    - `users` - User accounts and authentication
    - `chat_sessions` - Chat room sessions
    - `messages` - Encrypted chat messages
    - `stego_files` - Steganography file metadata
    - `session_participants` - Many-to-many relationship for chat participants

  2. Security
    - Enable RLS on all tables
    - Add policies for authenticated users
    - Encrypt sensitive data fields

  3. Features
    - Real-time message storage
    - File metadata tracking
    - Session management
    - User authentication
*/

-- Enable necessary extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Users table for authentication and profiles
CREATE TABLE IF NOT EXISTS users (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    username text UNIQUE NOT NULL,
    email text UNIQUE NOT NULL,
    password_hash text NOT NULL,
    public_key text,
    created_at timestamptz DEFAULT now(),
    last_active timestamptz DEFAULT now(),
    is_online boolean DEFAULT false
);

-- Chat sessions table
CREATE TABLE IF NOT EXISTS chat_sessions (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    session_name text NOT NULL DEFAULT 'Untitled Chat',
    created_by uuid REFERENCES users(id) ON DELETE CASCADE,
    session_key_hash text NOT NULL,
    is_active boolean DEFAULT true,
    max_participants integer DEFAULT 10,
    created_at timestamptz DEFAULT now(),
    expires_at timestamptz DEFAULT (now() + interval '24 hours')
);

-- Session participants (many-to-many relationship)
CREATE TABLE IF NOT EXISTS session_participants (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    session_id uuid REFERENCES chat_sessions(id) ON DELETE CASCADE,
    user_id uuid REFERENCES users(id) ON DELETE CASCADE,
    joined_at timestamptz DEFAULT now(),
    left_at timestamptz,
    is_active boolean DEFAULT true,
    UNIQUE(session_id, user_id)
);

-- Messages table for encrypted chat messages
CREATE TABLE IF NOT EXISTS messages (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    session_id uuid REFERENCES chat_sessions(id) ON DELETE CASCADE,
    sender_id uuid REFERENCES users(id) ON DELETE CASCADE,
    message_type text NOT NULL DEFAULT 'text', -- 'text', 'stego', 'file'
    encrypted_content text NOT NULL,
    encryption_method text NOT NULL DEFAULT 'AES-256',
    has_steganography boolean DEFAULT false,
    stego_file_id uuid,
    message_hash text NOT NULL,
    sent_at timestamptz DEFAULT now(),
    delivered_at timestamptz,
    read_at timestamptz
);

-- Steganography files metadata
CREATE TABLE IF NOT EXISTS stego_files (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    message_id uuid REFERENCES messages(id) ON DELETE CASCADE,
    original_filename text NOT NULL,
    file_size bigint NOT NULL,
    image_width integer,
    image_height integer,
    max_capacity integer, -- Maximum characters that can be hidden
    actual_payload_size integer, -- Actual hidden message size
    file_hash text NOT NULL,
    storage_path text NOT NULL,
    created_at timestamptz DEFAULT now()
);

-- Add foreign key constraint for stego_file_id in messages
ALTER TABLE messages 
ADD CONSTRAINT fk_messages_stego_file 
FOREIGN KEY (stego_file_id) REFERENCES stego_files(id) ON DELETE SET NULL;

-- Indexes for better performance
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_online ON users(is_online);
CREATE INDEX IF NOT EXISTS idx_chat_sessions_active ON chat_sessions(is_active);
CREATE INDEX IF NOT EXISTS idx_chat_sessions_created_by ON chat_sessions(created_by);
CREATE INDEX IF NOT EXISTS idx_session_participants_session ON session_participants(session_id);
CREATE INDEX IF NOT EXISTS idx_session_participants_user ON session_participants(user_id);
CREATE INDEX IF NOT EXISTS idx_messages_session ON messages(session_id);
CREATE INDEX IF NOT EXISTS idx_messages_sender ON messages(sender_id);
CREATE INDEX IF NOT EXISTS idx_messages_sent_at ON messages(sent_at);
CREATE INDEX IF NOT EXISTS idx_stego_files_message ON stego_files(message_id);

-- Enable Row Level Security
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE chat_sessions ENABLE ROW LEVEL SECURITY;
ALTER TABLE session_participants ENABLE ROW LEVEL SECURITY;
ALTER TABLE messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE stego_files ENABLE ROW LEVEL SECURITY;

-- RLS Policies for users table
CREATE POLICY "Users can read own profile"
    ON users FOR SELECT
    TO authenticated
    USING (auth.uid() = id);

CREATE POLICY "Users can update own profile"
    ON users FOR UPDATE
    TO authenticated
    USING (auth.uid() = id);

-- RLS Policies for chat_sessions table
CREATE POLICY "Users can read sessions they participate in"
    ON chat_sessions FOR SELECT
    TO authenticated
    USING (
        id IN (
            SELECT session_id FROM session_participants 
            WHERE user_id = auth.uid() AND is_active = true
        )
    );

CREATE POLICY "Users can create chat sessions"
    ON chat_sessions FOR INSERT
    TO authenticated
    WITH CHECK (created_by = auth.uid());

CREATE POLICY "Session creators can update their sessions"
    ON chat_sessions FOR UPDATE
    TO authenticated
    USING (created_by = auth.uid());

-- RLS Policies for session_participants table
CREATE POLICY "Users can read their own participation records"
    ON session_participants FOR SELECT
    TO authenticated
    USING (user_id = auth.uid());

CREATE POLICY "Users can join sessions"
    ON session_participants FOR INSERT
    TO authenticated
    WITH CHECK (user_id = auth.uid());

CREATE POLICY "Users can leave sessions"
    ON session_participants FOR UPDATE
    TO authenticated
    USING (user_id = auth.uid());

-- RLS Policies for messages table
CREATE POLICY "Users can read messages from their sessions"
    ON messages FOR SELECT
    TO authenticated
    USING (
        session_id IN (
            SELECT session_id FROM session_participants 
            WHERE user_id = auth.uid() AND is_active = true
        )
    );

CREATE POLICY "Users can send messages to their sessions"
    ON messages FOR INSERT
    TO authenticated
    WITH CHECK (
        sender_id = auth.uid() AND
        session_id IN (
            SELECT session_id FROM session_participants 
            WHERE user_id = auth.uid() AND is_active = true
        )
    );

-- RLS Policies for stego_files table
CREATE POLICY "Users can read stego files from their messages"
    ON stego_files FOR SELECT
    TO authenticated
    USING (
        message_id IN (
            SELECT id FROM messages 
            WHERE session_id IN (
                SELECT session_id FROM session_participants 
                WHERE user_id = auth.uid() AND is_active = true
            )
        )
    );

CREATE POLICY "Users can create stego files for their messages"
    ON stego_files FOR INSERT
    TO authenticated
    WITH CHECK (
        message_id IN (
            SELECT id FROM messages 
            WHERE sender_id = auth.uid()
        )
    );

-- Functions for real-time features
CREATE OR REPLACE FUNCTION update_user_last_active()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE users 
    SET last_active = now() 
    WHERE id = NEW.sender_id;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_user_activity
    AFTER INSERT ON messages
    FOR EACH ROW
    EXECUTE FUNCTION update_user_last_active();

-- Function to clean up expired sessions
CREATE OR REPLACE FUNCTION cleanup_expired_sessions()
RETURNS void AS $$
BEGIN
    UPDATE chat_sessions 
    SET is_active = false 
    WHERE expires_at < now() AND is_active = true;
    
    UPDATE session_participants 
    SET is_active = false, left_at = now()
    WHERE session_id IN (
        SELECT id FROM chat_sessions WHERE is_active = false
    ) AND is_active = true;
END;
$$ LANGUAGE plpgsql;

-- Create a view for active chat sessions with participant count
CREATE OR REPLACE VIEW active_sessions_view AS
SELECT 
    cs.id,
    cs.session_name,
    cs.created_by,
    u.username as creator_name,
    cs.created_at,
    cs.expires_at,
    COUNT(sp.user_id) as participant_count,
    cs.max_participants
FROM chat_sessions cs
JOIN users u ON cs.created_by = u.id
LEFT JOIN session_participants sp ON cs.id = sp.session_id AND sp.is_active = true
WHERE cs.is_active = true
GROUP BY cs.id, cs.session_name, cs.created_by, u.username, cs.created_at, cs.expires_at, cs.max_participants;

-- Sample data for testing (optional)
INSERT INTO users (username, email, password_hash, public_key) VALUES
('alice', 'alice@example.com', 'hashed_password_1', 'public_key_alice'),
('bob', 'bob@example.com', 'hashed_password_2', 'public_key_bob')
ON CONFLICT (username) DO NOTHING;