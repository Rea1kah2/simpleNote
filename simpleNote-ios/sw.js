const CACHE_NAME = 'almi-v21';
const ASSETS_TO_CACHE = [
  './',
  './index.html',
  './style.css?v=21',
  './supabase-config.js?v=21',
  './supabase-client.js?v=21',
  './app.js?v=21',
  './privacy.html',
  './terms.html',
  './manifest.json?v=21',
  './icon.svg?v=20',
  './icon-192.png?v=20',
  './icon-512.png?v=20',
  './apple-touch-icon.png?v=20',
  './apple-touch-icon-precomposed.png?v=20'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS_TO_CACHE))
  );
  self.skipWaiting();
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((cacheNames) =>
      Promise.all(
        cacheNames.map((cache) => {
          if (cache !== CACHE_NAME) {
            return caches.delete(cache);
          }
        })
      )
    )
  );
  self.clients.claim();
});

self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;

  const url = new URL(event.request.url);
  if (url.pathname.startsWith('/api/')) return;
  if (url.hostname.endsWith('.supabase.co') || url.hostname.endsWith('.googleusercontent.com')) return;

  const isNetworkFirst =
    event.request.mode === 'navigate' ||
    url.pathname.endsWith('.html') ||
    url.pathname.endsWith('manifest.json') ||
    url.pathname.endsWith('.png') ||
    url.pathname.endsWith('.svg');

  if (isNetworkFirst) {
    event.respondWith(
      fetch(event.request)
        .then((networkResponse) => {
          if (networkResponse && networkResponse.ok) {
            const clone = networkResponse.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(event.request, clone));
          }
          return networkResponse;
        })
        .catch(() => caches.match(event.request))
    );
    return;
  }

  event.respondWith(
    caches.match(event.request).then((cachedResponse) => {
      return (
        cachedResponse ||
        fetch(event.request).then((networkResponse) => {
          if (networkResponse && networkResponse.ok) {
            const clone = networkResponse.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(event.request, clone));
          }
          return networkResponse;
        })
      );
    })
  );
});
