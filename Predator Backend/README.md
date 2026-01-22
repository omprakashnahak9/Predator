# Predator Backend - Supabase Setup

This folder contains the backend configuration for the Predator Security Monitoring app using Supabase.

## Prerequisites

1. **Supabase Account**: Sign up at https://supabase.com
2. **Supabase CLI** (optional but recommended): https://supabase.com/docs/guides/cli

## Quick Setup Guide

### Step 1: Create Supabase Project

1. Go to https://app.supabase.com
2. Click "New Project"
3. Fill in:
   - **Name**: Predator Security
   - **Database Password**: (save this securely)
   - **Region**: Choose closest to your users
4. Click "Create new project" (takes ~2 minutes)

### Step 2: Enable Email Authentication

1. In your Supabase dashboard, go to **Authentication** → **Providers**
2. Find **Email** provider
3. Enable it (should be enabled by default)
4. Configure settings:
   - ✅ Enable email confirmations (optional - disable for testing)
   - ✅ Enable email change confirmations
   - Set "Site URL" to your app's URL (for production)

### Step 3: Create Database Tables

1. Go to **SQL Editor** in Supabase dashboard
2. Copy and paste the contents of `database-setup.sql`
3. Click "Run" to execute

This will create:
- `profiles` table linked to `auth.users`
- Row Level Security (RLS) policies
- Automatic profile creation trigger

### Step 4: Get API Credentials

1. Go to **Settings** → **API**
2. Copy these values:
   - **Project URL**: `https://xxxxx.supabase.co`
   - **anon/public key**: `eyJhbGc...` (long JWT token)
3. Save these for Android app configuration

### Step 5: Configure Android App

Add the credentials to your Android app:
1. Open `Predator App/local.properties`
2. Add:
```properties
supabase.url=https://xxxxx.supabase.co
supabase.key=eyJhbGc...your-anon-key
```

## Files in This Folder

- `README.md` - This file
- `database-setup.sql` - SQL script to create tables and policies
- `test-queries.sql` - Sample queries for testing
- `INTEGRATION_GUIDE.md` - How to integrate with Android app

## Database Schema

### auth.users (Supabase managed)
- `id` (UUID) - Primary key
- `email` (text)
- `encrypted_password` (text)
- `created_at` (timestamp)

### public.profiles (Custom table)
- `id` (UUID) - Primary key, references auth.users(id)
- `email` (text)
- `name` (text)
- `role` (text) - Default: 'owner'
- `created_at` (timestamp)
- `updated_at` (timestamp)

## Security

- Row Level Security (RLS) is enabled
- Users can only read/update their own profile
- Profiles are automatically created when users sign up
- JWT tokens are used for authentication

## Testing

Use the Supabase dashboard to:
1. View registered users: **Authentication** → **Users**
2. View profiles: **Table Editor** → **profiles**
3. Test queries: **SQL Editor**

## Next Steps

After setup:
1. Test registration from Android app
2. Test login from Android app
3. Verify profile creation in Supabase dashboard
4. Test session persistence

## Support

- Supabase Docs: https://supabase.com/docs
- Supabase Discord: https://discord.supabase.com
- Android Integration: See `INTEGRATION_GUIDE.md`
