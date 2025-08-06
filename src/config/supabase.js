// Supabase Configuration - Replace with your actual Supabase credentials
export const SUPABASE_CONFIG = {
  // Replace these with your actual Supabase project credentials
  url: 'https://your-project-ref.supabase.co',
  anonKey: 'your-anon-key-here',
  
  // For demo purposes, you can use these demo values (won't work with real Supabase)
  demoMode: true
};

// Instructions to get real Supabase credentials:
/*
1. Go to https://supabase.com
2. Create a free account
3. Create a new project
4. Go to Settings > API
5. Copy your Project URL and anon/public key
6. Replace the values above
7. Set demoMode to false

Your database schema is already created in:
supabase/migrations/20250806050732_patient_beacon.sql

To apply the schema:
1. Install Supabase CLI: npm install -g supabase
2. Run: supabase link --project-ref your-project-ref
3. Run: supabase db push
*/
