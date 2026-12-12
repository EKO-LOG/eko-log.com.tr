/* Eko-Log: eski sürümün önbellekten gelmesini engeller.
   Hiçbir isteği yakalamaz, eski önbellekleri siler. */
self.addEventListener('install', () => self.skipWaiting());
self.addEventListener('activate', e => e.waitUntil(
  caches.keys()
    .then(keys => Promise.all(keys.map(k => caches.delete(k))))
    .then(() => self.clients.claim())
));
