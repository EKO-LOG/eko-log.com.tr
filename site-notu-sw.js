/*!
 * site-notu-sw.js — TEK DOSYA, TUM SAYFALAR.
 *
 * Kurulum: bu dosyayi site kokune (sw.js'in yanina) yukle; sw.js zaten buna baglanacak sekilde
 * hazirlandi (importScripts + sayfa cevabini self.siteNotuEkle'den gecirme).
 *
 * Sitedeki HER HTML sayfasi (simdiki ve ileride eklenecek olanlar dahil) tarayiciya giderken
 * notu otomatik olarak icine alir. Sayfalara dokunmak gerekmez.
 * Metni degistirmek icin sadece asagidaki METIN'i duzenle.
 */
var METIN = '© 2027 Eko-Log | Bu web sitesi Ekonomi ve Diyalog Topluluğu öğrencilerinin ' +
            'bağımsız girişimidir; İnönü Üniversitesi’nin resmi yayın organı değildir.';

/* ---- Sayfada calisan kisim (SW bunu her sayfaya gomer) ---- */
function sayfaNotu(METIN) {
  'use strict';
  var css = document.createElement('style');
  css.textContent = '@media screen{body:has(.page.sim.on) footer{display:block!important}}';
  document.head.appendChild(css);

  function uygula() {
    var footer = document.querySelector('footer');
    if (!footer) {
      var cs = getComputedStyle(document.body);
      if (cs.overflowY === 'hidden') return;               // sabit yukseklikli uygulama ekrani (sohbet vb.)
      var sabit = cs.display === 'flex' || cs.display === 'inline-flex' || cs.display === 'grid';
      var st = document.createElement('style');
      st.textContent =
        'footer.site-notu-footer{background:#1a0b1f;color:#cdbfe0;padding:28px 0 calc(34px + env(safe-area-inset-bottom,0px));font:15px/1.6 "Instrument Sans",system-ui,sans-serif}' +
        'footer.site-notu-footer .wrap{max-width:1100px;margin:0 auto;padding:0 22px}' +
        (sabit ? 'footer.site-notu-footer{position:fixed;left:0;right:0;bottom:0;z-index:5;font-size:12px;line-height:1.45;padding:8px 0 calc(8px + env(safe-area-inset-bottom,0px))}' +
                 'footer.site-notu-footer .wrap{padding:0 14px}' : '');
      document.head.appendChild(st);
      if (sabit) document.body.style.paddingBottom = 'calc(64px + env(safe-area-inset-bottom,0px))';
      footer = document.createElement('footer');
      footer.className = 'site-notu-footer';
      var w = document.createElement('div');
      w.className = 'wrap';
      footer.appendChild(w);
      document.body.appendChild(footer);
    }
    var wrap = footer.querySelector('.wrap') || footer;
    var satir = footer.querySelector('[data-site-notu]');
    if (!satir) {
      var adaylar = wrap.querySelectorAll('span');
      for (var i = 0; i < adaylar.length; i++) {
        if (adaylar[i].textContent.indexOf('\u00a9') !== -1) { satir = adaylar[i]; break; }
      }
      if (!satir) { satir = document.createElement('span'); wrap.insertBefore(satir, wrap.firstChild); }
      satir.setAttribute('data-site-notu', '1');
      satir.removeAttribute('data-k');
    }
    if (satir.textContent !== METIN) satir.textContent = METIN;
  }

  function basla() {
    uygula();
    if (!document.querySelector('footer')) return;
    try {
      new MutationObserver(function () {
        var s = document.querySelector('footer [data-site-notu]');
        if (!s || s.textContent !== METIN) uygula();
      }).observe(document.querySelector('footer'), { childList: true, subtree: true, characterData: true });
    } catch (e) {}
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', basla);
  else basla();
}

/* ---- Sayfa açılırken görünen ekran: her sayfaya özel çizim, ad ve kısa cümle ---- */
function sayfaYukleniyor() {
  var p = location.pathname, h = location.hash, A = '#d6bc84', M = '#4d9bff', Y = '#3ecf8e';
  function an(ad, deger, sure, bas) {
    return '<animate attributeName="' + ad + '" values="' + deger + '" dur="' + sure + 's" begin="' + (bas || 0) + 's" repeatCount="indefinite"/>';
  }
  function cizgi(d, renk, kalin) {
    return '<path d="' + d + '" fill="none" stroke="' + (renk || A) + '" stroke-width="' + (kalin || 4) + '" stroke-linecap="round" stroke-linejoin="round"/>';
  }
  function grafik() {
    return cizgi('M90 30V120H212', '#2c4266', 3) +
      '<path d="M96 108L122 86L142 98L168 62L186 72L208 38" fill="none" stroke="' + Y + '" stroke-width="5" stroke-linecap="round" stroke-linejoin="round" stroke-dasharray="180">' +
      an('stroke-dashoffset', '180;0;0', 1.6) + '</path><circle cx="208" cy="38" r="5" fill="' + Y + '">' + an('r', '0;0;7;4', 1.6) + '</circle>';
  }
  var CIZIM = {
    parite: ['Pariteler', 'Güncel kurlar alınıyor', grafik()],
    sozluk: ['Ekonomi Sözlüğü', 'Sayfalar çevriliyor',
      cizgi('M150 48C128 34 104 34 88 42V114C104 106 128 106 150 118C172 106 196 106 212 114V42C196 34 172 34 150 48V118') +
      '<path fill="' + A + '" fill-opacity=".35" stroke="' + A + '" stroke-width="3">' +
      an('d', 'M150 48C166 38 188 36 204 42V106C188 102 166 104 150 116Z;M150 48C152 30 154 24 156 26V96C154 98 152 104 150 116Z;M150 48C134 38 112 36 96 42V106C112 102 134 104 150 116Z', 1.1) + '</path>'],
    sim: ['Simülasyon Merkezi', 'Karar masası hazırlanıyor',
      [[46, '108;196;108'], [76, '190;112;190'], [106, '140;172;140']].map(function (s, i) {
        return cizgi('M92 ' + s[0] + 'H212', '#2c4266', 5) + '<circle cy="' + s[0] + '" r="10" fill="' + [A, M, Y][i] + '">' + an('cx', s[1], 1.5 + i * 0.25) + '</circle>';
      }).join('')],
    uye: ['Üye Alanı', 'Hesabın açılıyor',
      '<circle cx="150" cy="62" r="19" fill="' + A + '"/><path d="M116 116C116 82 184 82 184 116Z" fill="' + A + '"/>' +
      '<circle cx="150" cy="76" r="56" fill="none" stroke="' + M + '" stroke-width="4" stroke-linecap="round" stroke-dasharray="90 262">' + an('stroke-dashoffset', '352;0', 1.2) + '</circle>'],
    meslek: ['Meslekler', 'Kariyer dosyaları açılıyor',
      '<g>' + '<animateTransform attributeName="transform" type="translate" values="0 0;0 -9;0 0" dur="1s" repeatCount="indefinite"/>' +
      cizgi('M128 52V40H172V52') + '<rect x="96" y="52" width="108" height="66" rx="10" fill="none" stroke="' + A + '" stroke-width="4"/>' + cizgi('M96 80H204') +
      '<rect x="140" y="72" width="20" height="17" rx="3" fill="' + A + '"/></g>'],
    il: ['Kalkınma', 'İl verileri yükleniyor',
      '<ellipse cx="150" cy="122" ry="5" fill="#000" opacity=".5">' + an('rx', '30;16;30', 1) + '</ellipse><g>' +
      '<animateTransform attributeName="transform" type="translate" values="0 0;0 -16;0 0" dur="1s" repeatCount="indefinite"/>' +
      '<path d="M150 118C128 90 118 76 118 60a32 32 0 0 1 64 0C182 76 172 90 150 118Z" fill="' + A + '"/><circle cx="150" cy="60" r="12" fill="#08121f"/></g>'],
    yayin: ['Gazete ve Dergi', 'Baskı hazırlanıyor',
      '<rect x="100" y="32" width="100" height="94" rx="6" fill="none" stroke="' + A + '" stroke-width="4"/>' + cizgi('M114 50H186', A, 8) +
      [68, 82, 96, 110].map(function (y, i) {
        return '<path d="M114 ' + y + 'H186" stroke="#8fa6cc" stroke-width="4" stroke-linecap="round" stroke-dasharray="72">' + an('stroke-dashoffset', '72;0;0', 1.5, i * 0.18) + '</path>';
      }).join('')],
    ana: ['Eko-Log', 'Ekonomi ve Diyalog Topluluğu',
      [0, 1, 2, 3, 4].map(function (i) {
        var b = [34, 52, 44, 70, 90][i], x = 96 + i * 23;
        return '<rect x="' + x + '" width="15" rx="4" fill="' + (i === 4 ? Y : A) + '" y="' + (120 - b) + '" height="' + b + '">' +
          an('height', (b * 0.35) + ';' + b + ';' + (b * 0.35), 1.2, i * 0.12) + an('y', (120 - b * 0.35) + ';' + (120 - b) + ';' + (120 - b * 0.35), 1.2, i * 0.12) + '</rect>';
      }).join('')]
  };
  var k = 'ana';
  if (/ansiklopedi/.test(p)) k = 'sozluk';
  else if (/simulasyon-merkezi|\/sim\//.test(p)) k = 'sim';
  else if (/eko-plus/.test(p) || /^#\/(katil|uye)/.test(h)) k = 'uye';
  else if (/meslek/.test(p) || /^#\/(meslek|kadrolar|mulakat|quiz|yol)/.test(h)) k = 'meslek';
  else if (/kalkinma/.test(p)) k = 'il';
  else if (/^#\/(yayin|gazete|dergi|makale|ceviri|arsiv)/.test(h)) k = 'yayin';
  else if (/^#\/(piyasa|parite|makro|ulke|korelasyon|hesap|finans)/.test(h) || /ticaret-yollari/.test(p)) k = 'parite';
  var c = CIZIM[k];
  var svg = '<svg xmlns="http://www.w3.org/2000/svg" width="300" height="240" viewBox="0 0 300 240">' + c[2] +
    '<text x="150" y="178" text-anchor="middle" font-family="Georgia,serif" font-weight="700" font-size="27" fill="' + A + '">' + c[0] + '</text>' +
    '<text x="150" y="206" text-anchor="middle" font-family="system-ui,sans-serif" font-size="14" fill="#8fa6cc">' + c[1] + '</text></svg>';
  var s = document.createElement('style');
  s.textContent = 'html.boot::after{content:""!important;z-index:2147483646!important;background:#08121f url("data:image/svg+xml,' + encodeURIComponent(svg) + '") center/300px 240px no-repeat!important}';
  document.head.appendChild(s);
}

/* ---- Service worker kismi: her HTML sayfaya notu ekler ---- */
(function () {
  'use strict';
  function kacis(s) {   // ASCII disi karakterleri \uXXXX yap: sayfa charset'inden bagimsiz olsun
    return s.replace(/[\u0080-\uffff]/g, function (c) {
      return '\\u' + ('0000' + c.charCodeAt(0).toString(16)).slice(-4);
    });
  }
  var ETIKET = '<script id="site-notu-js">(' + sayfaNotu.toString().replace(/<\/script/gi, '<\\/script') +
               ')(' + kacis(JSON.stringify(METIN)) + ');</script>\n';

  // Son </body> konumu. (toLowerCase() kullanma: 'İ' gibi harfler uzunlugu degistirip konumu kaydirir.)
  function sonBody(m) {
    var re = /<\/body\s*>/gi, x, i = -1;
    while ((x = re.exec(m))) i = x.index;
    return i;
  }

  // sw.js, sayfa cevabini kullaniciya vermeden once buradan gecirir:
  //   self.siteNotuEkle(istek, cevap)  ->  notu eklenmis cevap (HTML sayfasi degilse aynisi)
  self.siteNotuEkle = async function (r, res) {
    try {
      if (!res || r.mode !== 'navigate' || r.method !== 'GET') return res;
      var tur = res.headers.get('content-type') || '';
      if (res.status !== 200 || tur.toLowerCase().indexOf('text/html') === -1) return res;
      var metin = await res.clone().text();   // hata olursa asıl cevap bozulmasın
      var bas = metin.indexOf('<style id="boot-css">');   // açılış ekranı olan sayfalar
      if (bas !== -1 && metin.indexOf('id="eko-yuk"') === -1)
        metin = metin.slice(0, bas) + '<script id="eko-yuk">(' + sayfaYukleniyor.toString().replace(/<\/script/gi, '<\\/script') + ')();</script>' + metin.slice(bas);
      if (metin.indexOf('site-notu-js') === -1) {
        var i = sonBody(metin);
        metin = i === -1 ? metin + '\n' + ETIKET : metin.slice(0, i) + ETIKET + metin.slice(i);
      }
      var h = new Headers(res.headers);
      h.delete('content-length');             // govde degisti
      h.delete('content-encoding');           // fetch govdeyi zaten acti
      return new Response(metin, { status: res.status, statusText: res.statusText, headers: h });
    } catch (err) { return res; }
  };
})();
