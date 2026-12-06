/*!
 * footer.js — Eko-Log ortak alt bilgi (footer). Tek dosya, iki iş:
 *
 * 1) TARAYICIDA: Hangi sayfada çalışırsa çalışsın aynı footer'ı, aynı görünümle gösterir.
 *    - Sayfadaki tüm eski/farklı <footer> öğelerini kaldırır, yerine tek bir footer koyar.
 *    - Renk sayfa temasından gelir (lacivert/altın, açık mod dahil); zemin şeffaftır,
 *      yani sayfa zeminiyle aynı renktir. Mor/farklı bant kalmaz.
 *    - Sayfa içinde geçiş yapılsa, footer silinse ya da başka betik yenisini eklese
 *      kendini düzeltir (MutationObserver).
 *    - Simülasyon (tam sayfa) ekranlarında da görünür; yazdırmada ve ppk modunda gizlenir.
 *
 * 2) TERMINALDE:  node footer.js [klasor]
 *    Klasordeki (alt klasorler dahil) tum .html dosyalarina bu betigin etiketini ekler.
 *    Tekrar calistirmak guvenlidir (ekliyse dokunmaz). Betik site kokunde durmalidir.
 *
 * Metni/bağlantıları değiştirmek için sadece AYAR bölümünü düzenle; tüm sayfalar birlikte değişir.
 */
