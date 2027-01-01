/* Eko-Log çevrimdışı çalışma. Büyük bir güncellemede SURUM'u artırın. */
const SURUM = 'ekolog-v3';
try { importScripts('/site-notu-sw.js'); } catch (e) {}
/* Depodaki tüm dosyalar */
const TUM_DOSYALAR = ["404.html","a-grubu/index.html","ansiklopedi.html","app-version.json","app.html","bildirim-gorsel.png","bm-calistayi.html","cekmece-menu.js","content.json","data/borsa-veri.json","data/parite-veri.json","eko-bot-bilgi.json","eko-bot.html","eko-bot.js","eko-plus/diller-atolyesi.html","eko-plus/iibf-ceko.html","eko-plus/iibf-ekonometri.html","eko-plus/iibf-gelisim.html","eko-plus/iibf-iktisat.html","eko-plus/iibf-isletme.html","eko-plus/iibf-kamu.html","eko-plus/iibf-laboratuvar.html","eko-plus/iibf-maliye.html","eko-plus/iibf-muhasebe.html","eko-plus/iibf-ticaret.html","eko-plus/iibf-uluslararasi.html","eko-plus/index.html","favicon.png","footer.js","futbol-veri-analizi.html","icon-192.png","icon-512.png","icon-maskable-192.png","icon-maskable-512.png","icons/apple-touch-icon.png","icons/favicon-16.png","icons/favicon-32.png","icons/favicon-48.png","icons/favicon.ico","icons/favicon.png","icons/icon-192.png","icons/icon-512.png","icons/icon-maskable-192.png","icons/icon-maskable-512.png","images/179243498118102.jpg","images/179243691547202.jpg","images/179247518094401.jpg","images/179276278340801.jpg","images/179276279705102.jpg","images/179276282161501.jpg","images/179283733238402.jpg","images/179283822361103.jpg","images/179283838785206.jpg","images/179283897997909.jpg","images/179287587380301.jpg","images/179287594394602.jpg","images/179287598076303.jpg","images/179287763201002.jpg","images/179287815937504.jpg","images/179310377892102.jpg","images/179310408562502.jpg","images/179310857066802.jpg","images/179312872799002.jpg","images/179313666651802.jpg","images/179317724733902.jpg","images/179320909846503.jpg","images/179321791373003.jpg","images/179321922266202.jpg","images/179321966596204.jpg","images/179321993429502.jpg","images/179322020258504.jpg","images/179328345254202.jpg","images/179328376792002.jpg","images/179330880532201.jpg","images/179360701397602.jpg","images/179363022701002.jpg","images/179363129606102.jpg","images/179370186287202.jpg","images/179370187540803.jpg","images/179412971590401.jpg","images/179412983193503.jpg","images/179412983706104.jpg","images/179428994182203.jpg","images/179429018578402.jpg","images/179429024481903.jpg","images/179429029601704.jpg","images/179429086522701.jpg","images/179432219578702.jpg","images/179432220408704.jpg","images/179432232768406.jpg","images/179432233477507.jpg","images/179451345689402.jpg","images/179507612688901.jpg","images/179507613354602.jpg","images/179507673058201.jpg","images/179507679343002.jpg","images/179507699553803.jpg","images/179507710904404.jpg","images/179507724341705.jpg","images/179507734442006.jpg","images/179507749746007.jpg","images/179507750601808.jpg","images/179507758071201.jpg","images/179507813244602.jpg","images/179507896798202.jpg","images/179507900111403.jpg","images/179507909548305.jpg","images/179515121047902.jpg","images/179515131290302.jpg","images/179515146648804.jpg","images/179552278497302.jpg","images/179552286399604.jpg","images/179554676325702.jpg","images/179555598274201.jpg","images/179564640414702.jpg","images/179568448347802.jpg","images/179628919075803.jpg","images/179628944689101.jpg","images/179649499657002.jpg","images/179649511532902.jpg","images/179675662564602.jpg","images/179675696244604.jpg","images/179675723818302.jpg","images/179675731492603.jpg","images/179675736909904.jpg","images/179675766970406.jpg","images/179675768235207.jpg","images/179675788671809.jpg","images/179675813029201.jpg","images/179681671690702.jpg","images/179683185536702.jpg","images/179684043997802.jpg","images/179684062464304.jpg","images/179684066939305.jpg","images/179684093053306.jpg","images/179684137474502.jpg","images/179684151712604.jpg","images/179684197585602.jpg","images/179684200506903.jpg","images/179684256377405.jpg","images/179684259580406.jpg","images/179684266555207.jpg","images/179684283153708.jpg","images/179684284343709.jpg","images/179684418337505.jpg","images/179684419303106.jpg","images/179684420137907.jpg","images/179684421316908.jpg","images/179684540753202.jpg","images/179693082445201.jpg","images/179698951006002.jpg","images/179698958225504.jpg","images/179699427773702.jpg","images/179699561520302.jpg","images/179699565037501.jpg","images/179700449149402.jpg","images/179700503429902.jpg","images/179700508973403.jpg","images/179700596621802.jpg","images/179700610211504.jpg","images/179761496151502.jpg","images/179761504061203.jpg","images/179761504773504.jpg","images/179761517441305.jpg","images/179762124647601.jpg","images/179762125834102.jpg","images/179795509106204.jpg","images/179795509892805.jpg","images/179795529054303.jpg","images/179795531058704.jpg","images/179796228490202.jpg","images/179796243305404.jpg","images/179796257154305.jpg","images/179796261080406.jpg","images/179805469815602.jpg","images/179805471174003.jpg","images/179805480422704.jpg","images/179805483365305.jpg","images/179805490983506.jpg","images/179805503086207.jpg","images/179805642278902.jpg","images/179805647538703.jpg","images/179805652318004.jpg","images/179805653506905.jpg","images/179805743021002.jpg","images/179823488563402.jpg","index.html","kadro-data.json","kalkinma/il-adana.html","kalkinma/il-adiyaman.html","kalkinma/il-afyonkarahisar.html","kalkinma/il-agri.html","kalkinma/il-aksaray.html","kalkinma/il-amasya.html","kalkinma/il-ankara.html","kalkinma/il-antalya.html","kalkinma/il-ardahan.html","kalkinma/il-artvin.html","kalkinma/il-aydin.html","kalkinma/il-balikesir.html","kalkinma/il-bartin.html","kalkinma/il-batman.html","kalkinma/il-bayburt.html","kalkinma/il-bilecik.html","kalkinma/il-bingol.html","kalkinma/il-bitlis.html","kalkinma/il-bolu.html","kalkinma/il-burdur.html","kalkinma/il-bursa.html","kalkinma/il-canakkale.html","kalkinma/il-cankiri.html","kalkinma/il-corum.html","kalkinma/il-denizli.html","kalkinma/il-diyarbakir.html","kalkinma/il-duzce.html","kalkinma/il-edirne.html","kalkinma/il-elazig.html","kalkinma/il-erzincan.html","kalkinma/il-erzurum.html","kalkinma/il-eskisehir.html","kalkinma/il-gaziantep.html","kalkinma/il-giresun.html","kalkinma/il-gumushane.html","kalkinma/il-hakkari.html","kalkinma/il-hatay.html","kalkinma/il-igdir.html","kalkinma/il-isparta.html","kalkinma/il-istanbul.html","kalkinma/il-izmir.html","kalkinma/il-kahramanmaras.html","kalkinma/il-karabuk.html","kalkinma/il-karaman.html","kalkinma/il-kars.html","kalkinma/il-kastamonu.html","kalkinma/il-kayseri.html","kalkinma/il-kilis.html","kalkinma/il-kirikkale.html","kalkinma/il-kirklareli.html","kalkinma/il-kirsehir.html","kalkinma/il-kocaeli.html","kalkinma/il-konya.html","kalkinma/il-kutahya.html","kalkinma/il-malatya.html","kalkinma/il-manisa.html","kalkinma/il-mardin.html","kalkinma/il-mersin.html","kalkinma/il-mugla.html","kalkinma/il-mus.html","kalkinma/il-nevsehir.html","kalkinma/il-nigde.html","kalkinma/il-ordu.html","kalkinma/il-ortak.js","kalkinma/il-osmaniye.html","kalkinma/il-rize.html","kalkinma/il-sakarya.html","kalkinma/il-samsun.html","kalkinma/il-sanliurfa.html","kalkinma/il-siirt.html","kalkinma/il-sinop.html","kalkinma/il-sirnak.html","kalkinma/il-sivas.html","kalkinma/il-tekirdag.html","kalkinma/il-tokat.html","kalkinma/il-trabzon.html","kalkinma/il-tunceli.html","kalkinma/il-usak.html","kalkinma/il-van.html","kalkinma/il-yalova.html","kalkinma/il-yozgat.html","kalkinma/il-zonguldak.html","kalkinma/index.html","kampus.json","katilim.html","kulup.html","manifest.webmanifest","meslek-veri.js","meslek.html","mevzuat/app.js","mevzuat/data/1211.js","mevzuat/data/193.js","mevzuat/data/213.js","mevzuat/data/2247.js","mevzuat/data/2464.js","mevzuat/data/2575.js","mevzuat/data/2576.js","mevzuat/data/2577.js","mevzuat/data/2709.js","mevzuat/data/2872.js","mevzuat/data/2911.js","mevzuat/data/3091.js","mevzuat/data/3194.js","mevzuat/data/3568.js","mevzuat/data/4483.js","mevzuat/data/4688.js","mevzuat/data/4721.js","mevzuat/data/4734.js","mevzuat/data/4857.js","mevzuat/data/4982.js","mevzuat/data/5018.js","mevzuat/data/5187.js","mevzuat/data/5216.js","mevzuat/data/5237.js","mevzuat/data/5302.js","mevzuat/data/5393.js","mevzuat/data/5411.js","mevzuat/data/5442.js","mevzuat/data/5510.js","mevzuat/data/5520.js","mevzuat/data/5683.js","mevzuat/data/5779.js","mevzuat/data/5901.js","mevzuat/data/6085.js","mevzuat/data/6098.js","mevzuat/data/6100.js","mevzuat/data/6102.js","mevzuat/data/6183.js","mevzuat/data/6356.js","mevzuat/data/6362.js","mevzuat/data/657.js","mevzuat/data/7036.js","mevzuat/data/ictihat.js","mevzuat/data/index.js","mevzuat/data/mevzuat_grup1_calisma_hukuku.js","mevzuat/data/mevzuat_grup2_sosyal_guvenlik_ve_meslek.js","mevzuat/hukuk-ekonomi-lab.html","mevzuat/ictihat.html","mevzuat/index.html","mevzuat/mevzuat.css","offline.html","pdf/179472924253701.pdf","pdf/179512814888601.pdf","sim/bakan.html","sim/borsa.html","sim/burokrat.html","sim/girisim.html","sim/hakimlik.html","sim/ihale.html","sim/kur.html","sim/muzakere.html","sim/ppk.html","sim/simulasyon-merkezi.html","sim/smmm.html","sim/vaka.html","sim/valilik.html","simulasyon-merkezi.html","site-notu.js","sorbil-karne.js","sozluk-devam.js","sozluk-index.json","sponsorluk.html","ticaret-yollari.html","uye.js","veri.json"];
const CEKIRDEK = ['./', 'index.html', 'offline.html', 'icon-192.png'];
const VERI = /(\.firebasedatabase\.app|\.firebaseio\.com)$|^(api\.frankfurter\.dev|open\.er-api\.com)$/;
const DIS_KAYNAK = ['fonts.googleapis.com', 'fonts.gstatic.com', 'www.gstatic.com',
  'cdnjs.cloudflare.com', 'cdn.jsdelivr.net',
  'cdn.tailwindcss.com', 'images.pexels.com'];
