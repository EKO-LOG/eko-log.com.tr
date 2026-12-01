/*!
 * cekmece-menu.js — Eko-Log çekmeceli menüsü, her sayfaya tek satırla.
 *
 * Sayfaya ekle (alt klasördeki sayfada yolu ../cekmece-menu.js yap):
 *     <script src="cekmece-menu.js" defer></script>
 *
 * Hepsine birden ekle (betik site kökünde dursun):
 *     node cekmece-menu.js
 * Tekrar çalıştırmak güvenlidir. Kendi menüsü olan sayfaya (ör. index.html) dokunmaz.
 *
 * Düğmenin yerini kendin seçmek istersen sayfaya boş bir kutu koy:
 *     <div data-eko-menu></div>
 *
 * MENÜYÜ DEĞİŞTİRMEK İÇİN yalnızca aşağıdaki MENU listesini düzenle.
 */
(function () {
  'use strict';

  /* ---------- TERMİNAL: tüm HTML dosyalarına etiketi ekle ---------- */
  if (typeof window === 'undefined') {
    var fs = require('fs'), path = require('path');
    var kok = path.resolve(process.argv[2] || __dirname), eklenen = 0, atlanan = 0;
    (function gez(klasor) {
      fs.readdirSync(klasor, { withFileTypes: true }).forEach(function (d) {
        var yol = path.join(klasor, d.name);
        if (d.isDirectory()) { if (d.name !== '.git' && d.name !== 'node_modules') gez(yol); return; }
        if (!/\.html?$/i.test(d.name)) return;
        var ic = fs.readFileSync(yol, 'utf8');
        if (ic.indexOf('cekmece-menu.js') !== -1 || ic.indexOf('id="drawer-menu-js"') !== -1) { atlanan++; return; }
        var rel = path.relative(path.dirname(yol), __filename).split(path.sep).join('/');
        var etiket = '<script src="' + rel + '" defer><\/script>\n';
        var s = ic.match(/<\/body>(?![\s\S]*<\/body>)/i), i = s ? s.index : -1;   /* son </body>; İ harfi konumu kaydırmaz */
        fs.writeFileSync(yol, i === -1 ? ic + '\n' + etiket : ic.slice(0, i) + etiket + ic.slice(i));
        eklenen++; console.log('eklendi: ' + path.relative(kok, yol));
      });
    })(kok);
    console.log('\nBitti: ' + eklenen + ' dosyaya eklendi, ' + atlanan + ' dosya atlandı.');
    return;
  }

  /* ---------- MENÜ ---------- [yazı, adres, alt sayfalar]. Adresler site köküne göredir. */
  var MENU = [
    ['Ana Sayfa', 'index.html'],
    ['Simülasyon Merkezi', 'simulasyon-merkezi.html', [['vaka','Vaka Analizi'],['ppk','Başkan Simülasyonu'],['borsa','Borsa Simülasyonu'],['bakan','Bakanlık Simülasyonu'],['girisim','Girişimci'],['kur','Dış Ticaret'],['burokrat','Kamu Bürokratı'],['muzakere','Müzakere Masası'],['ihale','Kamu İhalesi'],['hakimlik','Hâkimlik Simülasyonu'],['valilik','Kaymakamlık ve Valilik'],['smmm','Mali Müşavirlik']]],
    ['Meslekler', 'index.html#/meslekler', [['meslek','Kariyer Meslek Tanıtımı'],['kadrolar','Kariyer Kadroları'],['mulakat','Mülakat Prova Modu'],['mulakat-bilgi','Kurum Mülakatı Bilgilendirme'],['mulakat-basvuru','Mülakat Simülasyonu Başvuruları'],['quiz','Terim Quiz'],['yol','Kariyer Testi']]],
    ['İktisadi Ansiklopedi', 'ansiklopedi.html#/ansiklopedi', [['sozluk','Ekonomi Sözlüğü'],['anatomi','Kavramın Anatomisi'],['efsane','İktisadi Şehir Efsaneleri'],['kisiler','İktisat Düşünürleri'],['tarih','Ekonomi Tarihi Çizelgesi'],['sektor','Sektör Dosyaları']]],
    ['Veri ve Pariteler', 'index.html#/piyasa', [['pariteler','Pariteler'],['makro','Makro Gösterge Panosu'],['korelasyon','Korelasyon ve Hareket Deneyicisi'],['ulke','Ülke Karşılaştırma'],['ticaret-yollari.html','Ticaret Yolları Haritası'],['turkiye','Türkiye Ekonomisi Dosyaları'],['kaynak','Kaynaklar'],['veri','İktisat Grafikleri ve Okuma Okulu'],['esneklik','Fiyat / Miktar / Esneklik Deneyi'],['urun','Bir Ürünün Hikâyesi'],['iktisatci','İktisatçı Gözünden'],['hesap','Hesaplayıcılar'],['finans','Finansal Hesaplayıcı Paketi'],['kirilim','Döviz / Altın / Mevduat Kırılımı'],['asgari','Asgari Ücret ve Alım Gücü'],['vergidilim','Vergi Dilimi Görselleştirici'],['gano','GANO / AGNO Simülatörü'],['matris','Kaynak Dağıtım Bulmacası'],['kitlik','Kıtlık ve Stok Denge Oyunu'],['okultesti','Risk Profili ve Okul Testi']]],
    ['Kalkınma', 'kalkinma/'],
    ['Gazete ve Dergi', 'index.html#/yayin', [['gazete','Diyalog Gazetesi'],['dergi','İktisadi Kalkınma Dergisi'],['makale','Makale Yazımı'],['ceviri','Çeviri Köşesi'],['arastirma','Ortak Araştırma Projeleri'],['arsiv','Arşiv']]],
    ['Gündem', 'gundem.html'],
    ['Topluluk', 'index.html#/etkinlik', [['paylas','Paylaşım Kartı'],['fikir','Fikir Muharebesi'],['yatay','Yatay Bakış'],['konferanslar','Konferanslar'],['arastirma','Ortak Araştırma Projeleri']]],
    ['Eko Bot', 'eko-bot.html'],
    ['Eko-Plus', 'eko-plus/', null, 'uye'],   /* yalnızca onaylı üyeye görünür */
    ['Katıl', 'index.html#/katil']
  ];
  var LOGO = 'data:image/jpeg;base64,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';

  var D = document, betik = D.currentScript;
  var KOK = new URL('.', betik && betik.src ? betik.src : location.href);

  function basla() {
    /* Sayfanın kendi çekmecesi varsa ya da sayfa bir çerçeve (iframe) içindeyse hiçbir şey yapma */
    if (D.getElementById('dmenu') || D.getElementById('mbtn') || D.getElementById('ekm') || window.top !== window.self) return;

    function el(etiket, sinif, yazi) { var e = D.createElement(etiket); if (sinif) e.className = sinif; if (yazi) e.textContent = yazi; return e; }
    function logo() { var i = el('img'); i.src = LOGO; i.alt = ''; return i; }
    function uyeMi() {
      try { var s = JSON.parse(localStorage.getItem('eko_uye') || 'null'); if (s && s.uid && localStorage.getItem('eko_uye_ok') === s.uid) return true; } catch (e) {}
      return D.body.classList.contains('uye-ok');
    }
    function sade(p) { return p.replace(/index\.html$/, '').replace(/\/$/, ''); }
    function rota(h) { return h.replace(/^#\/?/, '').split('/')[0]; }
    function buradaMi(u) {
      if (sade(u.pathname) !== sade(location.pathname)) return false;
      var hedef = rota(u.hash);
      if (hedef) return hedef === rota(location.hash);
      return !/index\.html$/.test(u.pathname) || !rota(location.hash);   /* Ana Sayfa */
    }
    function ok(yol) { return '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="' + yol + '" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/></svg>'; }

    var stil = el('style');
    stil.textContent = [
      ".ekm-dugme{flex:none;width:44px;height:44px;margin:0;padding:0;border:0;border-radius:50%;background:transparent;display:grid;place-items:center;cursor:pointer;-webkit-tap-highlight-color:transparent;pointer-events:auto}",
      ".ekm-dugme img{display:block;width:38px;height:38px;border-radius:50%;background:#fff;box-shadow:0 0 0 2px rgba(255,122,69,.55);transition:transform .3s}",
      ".ekm-dugme:active img{transform:scale(.9)}",
      ".ekm-dugme:focus-visible{outline:3px solid #ff8f5a;outline-offset:2px}",
      ".ekm-nav{justify-content:flex-start!important}",
      ".ekm-nav>.ekm-dugme+*{margin-right:auto}",
      "@media (max-width:760px){.ekm-nav{flex-wrap:wrap;row-gap:10px}.ekm-nav>.menu,.ekm-nav>.bm-menu{order:3;width:100%;margin:0}}",
      ".ekm-serit{position:sticky;top:0;z-index:99980;display:flex;align-items:center;gap:10px;padding:calc(7px + env(safe-area-inset-top,0px)) 14px 7px;background:#1c1328;box-shadow:0 8px 20px -14px rgba(0,0,0,.7)}",
      ".ekm-serit a{font:800 21px/1 \"Bricolage Grotesque\",\"Trebuchet MS\",sans-serif;color:#ff8f5a;text-decoration:none}",
      "html.ekm-kilit,html.ekm-kilit body{overflow:hidden}",
      "#ekm{position:fixed;inset:0;z-index:99990;visibility:hidden;pointer-events:none;transition:visibility 0s linear .38s;text-align:left}",
      "#ekm *{box-sizing:border-box}",
      "#ekm.acik{visibility:visible;pointer-events:auto;transition-delay:0s}",
      "#ekm .ekm-perde{position:absolute;inset:0;background:rgba(10,5,18,.6);opacity:0;transition:opacity .3s}",
      "#ekm.acik .ekm-perde{opacity:1}",
      "#ekm .ekm-panel{position:absolute;top:0;right:0;bottom:0;width:min(86vw,440px);display:flex;flex-direction:column;background:#1c1328;color:#f6f0fb;box-shadow:-24px 0 60px -20px rgba(0,0,0,.65);transform:translateX(100%);transition:transform .38s cubic-bezier(.22,1,.36,1);padding:env(safe-area-inset-top,0px) 0 env(safe-area-inset-bottom,0px)}",
      "#ekm.acik .ekm-panel{transform:none}",
      "#ekm .ekm-ust{display:flex;align-items:center;gap:12px;padding:12px 14px 12px 22px;border-bottom:1px solid rgba(255,255,255,.2)}",
      "#ekm .ekm-ust img{width:36px;height:36px;border-radius:50%;background:#fff;flex:none}",
      "#ekm .ekm-ust b{flex:1;font:800 22px/1 \"Bricolage Grotesque\",\"Trebuchet MS\",sans-serif;color:#ff8f5a}",
      "#ekm button{cursor:pointer;color:#fff;display:grid;place-items:center;padding:0;border-radius:50%;flex:none;-webkit-tap-highlight-color:transparent}",
      "#ekm .ekm-x{width:44px;height:44px;border:0;background:rgba(255,255,255,.09)}",
      "#ekm svg{width:20px;height:20px;flex:none}",
      "#ekm ul{list-style:none;margin:0;padding:0}",
      "#ekm .ekm-liste{flex:1;overflow-y:auto;overscroll-behavior:contain}",
      "#ekm li{margin:0;padding:0;border:0;background:none}",
      "#ekm .ekm-liste>li{border-bottom:1px solid rgba(255,255,255,.2)}",
      "#ekm .ekm-satir{display:flex;align-items:center}",
      "#ekm a{position:relative;display:flex;flex:1;align-items:center;justify-content:space-between;gap:12px;min-width:0;min-height:62px;margin:0;padding:12px 22px;border:0;border-radius:0;color:#f6f0fb;text-decoration:none;font:500 20px/1.25 \"Instrument Sans\",system-ui,sans-serif;background:none}",
      "#ekm a:hover{background:rgba(255,255,255,.07)}",
      "#ekm a:focus-visible,#ekm button:focus-visible{outline:3px solid #ff8f5a;outline-offset:-3px}",
      "#ekm a.burada{font-weight:700;background:rgba(255,255,255,.08)}",
      "#ekm a.burada::before{content:\"\";position:absolute;left:0;top:12px;bottom:12px;width:4px;border-radius:0 4px 4px 0;background:linear-gradient(180deg,#ff6470,#ff8f5a)}",
      "#ekm .ekm-tg{width:40px;height:40px;margin:0 16px 0 4px;border:1.5px solid rgba(255,255,255,.4);background:rgba(255,255,255,.1)}",
      "#ekm .ekm-tg svg{width:18px;height:18px;transition:transform .32s}",
      "#ekm li.acik .ekm-tg{background:linear-gradient(135deg,#ff6470,#ff8f5a);border-color:transparent}",
      "#ekm li.acik .ekm-tg svg{transform:rotate(180deg)}",
      "#ekm .ekm-sar{display:grid;grid-template-rows:0fr;transition:grid-template-rows .32s}",
      "#ekm li.acik>.ekm-sar{grid-template-rows:1fr}",
      "#ekm .ekm-alt{min-height:0;overflow:hidden;visibility:hidden;background:rgba(255,255,255,.035);transition:visibility 0s linear .32s}",
      "#ekm li.acik>.ekm-sar>.ekm-alt{visibility:visible;transition-delay:0s}",
      "#ekm .ekm-alt a{min-height:48px;padding:10px 22px 10px 40px;font-size:17px;font-weight:400}",
      "#ekm .ekm-alt a.burada{font-weight:700}",
      "#ekm .ekm-alt a.burada::before{left:22px}",
      "@media (prefers-reduced-motion:reduce){#ekm,#ekm *{transition:none!important}}",
      "@media print{#ekm,.ekm-dugme,.ekm-serit{display:none!important}}"
    ].join('\n');
    D.head.appendChild(stil);

    /* ----- çekmece ----- */
    var kutu = el('div'); kutu.id = 'ekm';
    kutu.innerHTML = '<div class="ekm-perde"></div><div class="ekm-panel" role="dialog" aria-modal="true" aria-label="Ana menü"><div class="ekm-ust"><b>Eko-Log</b><button type="button" class="ekm-x" aria-label="Menüyü kapat">' + ok('M6 6l12 12M18 6L6 18') + '</button></div><ul class="ekm-liste"></ul></div>';
    D.body.appendChild(kutu);
    var panel = kutu.querySelector('.ekm-panel'), liste = kutu.querySelector('.ekm-liste'), kapatD = kutu.querySelector('.ekm-x'), dugmeler = [], acik = false, sonOdak = null;
    kutu.querySelector('.ekm-ust').insertBefore(logo(), kutu.querySelector('.ekm-ust b'));

    function altAc(li, tg, ac) { li.classList.toggle('acik', ac); tg.setAttribute('aria-expanded', ac); tg.setAttribute('aria-label', li.dataset.ad + (ac ? ' alt sayfalarını kapat' : ' alt sayfalarını aç')); }
    function bag(yazi, u) { var a = el('a'); a.href = u.href; a.appendChild(el('span', '', yazi)); if (buradaMi(u)) { a.className = 'burada'; a.setAttribute('aria-current', 'page'); } return a; }

    function kur() {
      liste.textContent = '';
      MENU.forEach(function (m, n) {
        if (m[3] === 'uye' && !uyeMi()) return;
        var li = el('li'), satir = el('div', 'ekm-satir'), a = bag(m[0], new URL(m[1], KOK));
        li.dataset.ad = m[0]; satir.appendChild(a); li.appendChild(satir);
        if (!m[2]) a.insertAdjacentHTML('beforeend', ok('M9 4.5l7.5 7.5L9 19.5'));
        else {
          var sar = el('div', 'ekm-sar'), ul = el('ul', 'ekm-alt'), tg = el('button', 'ekm-tg'), icerde = false;
          m[2].forEach(function (k) {
            var adres = /\.html$/.test(k[0]) ? k[0] : m[1].split('#')[0] + '#/' + k[0];
            var l = el('li'), b = bag(k[1], new URL(adres, KOK));
            if (b.className) icerde = true;
            l.appendChild(b); ul.appendChild(l);
          });
          ul.id = 'ekm-alt' + n; tg.type = 'button'; tg.setAttribute('aria-controls', ul.id); tg.innerHTML = ok('M5.5 9l6.5 6.5L18.5 9');
          satir.appendChild(tg); sar.appendChild(ul); li.appendChild(sar);
          if (icerde) a.classList.add('burada');
          altAc(li, tg, icerde);                       /* bulunduğun bölüm açık gelir */
          tg.addEventListener('click', function () {
            var ac = !li.classList.contains('acik');
            if (ac) [].forEach.call(liste.querySelectorAll('li.acik'), function (o) { altAc(o, o.querySelector('.ekm-tg'), false); });
            altAc(li, tg, ac);
          });
        }
        liste.appendChild(li);
      });
    }
    function durum() { dugmeler.forEach(function (d) { d.setAttribute('aria-expanded', acik); d.setAttribute('aria-label', acik ? 'Menüyü kapat' : 'Menüyü aç'); }); }
    function ac(d) { if (acik) return; kur(); acik = true; sonOdak = d; kutu.classList.add('acik'); D.documentElement.classList.add('ekm-kilit'); durum(); setTimeout(function () { kapatD.focus(); }, 60); }
    function kapat(odakla) { if (!acik) return; acik = false; kutu.classList.remove('acik'); D.documentElement.classList.remove('ekm-kilit'); durum(); if (odakla && sonOdak) sonOdak.focus(); }

    /* ----- düğmeye yer aç ----- */
    function dugme() {
      var d = el('button', 'ekm-dugme'); d.type = 'button'; d.title = 'Menü'; d.setAttribute('aria-haspopup', 'dialog'); d.appendChild(logo());
      d.addEventListener('click', function () { ac(d); }); dugmeler.push(d); return d;
    }
    function bul(s) { return [].slice.call(D.querySelectorAll(s)); }
    var yer = bul('[data-eko-menu]'), ustMenu = false;
    if (!yer.length) { yer = bul('.bm-nav, .hero nav, .banner nav'); ustMenu = yer.length > 0; }   /* büyük görselli sayfalar */
    if (!yer.length) yer = bul('#site-hd .sbar, header .bar').slice(0, 1);                         /* hazır üst çubuk */
    if (yer.length) yer.forEach(function (y) { if (ustMenu) y.classList.add('ekm-nav'); y.insertBefore(dugme(), y.firstChild); });
    else {                                                                                         /* hiçbiri yoksa üstte kendi şeridi */
      var serit = el('div', 'ekm-serit'), ev = el('a', '', 'Eko-Log'); ev.href = new URL('index.html', KOK).href;
      serit.appendChild(dugme()); serit.appendChild(ev); D.body.insertBefore(serit, D.body.firstChild);
    }
    durum();

    /* ----- kapatma yolları ve klavye ----- */
    kapatD.addEventListener('click', function () { kapat(true); });
    kutu.querySelector('.ekm-perde').addEventListener('click', function () { kapat(true); });
    liste.addEventListener('click', function (e) { if (e.target.closest('a')) kapat(false); });
    addEventListener('hashchange', function () { kapat(false); });
    D.addEventListener('keydown', function (e) {
      if (!acik) return;
      if (e.key === 'Escape') { e.preventDefault(); kapat(true); return; }
      if (e.key !== 'Tab') return;
      var f = [].filter.call(panel.querySelectorAll('button,a'), function (x) { return getComputedStyle(x).visibility !== 'hidden'; }), i = f.indexOf(D.activeElement);
      if (e.shiftKey && i <= 0) { e.preventDefault(); f[f.length - 1].focus(); }
      else if (!e.shiftKey && (i === -1 || i === f.length - 1)) { e.preventDefault(); f[0].focus(); }
    });
    var x = 0, y = 0;   /* sağa kaydırınca kapanır */
    panel.addEventListener('touchstart', function (e) { x = e.touches[0].clientX; y = e.touches[0].clientY; }, { passive: true });
    panel.addEventListener('touchend', function (e) { var t = e.changedTouches[0]; if (t.clientX - x > 70 && Math.abs(t.clientY - y) < 50) kapat(true); }, { passive: true });
  }

  if (D.readyState === 'loading') D.addEventListener('DOMContentLoaded', basla); else basla();
})();
