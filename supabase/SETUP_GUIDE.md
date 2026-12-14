# Panduan Setup Supabase & Login Google untuk Almi 2.0

Panduan langkah demi langkah ini memungkinkan Anda menghubungkan **Almi 2.0** (Web PWA, iOS `.ipa`, dan Android APK) ke backend **Supabase** milik Anda sendiri tanpa perlu membagikan `service_role` key ke siapa pun.

---

## Langkah 1: Buat Project Supabase (Gratis)
1. Buka [https://supabase.com](https://supabase.com) dan masuk / buat akun.
2. Klik **New project**, beri nama misalnya `almi-prod`, pilih region **Singapore (`ap-southeast-1`)** agar latency paling cepat di Indonesia, lalu buat password database yang kuat.
3. Tunggu 1–2 menit hingga project selesai disiapkan.

---

## Langkah 2: Jalankan Skema Database & Keamanan RLS
1. Di menu kiri dashboard Supabase, buka **SQL Editor** → klik **New query**.
2. Salin seluruh isi file `supabase/schema.sql` dari repository ini dan tempelkan ke SQL Editor.
3. Klik **Run** — pastikan muncul status **Success**.
   - Skrip ini otomatis membuat tabel `profiles`, `expenses`, `categories`, `bookmarks`, `user_budgets`, `device_sessions`, mengaktifkan **Row Level Security (RLS)** di setiap baris, membuat bucket Storage `avatars`, serta 3 fungsi RPC aman (`soft_delete_all_my_expenses`, `delete_my_account`, dan `get_admin_stats`).

---

## Langkah 3: Atur Redirect URL di Supabase Auth
1. Buka **Authentication → URL Configuration**.
2. Isi **Site URL**:
   ```
   https://simple-note-umber.vercel.app
   ```
3. Pada **Redirect URLs**, tambahkan seluruh alamat berikut satu per satu:
   - `https://simple-note-umber.vercel.app/`
   - `https://simple-note-umber.vercel.app/**`
   - `http://localhost:8080/`
   - `http://127.0.0.1:8788/`
   - `almi://auth-callback`
4. Klik **Save**.

---

## Langkah 4: Aktifkan Login dengan Google (Satu Client ID untuk Web, iOS & Android)
1. Buka [Google Cloud Console](https://console.cloud.google.com/) → buat project baru bernama `Almi`.
2. Buka **APIs & Services → OAuth consent screen**:
   - Pilih **External**.
   - App name: `Almi`, masukkan email dukungan Anda.
   - Application home page: `https://simple-note-umber.vercel.app`
   - Privacy policy link: `https://simple-note-umber.vercel.app/privacy.html`
   - Terms of service link: `https://simple-note-umber.vercel.app/terms.html`
   - Simpan dan klik **Publish App** saat siap dipakai publik.
3. Buka **APIs & Services → Credentials → Create Credentials → OAuth client ID**:
   - Application type: **Web application** (cukup satu tipe ini saja untuk Web, iOS `.ipa`, maupun Android Custom Tabs!).
   - **Authorized redirect URIs**: salin *Callback URL* dari Supabase (**Authentication → Providers → Google**, biasanya berbentuk `https://<PROJECT-REF>.supabase.co/auth/v1/callback`).
   - Klik **Create**, lalu salin **Client ID** dan **Client Secret**.
4. Kembali ke dashboard Supabase → **Authentication → Providers → Google**:
   - Aktifkan toggle **Google Enabled**.
   - Tempelkan **Client ID** dan **Client Secret** dari langkah 3, lalu klik **Save**.

---

## Langkah 5: Tempelkan `SUPABASE_URL` & `SUPABASE_ANON_KEY` ke Kode Almi
Di Supabase, buka **Project Settings → API**, lalu salin **Project URL** dan **anon / public key** *(aman berada di sisi klien karena seluruh tabel dikunci oleh RLS)*:

1. **Web PWA & iOS `.ipa`**: Buka `simpleNote-ios/supabase-config.js`, isi:
   ```js
   url: 'https://<PROJECT-REF>.supabase.co',
   anonKey: '<ANON-PUBLIC-KEY>'
   ```
2. **Android Native**: Buka `simpleNote-android/app/src/main/java/com/simplenote/app/data/remote/SupabaseConfig.kt`, isi:
   ```kotlin
   const val SUPABASE_URL = "https://<PROJECT-REF>.supabase.co"
   const val SUPABASE_ANON_KEY = "<ANON-PUBLIC-KEY>"
   ```

---

## Langkah 6: Aktifkan Panel Admin Hanya untuk Akun Anda
Setelah Anda mendaftar dan login pertama kali di Almi, jalankan 1 baris SQL ini di **SQL Editor** Supabase (ganti dengan email akun Anda):
```sql
UPDATE public.profiles
SET is_admin = TRUE
WHERE email = 'email-anda@contoh.com';
```
Setelah itu, menu **Panel admin** akan muncul secara otomatis di tab Pengaturan khusus pada akun Anda.

---

## Langkah 7 (Opsional Nanti): Ganti Email Bawaan ke Resend SMTP
Saat ini verifikasi email & lupa sandi memakai pengirim bawaan Supabase (dibatasi beberapa email/jam). Ketika Anda sudah memiliki domain kustom (mis. `almi.id`):
1. Daftar gratis di [https://resend.com](https://resend.com) (3.000 email/bulan) dan verifikasi DNS domain Anda.
2. Di Supabase buka **Project Settings → Auth → SMTP Settings**, aktifkan **Enable Custom SMTP**:
   - Host: `smtp.resend.com`, Port: `465`, Username: `resend`, Password: `<RESEND_API_KEY>`, Sender: `halo@domain-anda.com`.
3. Simpan — tidak ada satu pun baris kode aplikasi yang perlu diubah.
