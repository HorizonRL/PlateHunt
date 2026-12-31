// Lets PlateHunt open without signal. App files come from the network first, so you always get the newest version.
// Flags and Firebase's own versioned files don't change, so those come from the cache. Trip data is never touched.
const CACHE = 'platehunt-v1';
const SDK = 'https://www.gstatic.com/firebasejs/';
const FLAGS = 'ad ae al am at az ba be bg by ca ch cy cz de dk dz ee eg es fi fo fr gb ge gg gi gr hr hu ie il im iq ir is it je jo kz lb li lt lu lv ma mc md me mk mt nl no pl pt ro rs ru se si sk sm sy tn tr ua us uz va xk';
const SHELL = [
  './', 'css/style.css', 'js/app.js', 'js/config.js', 'js/countries.js', 'js/stats.js', 'js/store.js',
  'icons/icon.svg', 'manifest.webmanifest', 'privacy.html',
  ...['app', 'auth', 'firestore'].map((m) => `${SDK}12.6.0/firebase-${m}.js`),
  ...FLAGS.split(' ').map((iso) => `flags/${iso}.svg`),
];

self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE).then((c) => c.addAll(SHELL)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', (e) => {
  e.waitUntil(caches.keys()
    .then((keys) => Promise.all(keys.filter((k) => k.startsWith('platehunt-') && k !== CACHE).map((k) => caches.delete(k))))
    .then(() => self.clients.claim()));
});

self.addEventListener('fetch', (e) => {
  const { request } = e;
  const ours = request.url.startsWith(self.registration.scope);
  if (request.method !== 'GET' || !(ours || request.url.startsWith(SDK))) return;
  const fixed = !ours || request.url.includes('/flags/');
  e.respondWith((async () => {
    const cache = await caches.open(CACHE);
    const saved = await cache.match(request, { ignoreSearch: true });
    if (fixed && saved) return saved;
    try {
      const fresh = await fetch(request);
      if (fresh.ok) cache.put(request, fresh.clone());
      return fresh;
    } catch (err) {
      if (saved) return saved;
      throw err;
    }
  })());
});
