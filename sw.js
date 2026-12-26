/* Eko-Log çevrimdışı çalışma. Büyük bir güncellemede SURUM'u artırın. */
const SURUM = 'ekolog-v1';
const BASLANGIC = ['./', './index.html', './kalkinma/', './mevzuat/'];
const DIS_KAYNAK = ['fonts.googleapis.com', 'fonts.gstatic.com', 'www.gstatic.com',
  'cdnjs.cloudflare.com', 'cdn.jsdelivr.net'];
const HARIC = /yonetim|admin/i;
const DOSYA = /["'`(=]\s*([^"'`()<>\s=]+\.(?:html|js|css|json|webmanifest|png|jpe?g|webp|svg|gif|ico|woff2?))(?:[?#][^"'`()<>\s]*)?(?=["'`)\s>])/gi;

/* Ana sayfadan başlayıp bağlı tüm site dosyalarını bulur ve saklar */
async function hepsiniIndir() {
  const cache = await caches.open(SURUM);
  const kuyruk = BASLANGIC.map(u => new URL(u, self.registration.scope).href);
  const gorulen = new Set(kuyruk);
  while (kuyruk.length) {
    await Promise.all(kuyruk.splice(0, 6).map(async url => {
      try {
        const yanit = await fetch(url, { cache: 'no-cache' });
        if (!yanit.ok) return;
        await cache.put(url, yanit.clone());
        if (!/html|javascript|css|manifest/.test(yanit.headers.get('content-type') || '')) return;
        for (const m of (await yanit.text()).matchAll(DOSYA)) {
          let yeni;
          try { yeni = new URL(m[1], url); } catch (e) { continue; }
          yeni.hash = ''; yeni.search = '';
          if (yeni.origin !== self.location.origin || HARIC.test(yeni.pathname)) continue;
          if (gorulen.size < 800 && !gorulen.has(yeni.href)) {
            gorulen.add(yeni.href); kuyruk.push(yeni.href);
          }
        }
      } catch (e) { /* bulunamayan dosya kurulumu bozmasın */ }
    }));
  }
}

self.addEventListener('install', e => {
  e.waitUntil(hepsiniIndir().then(() => self.skipWaiting()));
});

self.addEventListener('activate', e => {
  e.waitUntil(caches.keys()
    .then(a => Promise.all(a.filter(k => k.startsWith('ekolog-') && k !== SURUM).map(k => caches.delete(k))))
    .then(() => self.clients.claim()));
});

self.addEventListener('fetch', e => {
  const istek = e.request;
  if (istek.method !== 'GET' || istek.headers.has('range')) return;
  const url = new URL(istek.url);
  const bizim = url.origin === self.location.origin;
  if (!bizim && !DIS_KAYNAK.includes(url.hostname)) return; // veritabanı istekleri saklanmaz
  if (bizim && HARIC.test(url.pathname)) return;

  /* İnternet varsa güncel sürüm, yoksa saklanan kopya */
  e.respondWith((async () => {
    const cache = await caches.open(SURUM);
    try {
      const yanit = await fetch(istek);
      if (yanit.ok || yanit.type === 'opaque') e.waitUntil(cache.put(istek, yanit.clone()).catch(() => {}));
      return yanit;
    } catch (hata) {
      const kopya = await cache.match(istek) || await cache.match(istek, { ignoreSearch: bizim });
      if (kopya) return kopya;
      if (istek.mode === 'navigate') {
        const ana = await cache.match(new URL('./index.html', self.registration.scope).href);
        if (ana) return ana;
      }
      return Response.error();
    }
  })());
});
