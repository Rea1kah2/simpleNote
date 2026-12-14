// Almi 2.0 — Konfigurasi Supabase (Publik / Aman di Klien berkat Postgres RLS)
// Isi `url` dan `anonKey` sesuai panduan di supabase/SETUP_GUIDE.md.
// JANGAN pernah menaruh `service_role` key di file ini.

(function () {
  const host = typeof window !== 'undefined' ? window.location.hostname : '';
  const search = typeof window !== 'undefined' ? window.location.search : '';
  const params = new URLSearchParams(search);

  const config = {
    url: '',      // Contoh: 'https://xxxxxxxxxxxx.supabase.co'
    anonKey: '',  // Contoh: 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...'
    mobileRedirectScheme: 'almi://auth-callback',
    privacyUrl: './privacy.html',
    termsUrl: './terms.html',
    allowLocalMock: true
  };

  function isLiveConfigured() {
    return (
      typeof config.url === 'string' &&
      config.url.startsWith('https://') &&
      config.url.includes('.supabase.co') &&
      typeof config.anonKey === 'string' &&
      config.anonKey.trim().length > 20
    );
  }

  function isLocalHost() {
    return host === 'localhost' || host === '127.0.0.1' || host === '::1';
  }

  function isLocalMockActive() {
    if (params.get('ut_mock') === '1') {
      try { localStorage.setItem('almi_ut_mock', '1'); } catch (_) {}
      return true;
    }
    if (params.get('ut_mock') === '0') {
      try { localStorage.removeItem('almi_ut_mock'); } catch (_) {}
    }
    try {
      if (localStorage.getItem('almi_ut_mock') === '1') return true;
    } catch (_) {}
    return config.allowLocalMock && !isLiveConfigured() && isLocalHost();
  }

  window.ALMI_SUPABASE_CONFIG = {
    ...config,
    isLiveConfigured,
    isLocalMockActive
  };
})();
