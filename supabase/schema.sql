-- =============================================================================
-- Almi 2.0 — Multi-User Supabase Postgres Schema, RLS, Storage & Secure RPCs
-- Jalankan satu kali di Supabase Dashboard -> SQL Editor -> New Query -> Run.
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1. PROFILES (1 baris per akun, terikat auth.users)
CREATE TABLE IF NOT EXISTS public.profiles (
  id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  email TEXT,
  display_name TEXT NOT NULL DEFAULT '',
  avatar_url TEXT,
  auth_provider TEXT NOT NULL DEFAULT 'email',
  is_admin BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Trigger otomatis membuat baris profile saat user baru mendaftar (Email / Google)
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_name TEXT;
  v_avatar TEXT;
  v_provider TEXT;
BEGIN
  v_name := COALESCE(
    NULLIF(TRIM(NEW.raw_user_meta_data->>'full_name'), ''),
    NULLIF(TRIM(NEW.raw_user_meta_data->>'name'), ''),
    split_part(COALESCE(NEW.email, 'pengguna'), '@', 1)
  );
  v_avatar := COALESCE(
    NULLIF(TRIM(NEW.raw_user_meta_data->>'avatar_url'), ''),
    NULLIF(TRIM(NEW.raw_user_meta_data->>'picture'), '')
  );
  v_provider := COALESCE(
    NULLIF(TRIM(NEW.raw_app_meta_data->>'provider'), ''),
    'email'
  );

  INSERT INTO public.profiles (id, email, display_name, avatar_url, auth_provider)
  VALUES (NEW.id, NEW.email, v_name, v_avatar, v_provider)
  ON CONFLICT (id) DO UPDATE SET
    email = EXCLUDED.email,
    auth_provider = EXCLUDED.auth_provider,
    avatar_url = COALESCE(public.profiles.avatar_url, EXCLUDED.avatar_url),
    updated_at = now();

  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- Cegah pengguna biasa memodifikasi flag is_admin atau created_at via REST API
CREATE OR REPLACE FUNCTION public.protect_profile_admin_flag()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
  IF current_user IN ('authenticated', 'anon') THEN
    NEW.is_admin := OLD.is_admin;
    NEW.created_at := OLD.created_at;
  END IF;
  NEW.updated_at := now();
  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_protect_profile_admin_flag ON public.profiles;
CREATE TRIGGER trg_protect_profile_admin_flag
  BEFORE UPDATE ON public.profiles
  FOR EACH ROW EXECUTE FUNCTION public.protect_profile_admin_flag();

-- 2. EXPENSES (Pengeluaran & Pemasukan dengan soft-delete tombstone untuk offline-first delta sync)
CREATE TABLE IF NOT EXISTS public.expenses (
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  id TEXT NOT NULL,
  amount BIGINT NOT NULL CHECK (amount >= 0),
  note TEXT NOT NULL DEFAULT '',
  timestamp TIMESTAMPTZ NOT NULL,
  category_id TEXT NOT NULL,
  category_name TEXT NOT NULL,
  category_icon TEXT NOT NULL DEFAULT 'sparkles',
  type TEXT NOT NULL DEFAULT 'expense' CHECK (type IN ('expense', 'income')),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  PRIMARY KEY (user_id, id)
);

CREATE INDEX IF NOT EXISTS idx_expenses_user_updated
  ON public.expenses (user_id, updated_at);

-- 3. CATEGORIES
CREATE TABLE IF NOT EXISTS public.categories (
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  id TEXT NOT NULL,
  name TEXT NOT NULL,
  icon TEXT NOT NULL DEFAULT 'sparkles',
  is_default BOOLEAN NOT NULL DEFAULT FALSE,
  type TEXT NOT NULL DEFAULT 'expense' CHECK (type IN ('expense', 'income')),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  PRIMARY KEY (user_id, id)
);

CREATE INDEX IF NOT EXISTS idx_categories_user_updated
  ON public.categories (user_id, updated_at);

-- 4. BOOKMARKS (Preset 1-Ketuk)
CREATE TABLE IF NOT EXISTS public.bookmarks (
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  id TEXT NOT NULL,
  title TEXT NOT NULL,
  amount BIGINT NOT NULL CHECK (amount >= 0),
  category_id TEXT NOT NULL,
  category_name TEXT NOT NULL,
  category_icon TEXT NOT NULL DEFAULT 'sparkles',
  note TEXT NOT NULL DEFAULT '',
  type TEXT NOT NULL DEFAULT 'expense' CHECK (type IN ('expense', 'income')),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  PRIMARY KEY (user_id, id)
);

CREATE INDEX IF NOT EXISTS idx_bookmarks_user_updated
  ON public.bookmarks (user_id, updated_at);

-- 5. USER BUDGETS (1 baris per user)
CREATE TABLE IF NOT EXISTS public.user_budgets (
  user_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  monthly_total_budget BIGINT NOT NULL DEFAULT 0 CHECK (monthly_total_budget >= 0),
  category_budgets JSONB NOT NULL DEFAULT '{}'::jsonb,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 6. DEVICE SESSIONS (Daftar perangkat aktif & pencabutan sesi jarak jauh)
CREATE TABLE IF NOT EXISTS public.device_sessions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  device_id TEXT NOT NULL,
  device_name TEXT NOT NULL,
  platform TEXT NOT NULL CHECK (platform IN ('web', 'ios', 'android')),
  last_active_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  revoked_at TIMESTAMPTZ NULL,
  UNIQUE (user_id, device_id)
);

CREATE INDEX IF NOT EXISTS idx_device_sessions_user_active
  ON public.device_sessions (user_id, last_active_at DESC);

-- =============================================================================
-- ROW LEVEL SECURITY (RLS): Setiap baris terkunci ketat ke auth.uid()
-- =============================================================================

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.expenses ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.categories ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bookmarks ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_budgets ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.device_sessions ENABLE ROW LEVEL SECURITY;

-- Profiles policies
DROP POLICY IF EXISTS "profiles_select_own" ON public.profiles;
CREATE POLICY "profiles_select_own" ON public.profiles
  FOR SELECT USING (auth.uid() = id);

DROP POLICY IF EXISTS "profiles_insert_own" ON public.profiles;
CREATE POLICY "profiles_insert_own" ON public.profiles
  FOR INSERT WITH CHECK (auth.uid() = id AND is_admin = FALSE);

DROP POLICY IF EXISTS "profiles_update_own" ON public.profiles;
CREATE POLICY "profiles_update_own" ON public.profiles
  FOR UPDATE USING (auth.uid() = id) WITH CHECK (auth.uid() = id);

-- Expenses policies
DROP POLICY IF EXISTS "expenses_all_own" ON public.expenses;
CREATE POLICY "expenses_all_own" ON public.expenses
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

-- Categories policies
DROP POLICY IF EXISTS "categories_all_own" ON public.categories;
CREATE POLICY "categories_all_own" ON public.categories
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

-- Bookmarks policies
DROP POLICY IF EXISTS "bookmarks_all_own" ON public.bookmarks;
CREATE POLICY "bookmarks_all_own" ON public.bookmarks
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

-- Budgets policies
DROP POLICY IF EXISTS "user_budgets_all_own" ON public.user_budgets;
CREATE POLICY "user_budgets_all_own" ON public.user_budgets
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

-- Device sessions policies
DROP POLICY IF EXISTS "device_sessions_all_own" ON public.device_sessions;
CREATE POLICY "device_sessions_all_own" ON public.device_sessions
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

-- =============================================================================
-- STORAGE BUCKET: avatars (256x256 JPEG, maks 1 MB, folder per user_id)
-- =============================================================================

INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
  'avatars',
  'avatars',
  TRUE,
  1048576,
  ARRAY['image/jpeg', 'image/png', 'image/webp']
)
ON CONFLICT (id) DO UPDATE SET
  public = TRUE,
  file_size_limit = 1048576,
  allowed_mime_types = ARRAY['image/jpeg', 'image/png', 'image/webp'];

