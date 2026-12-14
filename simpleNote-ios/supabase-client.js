// ============================================================================
// Almi 2.0 — Zero-Dependency Supabase Auth, PostgREST Delta Sync, Storage & RPC
// Supports both Live Supabase Cloud and Local Sandbox Mock Mode (localhost / UT)
// ============================================================================

(function () {
  const SESSION_KEY = 'almi_auth_session';
  const DEVICE_ID_KEY = 'almi_device_id';
  const PKCE_VERIFIER_KEY = 'almi_pkce_verifier';
  const MOCK_DB_KEY = 'almi_mock_cloud_v2';

  let refreshPromise = null;
  const authListeners = new Set();

  function cfg() {
    return window.ALMI_SUPABASE_CONFIG || {
      url: '',
      anonKey: '',
      mobileRedirectScheme: 'almi://auth-callback',
      isLiveConfigured: () => false,
      isLocalMockActive: () => false
    };
  }

  function isNativeIos() {
    return Boolean(
      typeof window !== 'undefined' &&
      window.Capacitor &&
      typeof window.Capacitor.isNativePlatform === 'function' &&
      window.Capacitor.isNativePlatform()
    );
  }

  function getOrCreateDeviceId() {
    let id = null;
    try { id = localStorage.getItem(DEVICE_ID_KEY); } catch (_) {}
    if (!id) {
      id = 'dev_' + Date.now().toString(36) + '_' + Math.random().toString(36).slice(2, 10);
      try { localStorage.setItem(DEVICE_ID_KEY, id); } catch (_) {}
    }
    return id;
  }

  function detectDeviceInfo() {
    const device_id = getOrCreateDeviceId();
    if (isNativeIos()) {
      return { device_id, device_name: 'iPhone · Aplikasi iOS', platform: 'ios' };
    }
    const ua = navigator.userAgent || '';
    let browser = 'Browser Web';
    if (/CriOS|Chrome/i.test(ua) && !/Edg/i.test(ua)) browser = 'Chrome';
    else if (/Safari/i.test(ua) && !/Chrome/i.test(ua)) browser = 'Safari';
    else if (/Firefox/i.test(ua)) browser = 'Firefox';
    else if (/Edg/i.test(ua)) browser = 'Edge';

    let os = 'Web';
    if (/iPhone/i.test(ua)) os = 'iPhone';
    else if (/iPad/i.test(ua)) os = 'iPad';
    else if (/Android/i.test(ua)) os = 'Android';
    else if (/Macintosh|Mac OS/i.test(ua)) os = 'macOS';
    else if (/Windows/i.test(ua)) os = 'Windows';

    return { device_id, device_name: `${os} · ${browser}`, platform: 'web' };
  }

  function getSession() {
    try {
      const raw = localStorage.getItem(SESSION_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw);
      if (!parsed || !parsed.access_token || !parsed.user?.id) return null;
      return parsed;
    } catch (_) {
      return null;
    }
  }

  function saveSession(session) {
    try {
      if (!session) localStorage.removeItem(SESSION_KEY);
      else localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    } catch (_) {}
    notifyAuth(session);
  }

  function notifyAuth(session) {
    authListeners.forEach((cb) => {
      try { cb(session); } catch (_) {}
    });
  }

  function onAuthStateChange(cb) {
    authListeners.add(cb);
    return () => authListeners.delete(cb);
  }

  function randomBase64Url(byteLen = 32) {
    const arr = new Uint8Array(byteLen);
    crypto.getRandomValues(arr);
    let bin = '';
    arr.forEach((b) => { bin += String.fromCharCode(b); });
    return btoa(bin).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  }

  async function sha256Base64Url(input) {
    const buf = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(input));
    const arr = new Uint8Array(buf);
    let bin = '';
    arr.forEach((b) => { bin += String.fromCharCode(b); });
    return btoa(bin).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  }

  async function prepareAvatarImage(file) {
    return new Promise((resolve, reject) => {
      const img = new Image();
      const objUrl = URL.createObjectURL(file);
      img.onload = () => {
        try {
          const size = 256;
          const canvas = document.createElement('canvas');
          canvas.width = size;
          canvas.height = size;
          const ctx = canvas.getContext('2d');
          const minSide = Math.min(img.width, img.height);
          const sx = Math.floor((img.width - minSide) / 2);
          const sy = Math.floor((img.height - minSide) / 2);
          ctx.drawImage(img, sx, sy, minSide, minSide, 0, 0, size, size);
          const dataUrl = canvas.toDataURL('image/jpeg', 0.82);
          canvas.toBlob(
            (blob) => {
              URL.revokeObjectURL(objUrl);
              resolve({ blob, dataUrl });
            },
            'image/jpeg',
            0.82
          );
        } catch (err) {
          URL.revokeObjectURL(objUrl);
          reject(err);
        }
      };
      img.onerror = () => {
        URL.revokeObjectURL(objUrl);
        reject(new Error('File gambar tidak valid'));
      };
      img.src = objUrl;
    });
  }

  function normalizeSessionPayload(data) {
    const user = data.user || {};
    const nowSec = Math.floor(Date.now() / 1000);
    const expiresAt = data.expires_at || (nowSec + (Number(data.expires_in) || 3600));
    const provider = user.app_metadata?.provider || data.provider || 'email';
    return {
      access_token: data.access_token,
      refresh_token: data.refresh_token || '',
      expires_at: expiresAt,
      user: {
        id: user.id,
        email: user.email || '',
        provider,
        display_name: user.user_metadata?.full_name || user.user_metadata?.name || (user.email ? user.email.split('@')[0] : 'Pengguna'),
        avatar_url: user.user_metadata?.avatar_url || user.user_metadata?.picture || null
      }
    };
  }

  // ==========================================================================
  // LOCAL SANDBOX MOCK ENGINE (For localhost dev & Pre-Deployment UT)
  // ==========================================================================
  function readMockDb() {
    try {
      const raw = localStorage.getItem(MOCK_DB_KEY);
      if (raw) return JSON.parse(raw);
    } catch (_) {}
    return {
      users: {},
      profiles: {},
      expenses: {},
      categories: {},
      bookmarks: {},
      user_budgets: {},
      device_sessions: {}
    };
  }

  function writeMockDb(db) {
    try { localStorage.setItem(MOCK_DB_KEY, JSON.stringify(db)); } catch (_) {}
  }

  function makeMockUid(email) {
    const clean = String(email || '').trim().toLowerCase().replace(/[^a-z0-9]/g, '');
    return 'mock_' + clean.slice(0, 20) + '_' + clean.length;
  }

  function ensureMockBucket(db, uid) {
    if (!db.expenses[uid]) db.expenses[uid] = {};
    if (!db.categories[uid]) db.categories[uid] = {};
    if (!db.bookmarks[uid]) db.bookmarks[uid] = {};
    if (!db.device_sessions[uid]) db.device_sessions[uid] = {};
  }

  const mockApi = {
    async signUp({ email, password, displayName }) {
      const normEmail = String(email || '').trim().toLowerCase();
      if (!normEmail || !normEmail.includes('@')) throw new Error('Format email tidak valid.');
      if (!password || password.length < 8) throw new Error('Sandi minimal 8 karakter.');

      const db = readMockDb();
      if (db.users[normEmail]) {
        throw new Error('Email ini sudah terdaftar. Silakan masuk.');
      }

      const uid = makeMockUid(normEmail);
      const nowIso = new Date().toISOString();
      const name = String(displayName || '').trim() || normEmail.split('@')[0];
      const isAdmin = normEmail.includes('admin');
      db.users[normEmail] = { id: uid, email: normEmail, password, provider: 'email', verified: true, created_at: nowIso };
      db.profiles[uid] = {
        id: uid,
        email: normEmail,
        display_name: name,
        avatar_url: null,
        auth_provider: 'email',
        is_admin: isAdmin,
        created_at: nowIso,
        updated_at: nowIso
      };
      ensureMockBucket(db, uid);
      writeMockDb(db);

      const session = {
        access_token: 'mock_jwt_' + uid + '_' + Date.now(),
        refresh_token: 'mock_ref_' + uid,
        expires_at: Math.floor(Date.now() / 1000) + 86400,
        user: { id: uid, email: normEmail, provider: 'email', display_name: name, avatar_url: null }
      };
      saveSession(session);
      await mockApi.heartbeatDeviceSession();
      return { session, needsEmailVerification: false };
    },

    async resendConfirmation() {
      return { ok: true };
    },

    async signInWithPassword({ email, password }) {
      const normEmail = String(email || '').trim().toLowerCase();
      const db = readMockDb();
      const rec = db.users[normEmail];
      if (!rec || rec.password !== password) {
        throw new Error('Email atau sandi tidak cocok.');
      }
      const profile = db.profiles[rec.id] || {
        id: rec.id,
        email: normEmail,
        display_name: normEmail.split('@')[0],
        avatar_url: null,
        auth_provider: 'email',
        is_admin: normEmail.includes('admin')
      };
      const session = {
        access_token: 'mock_jwt_' + rec.id + '_' + Date.now(),
        refresh_token: 'mock_ref_' + rec.id,
        expires_at: Math.floor(Date.now() / 1000) + 86400,
        user: {
          id: rec.id,
          email: normEmail,
          provider: rec.provider || 'email',
          display_name: profile.display_name,
          avatar_url: profile.avatar_url
        }
      };
      saveSession(session);
      await mockApi.heartbeatDeviceSession();
      return { session };
    },

    async signInWithGoogle() {
      const normEmail = 'google.demo@almi.local';
      const db = readMockDb();
      const uid = makeMockUid(normEmail);
      const nowIso = new Date().toISOString();
      if (!db.users[normEmail]) {
        db.users[normEmail] = { id: uid, email: normEmail, password: null, provider: 'google', verified: true, created_at: nowIso };
        db.profiles[uid] = {
          id: uid,
          email: normEmail,
          display_name: 'Pengguna Google',
          avatar_url: null,
          auth_provider: 'google',
          is_admin: false,
          created_at: nowIso,
          updated_at: nowIso
        };
        ensureMockBucket(db, uid);
        writeMockDb(db);
      }
      const profile = db.profiles[uid];
      const session = {
        access_token: 'mock_jwt_' + uid + '_' + Date.now(),
        refresh_token: 'mock_ref_' + uid,
        expires_at: Math.floor(Date.now() / 1000) + 86400,
        user: {
          id: uid,
          email: normEmail,
          provider: 'google',
          display_name: profile.display_name,
          avatar_url: profile.avatar_url
        }
      };
      saveSession(session);
      await mockApi.heartbeatDeviceSession();
      return { session, redirected: false };
    },

    async handleUrlCallback() {
      return { handled: false, recovery: false };
    },

    async sendPasswordReset(email) {
      if (!String(email || '').includes('@')) throw new Error('Masukkan alamat email yang valid.');
      return { ok: true };
    },

    async updatePassword(newPassword) {
      const session = getSession();
      if (!session) throw new Error('Sesi tidak ditemukan.');
      if (!newPassword || newPassword.length < 8) throw new Error('Sandi baru minimal 8 karakter.');
      const db = readMockDb();
      const rec = db.users[session.user.email];
      if (rec) {
        rec.password = newPassword;
        writeMockDb(db);
      }
      return { ok: true };
    },

    async verifyPassword(password) {
      const session = getSession();
      if (!session) return false;
      const db = readMockDb();
      const rec = db.users[session.user.email];
      return Boolean(rec && rec.password === password);
    },

    async signOut(scope = 'local') {
      const session = getSession();
      const dev = detectDeviceInfo();
      if (session) {
        const db = readMockDb();
        ensureMockBucket(db, session.user.id);
        const nowIso = new Date().toISOString();
        const sessions = db.device_sessions[session.user.id];
        if (scope === 'others') {
          Object.values(sessions).forEach((s) => {
            if (s.device_id !== dev.device_id) s.revoked_at = nowIso;
          });
          writeMockDb(db);
          return { ok: true };
        }
        if (scope === 'global') {
          Object.values(sessions).forEach((s) => { s.revoked_at = nowIso; });
        } else if (sessions[dev.device_id]) {
          sessions[dev.device_id].revoked_at = nowIso;
        }
        writeMockDb(db);
      }
      if (scope !== 'others') saveSession(null);
      return { ok: true };
    },

    async getProfile() {
      const session = getSession();
      if (!session) return null;
      const db = readMockDb();
      return db.profiles[session.user.id] || {
        id: session.user.id,
        email: session.user.email,
        display_name: session.user.display_name,
        avatar_url: session.user.avatar_url,
        auth_provider: session.user.provider || 'email',
        is_admin: false
      };
    },

    async updateProfile({ displayName, avatarUrl }) {
      const session = getSession();
      if (!session) throw new Error('Belum masuk.');
      const db = readMockDb();
      const curr = db.profiles[session.user.id] || {
        id: session.user.id,
        email: session.user.email,
        display_name: session.user.display_name,
        avatar_url: null,
        auth_provider: session.user.provider || 'email',
        is_admin: false
      };
      if (typeof displayName === 'string' && displayName.trim()) {
        curr.display_name = displayName.trim();
        session.user.display_name = curr.display_name;
      }
      if (avatarUrl !== undefined) {
        curr.avatar_url = avatarUrl;
        session.user.avatar_url = avatarUrl;
      }
      curr.updated_at = new Date().toISOString();
      db.profiles[session.user.id] = curr;
      writeMockDb(db);
      saveSession(session);
      return curr;
    },

    async uploadAvatar(file) {
      const { dataUrl } = await prepareAvatarImage(file);
      return mockApi.updateProfile({ avatarUrl: dataUrl });
    },

    async heartbeatDeviceSession() {
      const session = getSession();
      if (!session) return { revoked: false };
      const dev = detectDeviceInfo();
      const db = readMockDb();
      ensureMockBucket(db, session.user.id);
      const map = db.device_sessions[session.user.id];
      const existing = map[dev.device_id];
      if (existing && existing.revoked_at) {
        return { revoked: true };
      }
      const nowIso = new Date().toISOString();
      map[dev.device_id] = {
        id: existing?.id || ('sess_' + dev.device_id),
        user_id: session.user.id,
        device_id: dev.device_id,
        device_name: dev.device_name,
        platform: dev.platform,
        last_active_at: nowIso,
        revoked_at: null
      };
      writeMockDb(db);
      return { revoked: false };
    },

    async listDeviceSessions() {
      const session = getSession();
      if (!session) return [];
      const db = readMockDb();
      ensureMockBucket(db, session.user.id);
      return Object.values(db.device_sessions[session.user.id])
        .filter((s) => !s.revoked_at)
        .sort((a, b) => new Date(b.last_active_at) - new Date(a.last_active_at));
    },

    async revokeDeviceSession(deviceIdOrRowId) {
      const session = getSession();
      if (!session) return;
      const db = readMockDb();
      ensureMockBucket(db, session.user.id);
      const nowIso = new Date().toISOString();
      Object.values(db.device_sessions[session.user.id]).forEach((s) => {
        if (s.id === deviceIdOrRowId || s.device_id === deviceIdOrRowId) {
          s.revoked_at = nowIso;
        }
      });
      writeMockDb(db);
    },

    async revokeAllOtherDevices() {
      return mockApi.signOut('others');
    },

    async upsertTable(table, rows) {
      const session = getSession();
      if (!session) throw new Error('Belum masuk.');
      const db = readMockDb();
      const uid = session.user.id;
      ensureMockBucket(db, uid);
      if (table === 'user_budgets') {
        const row = Array.isArray(rows) ? rows[0] : rows;
        if (row) db.user_budgets[uid] = { ...row, user_id: uid };
      } else {
        const target = db[table][uid];
        (rows || []).forEach((r) => {
          target[r.id] = { ...r, user_id: uid };
        });
      }
      writeMockDb(db);
      return true;
    },

    async pullDelta(table, sinceIso) {
      const session = getSession();
      if (!session) return [];
      const db = readMockDb();
      const uid = session.user.id;
      ensureMockBucket(db, uid);
      const sinceMs = sinceIso ? new Date(sinceIso).getTime() : 0;
      if (table === 'user_budgets') {
        const b = db.user_budgets[uid];
        if (!b) return [];
        const ts = new Date(b.updated_at || 0).getTime();
        return ts > sinceMs ? [b] : [];
      }
      return Object.values(db[table][uid] || {})
        .filter((r) => new Date(r.updated_at || 0).getTime() > sinceMs)
        .sort((a, b) => new Date(a.updated_at || 0) - new Date(b.updated_at || 0));
    },

    async softDeleteAllExpenses() {
      const session = getSession();
      if (!session) return 0;
      const db = readMockDb();
      const uid = session.user.id;
      ensureMockBucket(db, uid);
      const nowIso = new Date().toISOString();
      let count = 0;
      Object.values(db.expenses[uid]).forEach((e) => {
        if (!e.deleted_at) {
          e.deleted_at = nowIso;
          e.updated_at = nowIso;
          count++;
        }
      });
      writeMockDb(db);
      return count;
    },

    async deleteMyAccount() {
      const session = getSession();
      if (!session) return false;
      const db = readMockDb();
      const uid = session.user.id;
      delete db.users[session.user.email];
      delete db.profiles[uid];
      delete db.expenses[uid];
      delete db.categories[uid];
      delete db.bookmarks[uid];
      delete db.user_budgets[uid];
      delete db.device_sessions[uid];
      writeMockDb(db);
      saveSession(null);
      return true;
    },

    async getAdminStats() {
      const profile = await mockApi.getProfile();
      if (!profile?.is_admin) throw new Error('Akses khusus admin.');
      const db = readMockDb();
      const allUsers = Object.values(db.users);
      const days = [];
      const now = new Date();
      for (let i = 13; i >= 0; i--) {
        const d = new Date(now);
        d.setDate(d.getDate() - i);
        const key = d.toISOString().slice(0, 10);
        const cnt = allUsers.filter((u) => (u.created_at || '').slice(0, 10) === key).length;
        days.push({ date: key, count: cnt });
      }
      const platform_breakdown = { web: 0, ios: 0, android: 0 };
      Object.values(db.device_sessions).forEach((devMap) => {
        Object.values(devMap).forEach((s) => {
          if (!s.revoked_at && platform_breakdown[s.platform] !== undefined) {
            platform_breakdown[s.platform]++;
          }
        });
      });
      return {
        total_users: allUsers.length,
        verified_users: allUsers.filter((u) => u.verified).length,
        active_7d: Object.keys(db.device_sessions).length,
        platform_breakdown,
        daily_signups: days,
        generated_at: now.toISOString()
      };
    }
  };

  // ==========================================================================
  // LIVE SUPABASE REST / AUTH / STORAGE / RPC ENGINE
  // ==========================================================================
  function baseUrl() {
    return String(cfg().url || '').trim().replace(/\/+$/, '');
  }

  function anonKey() {
    return String(cfg().anonKey || '').trim();
  }

  function authHeaders(accessToken) {
    const h = {
      apikey: anonKey(),
      'Content-Type': 'application/json'
    };
    if (accessToken) h.Authorization = `Bearer ${accessToken}`;
    return h;
  }

  async function parseSupabaseError(res, fallbackMsg) {
    try {
      const body = await res.json();
      const msg = body.error_description || body.msg || body.message || body.error || fallbackMsg;
      if (/invalid login credentials/i.test(msg)) return 'Email atau sandi tidak cocok.';
      if (/email not confirmed/i.test(msg)) return 'Email belum diverifikasi. Cek kotak masuk atau kirim ulang tautan verifikasi.';
      if (/user already registered/i.test(msg)) return 'Email ini sudah terdaftar. Silakan masuk.';
      return msg;
    } catch (_) {
      return fallbackMsg;
    }
  }

  async function refreshSessionLocked() {
    if (refreshPromise) return refreshPromise;
    refreshPromise = (async () => {
      const current = getSession();
      if (!current?.refresh_token) return null;
      const res = await fetch(`${baseUrl()}/auth/v1/token?grant_type=refresh_token`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({ refresh_token: current.refresh_token })
      });
      if (!res.ok) {
        if (res.status === 400 || res.status === 401) {
          saveSession(null);
        }
        return null;
      }
      const data = await res.json();
      const next = normalizeSessionPayload(data);
      saveSession(next);
      return next;
    })().finally(() => {
      refreshPromise = null;
    });
    return refreshPromise;
  }

  async function ensureValidAccessToken() {
    const session = getSession();
    if (!session) return null;
    const nowSec = Math.floor(Date.now() / 1000);
    if (session.expires_at && session.expires_at - nowSec > 60) {
      return session.access_token;
    }
    const refreshed = await refreshSessionLocked();
    return refreshed ? refreshed.access_token : session.access_token;
  }

  async function authedFetch(path, options = {}, retryOn401 = true) {
    const token = await ensureValidAccessToken();
    if (!token) throw new Error('Sesi login tidak aktif.');
    const headers = {
      apikey: anonKey(),
      Authorization: `Bearer ${token}`,
      ...(options.headers || {})
    };
    const res = await fetch(`${baseUrl()}${path}`, { ...options, headers });
    if (res.status === 401 && retryOn401) {
      const refreshed = await refreshSessionLocked();
      if (refreshed?.access_token) {
        return authedFetch(path, options, false);
      }
    }
    return res;
  }

  function getRedirectUrl() {
    if (isNativeIos()) return cfg().mobileRedirectScheme || 'almi://auth-callback';
    return `${window.location.origin}/`;
  }

  const liveApi = {
    async signUp({ email, password, displayName }) {
      const normEmail = String(email || '').trim().toLowerCase();
      const res = await fetch(`${baseUrl()}/auth/v1/signup`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({
          email: normEmail,
          password,
          data: { full_name: String(displayName || '').trim() || normEmail.split('@')[0] },
          gotrue_meta_security: {}
        })
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal mendaftarkan akun.'));
      const data = await res.json();
      if (data.access_token) {
        const session = normalizeSessionPayload(data);
        saveSession(session);
        await liveApi.heartbeatDeviceSession().catch(() => {});
        return { session, needsEmailVerification: false };
      }
      return { session: null, needsEmailVerification: true, email: normEmail };
    },

    async resendConfirmation(email) {
      const res = await fetch(`${baseUrl()}/auth/v1/resend`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({ type: 'signup', email: String(email || '').trim().toLowerCase() })
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal mengirim ulang email verifikasi.'));
      return { ok: true };
    },

    async signInWithPassword({ email, password }) {
      const normEmail = String(email || '').trim().toLowerCase();
      const res = await fetch(`${baseUrl()}/auth/v1/token?grant_type=password`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({ email: normEmail, password })
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal masuk ke akun.'));
      const data = await res.json();
      const session = normalizeSessionPayload(data);
      saveSession(session);
      await liveApi.heartbeatDeviceSession().catch(() => {});
      return { session };
    },

    async signInWithGoogle() {
      const verifier = randomBase64Url(48);
      const challenge = await sha256Base64Url(verifier);
      try { localStorage.setItem(PKCE_VERIFIER_KEY, verifier); } catch (_) {}

      const redirectTo = getRedirectUrl();
      const authUrl =
        `${baseUrl()}/auth/v1/authorize?provider=google` +
        `&redirect_to=${encodeURIComponent(redirectTo)}` +
        `&code_challenge=${encodeURIComponent(challenge)}` +
        `&code_challenge_method=S256`;

      if (isNativeIos() && window.Capacitor?.Plugins?.Auth?.openOAuth) {
        const res = await window.Capacitor.Plugins.Auth.openOAuth({
          url: authUrl,
          callbackScheme: 'almi'
        });
        if (!res?.url) throw new Error('Login Google dibatalkan.');
        return liveApi.handleUrlCallback(res.url);
      }

      window.location.href = authUrl;
      return { redirected: true };
    },

    async handleUrlCallback(urlStr) {
      const rawUrl = urlStr || window.location.href;
      let parsed;
      try { parsed = new URL(rawUrl); } catch (_) { return { handled: false, recovery: false }; }

      const q = parsed.searchParams;
      const hashStr = (parsed.hash || '').replace(/^#/, '');
      const h = new URLSearchParams(hashStr);

      const errDesc = q.get('error_description') || h.get('error_description') || q.get('error') || h.get('error');
      if (errDesc) throw new Error(decodeURIComponent(errDesc.replace(/\+/g, ' ')));

      const type = q.get('type') || h.get('type') || '';
      const code = q.get('code');
      const accessToken = h.get('access_token');
      const refreshToken = h.get('refresh_token');

      if (code) {
        let verifier = '';
        try { verifier = localStorage.getItem(PKCE_VERIFIER_KEY) || ''; } catch (_) {}
        const res = await fetch(`${baseUrl()}/auth/v1/token?grant_type=pkce`, {
          method: 'POST',
          headers: authHeaders(),
          body: JSON.stringify({ auth_code: code, code_verifier: verifier })
        });
        try { localStorage.removeItem(PKCE_VERIFIER_KEY); } catch (_) {}
        if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal menyelesaikan login Google.'));
        const data = await res.json();
        const session = normalizeSessionPayload(data);
        saveSession(session);
        await liveApi.heartbeatDeviceSession().catch(() => {});
        return { handled: true, recovery: type === 'recovery', session };
      }

      if (accessToken) {
        const userRes = await fetch(`${baseUrl()}/auth/v1/user`, {
          headers: authHeaders(accessToken)
        });
        if (!userRes.ok) throw new Error('Token sesi tidak valid atau sudah kedaluwarsa.');
        const user = await userRes.json();
        const session = normalizeSessionPayload({
          access_token: accessToken,
          refresh_token: refreshToken || '',
          expires_in: Number(h.get('expires_in')) || 3600,
          user
        });
        saveSession(session);
        await liveApi.heartbeatDeviceSession().catch(() => {});
        return { handled: true, recovery: type === 'recovery', session };
      }

      return { handled: false, recovery: false };
    },

    async sendPasswordReset(email) {
      const redirectTo = getRedirectUrl();
      const res = await fetch(`${baseUrl()}/auth/v1/recover?redirect_to=${encodeURIComponent(redirectTo)}`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({ email: String(email || '').trim().toLowerCase() })
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal mengirim tautan reset sandi.'));
      return { ok: true };
    },

    async updatePassword(newPassword) {
      const res = await authedFetch('/auth/v1/user', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ password: newPassword })
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal memperbarui sandi.'));
      return { ok: true };
    },

    async verifyPassword(password) {
      const session = getSession();
      if (!session?.user?.email) return false;
      const res = await fetch(`${baseUrl()}/auth/v1/token?grant_type=password`, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({ email: session.user.email, password })
      });
      return res.ok;
    },

    async signOut(scope = 'local') {
      const session = getSession();
      const dev = detectDeviceInfo();
      if (session) {
        try {
          const nowIso = new Date().toISOString();
          if (scope === 'others') {
            await authedFetch(`/rest/v1/device_sessions?user_id=eq.${encodeURIComponent(session.user.id)}&device_id=neq.${encodeURIComponent(dev.device_id)}&revoked_at=is.null`, {
              method: 'PATCH',
              headers: { 'Content-Type': 'application/json', Prefer: 'return=minimal' },
              body: JSON.stringify({ revoked_at: nowIso })
            });
          } else {
            await authedFetch(`/rest/v1/device_sessions?user_id=eq.${encodeURIComponent(session.user.id)}&device_id=eq.${encodeURIComponent(dev.device_id)}`, {
              method: 'PATCH',
              headers: { 'Content-Type': 'application/json', Prefer: 'return=minimal' },
              body: JSON.stringify({ revoked_at: nowIso })
            });
          }
          await authedFetch(`/auth/v1/logout?scope=${encodeURIComponent(scope)}`, { method: 'POST' });
        } catch (_) {}
      }
      if (scope !== 'others') saveSession(null);
      return { ok: true };
    },

    async getProfile() {
      const session = getSession();
      if (!session) return null;
      const res = await authedFetch(`/rest/v1/profiles?id=eq.${encodeURIComponent(session.user.id)}&select=*`);
      if (!res.ok) return null;
      const rows = await res.json();
      const p = rows?.[0];
      if (!p) return null;
      session.user.display_name = p.display_name || session.user.display_name;
      session.user.avatar_url = p.avatar_url || session.user.avatar_url;
      saveSession(session);
      return p;
    },

    async updateProfile({ displayName, avatarUrl }) {
      const session = getSession();
      if (!session) throw new Error('Belum masuk.');
      const patch = {};
      if (typeof displayName === 'string' && displayName.trim()) patch.display_name = displayName.trim();
      if (avatarUrl !== undefined) patch.avatar_url = avatarUrl;

      const res = await authedFetch(`/rest/v1/profiles?id=eq.${encodeURIComponent(session.user.id)}`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json', Prefer: 'return=representation' },
        body: JSON.stringify(patch)
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal memperbarui profil.'));
      const rows = await res.json();
      const updated = rows?.[0] || patch;
      if (updated.display_name) session.user.display_name = updated.display_name;
      if (updated.avatar_url !== undefined) session.user.avatar_url = updated.avatar_url;
      saveSession(session);
      return updated;
    },

    async uploadAvatar(file) {
      const session = getSession();
      if (!session) throw new Error('Belum masuk.');
      const { blob } = await prepareAvatarImage(file);
      const objectPath = `${session.user.id}/avatar.jpg`;
      const res = await authedFetch(`/storage/v1/object/avatars/${objectPath}`, {
        method: 'POST',
        headers: {
          'Content-Type': 'image/jpeg',
          'x-upsert': 'true'
        },
        body: blob
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal mengunggah foto profil.'));
      const publicUrl = `${baseUrl()}/storage/v1/object/public/avatars/${objectPath}?t=${Date.now()}`;
      return liveApi.updateProfile({ avatarUrl: publicUrl });
    },

    async heartbeatDeviceSession() {
      const session = getSession();
      if (!session) return { revoked: false };
      const dev = detectDeviceInfo();
      const checkRes = await authedFetch(
        `/rest/v1/device_sessions?user_id=eq.${encodeURIComponent(session.user.id)}&device_id=eq.${encodeURIComponent(dev.device_id)}&select=id,revoked_at`
      );
      if (checkRes.ok) {
        const rows = await checkRes.json();
        if (rows?.[0]?.revoked_at) {
          return { revoked: true };
        }
      }
      await authedFetch('/rest/v1/device_sessions?on_conflict=user_id,device_id', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Prefer: 'resolution=merge-duplicates,return=minimal'
        },
        body: JSON.stringify([{
          user_id: session.user.id,
          device_id: dev.device_id,
          device_name: dev.device_name,
          platform: dev.platform,
          last_active_at: new Date().toISOString(),
          revoked_at: null
        }])
      });
      return { revoked: false };
    },

    async listDeviceSessions() {
      const session = getSession();
      if (!session) return [];
      const res = await authedFetch(
        `/rest/v1/device_sessions?user_id=eq.${encodeURIComponent(session.user.id)}&revoked_at=is.null&order=last_active_at.desc`
      );
      if (!res.ok) return [];
      return (await res.json()) || [];
    },

    async revokeDeviceSession(rowId) {
      const res = await authedFetch(`/rest/v1/device_sessions?id=eq.${encodeURIComponent(rowId)}`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json', Prefer: 'return=minimal' },
        body: JSON.stringify({ revoked_at: new Date().toISOString() })
      });
      if (!res.ok) throw new Error('Gagal mencabut sesi perangkat.');
    },

    async revokeAllOtherDevices() {
      return liveApi.signOut('others');
    },

    async upsertTable(table, rows) {
      if (!rows || rows.length === 0) return true;
      const conflict = table === 'user_budgets' ? 'user_id' : 'user_id,id';
      const chunkSize = 150;
      for (let i = 0; i < rows.length; i += chunkSize) {
        const chunk = rows.slice(i, i + chunkSize);
        const res = await authedFetch(`/rest/v1/${table}?on_conflict=${conflict}`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            Prefer: 'resolution=merge-duplicates,return=minimal'
          },
          body: JSON.stringify(chunk)
        });
        if (!res.ok) throw new Error(await parseSupabaseError(res, `Gagal sinkronisasi ${table}.`));
      }
      return true;
    },

    async pullDelta(table, sinceIso) {
      const filter = sinceIso ? `&updated_at=gt.${encodeURIComponent(sinceIso)}` : '';
      const res = await authedFetch(`/rest/v1/${table}?select=*${filter}&order=updated_at.asc`);
      if (!res.ok) throw new Error(await parseSupabaseError(res, `Gagal mengambil pembaruan ${table}.`));
      return (await res.json()) || [];
    },

    async softDeleteAllExpenses() {
      const res = await authedFetch('/rest/v1/rpc/soft_delete_all_my_expenses', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: '{}'
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal membersihkan transaksi di cloud.'));
      return res.json().catch(() => 0);
    },

    async deleteMyAccount() {
      const session = getSession();
      if (!session) throw new Error('Belum masuk.');
      try {
        await authedFetch(`/storage/v1/object/avatars/${session.user.id}/avatar.jpg`, { method: 'DELETE' });
      } catch (_) {}
      const res = await authedFetch('/rest/v1/rpc/delete_my_account', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: '{}'
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal menghapus akun permanen.'));
      saveSession(null);
      return true;
    },

    async getAdminStats() {
      const res = await authedFetch('/rest/v1/rpc/get_admin_stats', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: '{}'
      });
      if (!res.ok) throw new Error(await parseSupabaseError(res, 'Gagal memuat statistik admin.'));
      return res.json();
    }
  };

  function activeDriver() {
    if (cfg().isLocalMockActive()) return mockApi;
    if (cfg().isLiveConfigured()) return liveApi;
    return null;
  }

  function requireDriver() {
    const d = activeDriver();
    if (!d) {
      throw new Error('Konfigurasi Supabase belum diisi. Lengkapi supabase-config.js sesuai supabase/SETUP_GUIDE.md.');
    }
    return d;
  }

  window.AlmiCloud = {
    getMode: () => (cfg().isLocalMockActive() ? 'mock' : cfg().isLiveConfigured() ? 'live' : 'unconfigured'),
    isReady: () => Boolean(activeDriver()),
    getDeviceInfo: detectDeviceInfo,
    getSession,
    saveSession,
    onAuthStateChange,
    signUp: (args) => requireDriver().signUp(args),
    resendConfirmation: (email) => requireDriver().resendConfirmation(email),
    signInWithPassword: (args) => requireDriver().signInWithPassword(args),
    signInWithGoogle: () => requireDriver().signInWithGoogle(),
    handleUrlCallback: (url) => (activeDriver() ? activeDriver().handleUrlCallback(url) : Promise.resolve({ handled: false })),
    sendPasswordReset: (email) => requireDriver().sendPasswordReset(email),
    updatePassword: (pw) => requireDriver().updatePassword(pw),
    verifyPassword: (pw) => requireDriver().verifyPassword(pw),
    signOut: (scope) => (activeDriver() ? activeDriver().signOut(scope) : (saveSession(null), Promise.resolve({ ok: true }))),
    getProfile: () => requireDriver().getProfile(),
    updateProfile: (args) => requireDriver().updateProfile(args),
    uploadAvatar: (file) => requireDriver().uploadAvatar(file),
    heartbeatDeviceSession: () => requireDriver().heartbeatDeviceSession(),
    listDeviceSessions: () => requireDriver().listDeviceSessions(),
    revokeDeviceSession: (id) => requireDriver().revokeDeviceSession(id),
    revokeAllOtherDevices: () => requireDriver().revokeAllOtherDevices(),
    upsertTable: (table, rows) => requireDriver().upsertTable(table, rows),
    pullDelta: (table, sinceIso) => requireDriver().pullDelta(table, sinceIso),
    softDeleteAllExpenses: () => requireDriver().softDeleteAllExpenses(),
    deleteMyAccount: () => requireDriver().deleteMyAccount(),
    getAdminStats: () => requireDriver().getAdminStats()
  };
})();