const HARIC = /yonetim|admin/i;
const DOSYA = /["'`(=]\s*([^"'`()<>\s=]+\.(?:html|js|css|json|webmanifest|png|jpe?g|webp|svg|gif|ico|woff2?))(?:[?#][^"'`()<>\s]*)?(?=["'`)\s>])/gi;

const not = async (istek, yanit) => self.siteNotuEkle ? self.siteNotuEkle(istek, yanit) : yanit;

/* Uygulama "şimdi toplu indirme yapma" derse bu işaret konur; tarayıcıda hiç konmaz */
const durdu = async () => {
  try { return !!(await (await caches.open('eko-ayar')).match('/__indirme-dur')); } catch (e) { return false; }
};

async function indir(cache, liste, toplu) {
  const kuyruk = liste.map(u => new URL(u, self.registration.scope).href);
  while (kuyruk.length) {
    if (toplu && await durdu()) return;
    await Promise.all(kuyruk.splice(0, 6).map(async url => {
      try {
        if (await cache.match(url)) return; // yarıda kalırsa kaldığı yerden sürer
        const yanit = await fetch(url, { cache: 'no-cache' });
        if (yanit.ok) await cache.put(url, yanit);
      } catch (e) { /* bulunamayan dosya indirmeyi bozmasın */ }
    }));
  }
}