(function () {
  'use strict';

  /* ===================== AYAR ===================== */
  var AYAR = {
    telif: '\u00a9 2026 Eko-Log | Bu web sitesi Ekonomi ve Diyalog Toplulu\u011fu \u00f6\u011frencilerinin ' +
           'ba\u011f\u0131ms\u0131z giri\u015fimidir; \u0130n\u00f6n\u00fc \u00dcniversitesi\u2019nin resmi yay\u0131n organ\u0131 de\u011fildir.',
    eposta: 'ekologtopluluk0@gmail.com',
    iletisimEtiketi: '\u0130leti\u015fim: ',
    gizlilik: 'Anonim ziyaret say\u0131s\u0131 tutulur; \u00e7erez ve ki\u015fisel veri kullan\u0131lmaz.'
  };
  /* ================================================= */

  /* ---------- TERMINAL: tum HTML dosyalarina etiket ekle ---------- */
  if (typeof window === 'undefined' && typeof require === 'function') {
    var fs = require('fs'), path = require('path');
    var kok = path.resolve(process.argv[2] || path.dirname(__filename));
    var betik = path.resolve(__filename);
    var eklenen = 0, atlanan = 0;

    (function gez(klasor) {
      fs.readdirSync(klasor, { withFileTypes: true }).forEach(function (d) {
        var yol = path.join(klasor, d.name);
        if (d.isDirectory()) {
          if (d.name !== '.git' && d.name !== 'node_modules') gez(yol);
          return;
        }
        if (!/\.html?$/i.test(d.name)) return;
        var ic = fs.readFileSync(yol, 'utf8');
        if (/src=["'][^"']*footer\.js/i.test(ic)) { atlanan++; return; }
        var rel = path.relative(path.dirname(yol), betik).split(path.sep).join('/');
        var etiket = '<script src="' + rel + '" defer><\/script>\n';
        var i = ic.toLowerCase().lastIndexOf('</body>');
        fs.writeFileSync(yol, i === -1 ? ic + '\n' + etiket : ic.slice(0, i) + etiket + ic.slice(i));
        eklenen++;
        console.log('eklendi: ' + path.relative(kok, yol));
      });
    })(kok);

    console.log('\nBitti: ' + eklenen + ' dosyaya eklendi, ' + atlanan + ' dosya zaten ekliydi.');
    return;
  }

  /* ---------- TARAYICI ---------- */
  if (typeof document === 'undefined' || window.__ekoFooter) return;
  window.__ekoFooter = true;

  var SINIF = 'ekof';
  var D = document;

  function cssEkle() {
    if (D.getElementById('ekof-css')) return;
    var st = D.createElement('style');
    st.id = 'ekof-css';
    st.textContent =
      'footer.' + SINIF + '{display:block;position:relative;z-index:1;clear:both;margin:0;' +
        'padding:34px 0 calc(40px + env(safe-area-inset-bottom,0px));background:transparent!important;border:0;' +
        'color:var(--mut,#8fa0b8)!important;font:14.5px/1.6 "Instrument Sans",system-ui,sans-serif}' +
      'footer.' + SINIF + ' .ekof-w{max-width:1180px;margin:0 auto;padding:0 22px;display:flex;flex-wrap:wrap;' +
        'gap:8px 24px;justify-content:space-between;align-items:baseline}' +
      'footer.' + SINIF + ' .ekof-t{flex:1 1 420px;min-width:0}' +
      'footer.' + SINIF + ' .ekof-c{white-space:nowrap}' +
      'footer.' + SINIF + ' .ekof-g{flex:1 1 100%;opacity:.75;font-size:.92em}' +
      'footer.' + SINIF + ' a{color:var(--g2,#e8cb8f);text-decoration:none;font-weight:600}' +
      'footer.' + SINIF + ' a:hover{text-decoration:underline}' +
      '@media(max-width:640px){footer.' + SINIF + ' .ekof-w{flex-direction:column;align-items:center;text-align:center}' +
        'footer.' + SINIF + ' .ekof-t{flex-basis:auto}}' +
      '@media screen{body:has(.page.sim.on) footer.' + SINIF + '{display:block!important}}' +
      '@media print{footer.' + SINIF + '{display:none!important}}' +
      'body.ppkmode footer.' + SINIF + '{display:none!important}';
    (D.head || D.documentElement).appendChild(st);
  }

  function olustur() {
    var f = D.createElement('footer');
    f.className = SINIF;
    f.innerHTML =
      '<div class="ekof-w">' +
        '<span class="ekof-t" data-site-notu="1"></span>' +
        '<span class="ekof-c"></span>' +
        '<span class="ekof-g"></span>' +
      '</div>';
    f.querySelector('.ekof-t').textContent = AYAR.telif;
    var c = f.querySelector('.ekof-c');
    c.appendChild(D.createTextNode(AYAR.iletisimEtiketi));
    var a = D.createElement('a');
    a.href = 'mailto:' + AYAR.eposta;
    a.textContent = AYAR.eposta;
    c.appendChild(a);
    f.querySelector('.ekof-g').textContent = AYAR.gizlilik;
    return f;
  }

  var bekliyor = false;
  function duzelt() {
    bekliyor = false;
    if (!D.body) return;
    cssEkle();

    var footerlar = D.querySelectorAll('footer');
    var bizim = null;
    for (var i = 0; i < footerlar.length; i++) {
      var f = footerlar[i];
      if (f.classList.contains(SINIF) && !bizim) { bizim = f; continue; }
      if (f.closest && f.closest('template,[hidden]') && !f.classList.contains(SINIF)) continue;
      // Sayfa makalelerinin kendi <article><footer> bloklarına dokunma: yalnızca sayfa düzeyindeki footer'lar
      if (f.closest && f.closest('article,section,aside,main,blockquote')) continue;
      f.remove();
    }
    if (!bizim) bizim = olustur();
    if (bizim.parentNode !== D.body || D.body.lastElementChild !== bizim) {
      // betik etiketleri, toast vb. arkasına değil, en sona
      D.body.appendChild(bizim);
    }
  }

  function planla() {
    if (bekliyor) return;
    bekliyor = true;
    (window.requestAnimationFrame || setTimeout)(duzelt);
  }

  function basla() {
    duzelt();
    try {
      new MutationObserver(function (kayitlar) {
        for (var i = 0; i < kayitlar.length; i++) {
          var k = kayitlar[i];
          if (k.target === D.body || k.target === D.documentElement) { planla(); return; }
          for (var j = 0; j < k.addedNodes.length; j++) {
            var n = k.addedNodes[j];
            if (n.nodeName === 'FOOTER' || (n.querySelector && n.querySelector('footer'))) { planla(); return; }
          }
        }
      }).observe(D.documentElement, { childList: true, subtree: true });
    } catch (e) {}
    addEventListener('hashchange', planla);
    addEventListener('load', planla);
  }

  if (D.readyState === 'loading') D.addEventListener('DOMContentLoaded', basla);
  else basla();
})();