DROP POLICY IF EXISTS "avatars_public_read" ON storage.objects;
CREATE POLICY "avatars_public_read" ON storage.objects
  FOR SELECT USING (bucket_id = 'avatars');

DROP POLICY IF EXISTS "avatars_owner_insert" ON storage.objects;
CREATE POLICY "avatars_owner_insert" ON storage.objects
  FOR INSERT WITH CHECK (
    bucket_id = 'avatars'
    AND auth.role() = 'authenticated'
    AND (storage.foldername(name))[1] = auth.uid()::text
  );

DROP POLICY IF EXISTS "avatars_owner_update" ON storage.objects;
CREATE POLICY "avatars_owner_update" ON storage.objects
  FOR UPDATE USING (
    bucket_id = 'avatars'
    AND (storage.foldername(name))[1] = auth.uid()::text
  ) WITH CHECK (
    bucket_id = 'avatars'
    AND (storage.foldername(name))[1] = auth.uid()::text
  );

DROP POLICY IF EXISTS "avatars_owner_delete" ON storage.objects;
CREATE POLICY "avatars_owner_delete" ON storage.objects
  FOR DELETE USING (
    bucket_id = 'avatars'
    AND (storage.foldername(name))[1] = auth.uid()::text
  );

-- =============================================================================
-- SECURE RPC FUNCTIONS (Tanpa perlu mengekspos service_role key di klien)
-- =============================================================================

