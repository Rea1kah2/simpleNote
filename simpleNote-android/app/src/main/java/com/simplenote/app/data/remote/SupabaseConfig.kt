package com.simplenote.app.data.remote

/**
 * Almi 2.0 — Konfigurasi Supabase Publik (Aman di Klien berkat Postgres RLS).
 * Isi SUPABASE_URL dan SUPABASE_ANON_KEY sesuai panduan supabase/SETUP_GUIDE.md.
 * JANGAN pernah menyimpan service_role key di aplikasi Android.
 */
object SupabaseConfig {
    const val SUPABASE_URL: String = ""
    const val SUPABASE_ANON_KEY: String = ""
    const val REDIRECT_URI: String = "almi://auth-callback"
    const val WEB_LEGAL_ORIGIN: String = "https://simple-note-umber.vercel.app"
    const val ALLOW_LOCAL_DEMO_FALLBACK: Boolean = true

    fun isLiveConfigured(): Boolean {
        return SUPABASE_URL.startsWith("https://") &&
            SUPABASE_URL.contains(".supabase.co") &&
            SUPABASE_ANON_KEY.trim().length > 20
    }
}