let indirme;
const tamamla = () => indirme || (indirme = caches.open(SURUM)
  .then(c => indir(c, TUM_DOSYALAR, true)).finally(() => { indirme = null; }));

self.addEventListener('install', e => {
  e.waitUntil(caches.open(SURUM).then(c => indir(c, CEKIRDEK)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', e => {
  e.waitUntil(caches.keys()
    .then(a => Promise.all(a.filter(k => k.startsWith('ekolog-') && k !== SURUM).map(k => caches.delete(k))))
    .then(() => self.clients.claim())
    .then(tamamla));
});

/* Giriş anahtarı saatte bir değişir: kayıt adında yerine kullanıcı kimliği kullanılır */
function veriAnahtari(adres) {
  const u = new URL(adres);
  const t = u.searchParams.get('auth');
  if (t) {
    u.searchParams.delete('auth');
    try {
      const p = JSON.parse(atob(t.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
      u.searchParams.set('kisi', p.user_id || p.sub);
    } catch (e) { return null; }
  }
  return u.href;
}

async function veri(e) {
  const anahtar = veriAnahtari(e.request.url);
  if (!anahtar) return fetch(e.request);
  const cache = await caches.open('ekolog-veri');
  try {
    const yanit = await fetch(e.request);
    if (yanit.ok) e.waitUntil(cache.put(anahtar, yanit.clone()).catch(() => {}));
    else if (yanit.status === 401 || yanit.status === 403) e.waitUntil(cache.delete(anahtar));
    return yanit;
  } catch (hata) {
    return (await cache.match(anahtar)) || Response.error();
  }
}

self.addEventListener('fetch', e => {
  const istek = e.request;
  if (istek.method !== 'GET' || istek.headers.has('range')) return;
  const url = new URL(istek.url);
  const bizim = url.origin === self.location.origin;
  if (bizim && HARIC.test(url.pathname)) return;

  if (VERI.test(url.hostname)) {
    if (HARIC.test(istek.referrer) || (istek.headers.get('accept') || '').includes('event-stream')) return;
    e.respondWith(veri(e));
    return;
  }
  if (!bizim && !DIS_KAYNAK.includes(url.hostname)) return;
  if (istek.mode === 'navigate') e.waitUntil(tamamla().catch(() => {}));

  e.respondWith((async () => {
    const cache = await caches.open(SURUM);
    const kopya = await cache.match(istek) || await cache.match(istek, { ignoreSearch: bizim });
    const ag = fetch(istek, bizim ? { cache: 'no-cache' } : undefined).then(async yanit => {
      if (yanit.ok || yanit.type === 'opaque') await cache.put(istek, yanit.clone()).catch(() => {});
      return yanit;
    });
    e.waitUntil(ag.catch(() => {}));
    try {
      if (!kopya) return await not(istek, await ag);
      /* Sayfa açılışında uzun bekletme: ağ yavaşsa kayıtlı sayfa hemen gösterilir, yenisi arkada iner */
      const sure = istek.mode === 'navigate' ? 1200 : 5000;
      const yanit = await Promise.race([ag, new Promise(tamam => setTimeout(() => tamam(kopya.clone()), sure))]);
      return await not(istek, yanit);
    } catch (hata) {
      if (kopya) return not(istek, kopya);
      if (istek.mode === 'navigate') {
        const yedek = await cache.match(new URL('offline.html', self.registration.scope).href);
        if (yedek) return yedek;
      }
      return Response.error();
    }
  })());
});