-- 1. Soft-delete semua transaksi milik user yang sedang login
CREATE OR REPLACE FUNCTION public.soft_delete_all_my_expenses()
RETURNS INTEGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_uid UUID := auth.uid();
  v_count INTEGER;
BEGIN
  IF v_uid IS NULL THEN
    RAISE EXCEPTION 'Authentication required' USING ERRCODE = '42501';
  END IF;

  UPDATE public.expenses
  SET deleted_at = now(), updated_at = now()
  WHERE user_id = v_uid AND deleted_at IS NULL;

  GET DIAGNOSTICS v_count = ROW_COUNT;
  RETURN v_count;
END;
$$;

REVOKE ALL ON FUNCTION public.soft_delete_all_my_expenses() FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.soft_delete_all_my_expenses() TO authenticated;

-- 2. Hapus akun permanen beserta seluruh data terkait (syarat wajib App Store & Play Store)
CREATE OR REPLACE FUNCTION public.delete_my_account()
RETURNS BOOLEAN
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, auth
AS $$
DECLARE
  v_uid UUID := auth.uid();
BEGIN
  IF v_uid IS NULL THEN
    RAISE EXCEPTION 'Authentication required' USING ERRCODE = '42501';
  END IF;

  -- CASCADE otomatis menghapus profiles, expenses, categories, bookmarks, user_budgets, device_sessions
  DELETE FROM auth.users WHERE id = v_uid;
  RETURN TRUE;
END;
$$;

REVOKE ALL ON FUNCTION public.delete_my_account() FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.delete_my_account() TO authenticated;

-- 3. Panel Admin Ramah Privasi (hanya angka agregat pengguna — NOL akses ke tabel keuangan)
CREATE OR REPLACE FUNCTION public.get_admin_stats()
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, auth
AS $$
DECLARE
  v_uid UUID := auth.uid();
  v_is_admin BOOLEAN;
  v_total_users BIGINT;
  v_verified_users BIGINT;
  v_active_7d BIGINT;
  v_platforms JSONB;
  v_daily JSONB;
BEGIN
  IF v_uid IS NULL THEN
    RAISE EXCEPTION 'Authentication required' USING ERRCODE = '42501';
  END IF;

  SELECT is_admin INTO v_is_admin FROM public.profiles WHERE id = v_uid;
  IF COALESCE(v_is_admin, FALSE) IS NOT TRUE THEN
    RAISE EXCEPTION 'Forbidden: admin only' USING ERRCODE = '42501';
  END IF;

  SELECT COUNT(*) INTO v_total_users FROM auth.users;
  SELECT COUNT(*) INTO v_verified_users FROM auth.users WHERE email_confirmed_at IS NOT NULL;
  SELECT COUNT(DISTINCT user_id) INTO v_active_7d
  FROM public.device_sessions
  WHERE revoked_at IS NULL AND last_active_at >= now() - INTERVAL '7 days';

  SELECT COALESCE(jsonb_object_agg(platform, cnt), '{}'::jsonb) INTO v_platforms
  FROM (
    SELECT platform, COUNT(*) AS cnt
    FROM public.device_sessions
    WHERE revoked_at IS NULL AND last_active_at >= now() - INTERVAL '30 days'
    GROUP BY platform
  ) p;

  SELECT COALESCE(jsonb_agg(jsonb_build_object('date', to_char(d, 'YYYY-MM-DD'), 'count', COALESCE(c.cnt, 0)) ORDER BY d), '[]'::jsonb)
  INTO v_daily
  FROM generate_series(
    (now() AT TIME ZONE 'Asia/Jakarta')::date - INTERVAL '13 days',
    (now() AT TIME ZONE 'Asia/Jakarta')::date,
    INTERVAL '1 day'
  ) AS d
  LEFT JOIN (
    SELECT (created_at AT TIME ZONE 'Asia/Jakarta')::date AS signup_date, COUNT(*) AS cnt
    FROM auth.users
    WHERE created_at >= now() - INTERVAL '15 days'
    GROUP BY 1
  ) c ON c.signup_date = d::date;

  RETURN jsonb_build_object(
    'total_users', v_total_users,
    'verified_users', v_verified_users,
    'active_7d', v_active_7d,
    'platform_breakdown', v_platforms,
    'daily_signups', v_daily,
    'generated_at', now()
  );
END;
$$;

REVOKE ALL ON FUNCTION public.get_admin_stats() FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.get_admin_stats() TO authenticated;
