/* Eko-Log PWA: önce ağ (hep güncel içerik), bağlantı yoksa önbellek. */
const C='ekolog-v1', OFF='/offline.html';
self.addEventListener('install',e=>e.waitUntil(caches.open(C).then(c=>c.addAll([OFF,'/icon-192.png'])).then(()=>self.skipWaiting())));
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!==C).map(x=>caches.delete(x)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',e=>{
  const r=e.request, u=new URL(r.url);
  if(r.method!=='GET'||u.origin!==location.origin||r.headers.has('range'))return;
  e.respondWith((async()=>{
    const c=await caches.open(C);
    try{
      const y=await fetch(r,{cache:'no-cache'});
      if(y.status===200)e.waitUntil(c.put(r,y.clone()).catch(()=>{}));
      return y;
    }catch(err){
      return (await c.match(r))||(r.mode==='navigate'?await c.match(OFF):Response.error());
    }
  })());
});
