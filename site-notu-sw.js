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

/* ---- Sayfa açılırken görünen ekran: her sayfaya özel çizim, ad ve kısa cümle ----
   Hareketler yalnızca transform/opacity ile yapılır: tarayıcı sayfayı işlerken de akmaya devam eder. */
function sayfaYukleniyor() {
  if (window !== window.top) return;
  try { if (localStorage.getItem('eko_hafif') === '1') return; } catch (e) {}   // hafif görünümde açılış ekranı yok
  var p = location.pathname, h = location.hash, A = '#d6bc84', M = '#4d9bff', Y = '#3ecf8e', Z = '#08121f';
  function svg(ic) { return '<svg viewBox="0 0 160 120" width="160" height="120" fill="none" stroke="' + A + '" stroke-width="4" stroke-linecap="round" stroke-linejoin="round">' + ic + '</svg>'; }
  function kutu(stil, ic) { return '<i style="position:absolute;display:block;' + stil + '">' + (ic || '') + '</i>'; }
  function tam(ic, stil) { return kutu('left:0;top:0;width:160px;height:120px;' + (stil || ''), svg(ic)); }
  function cubuklar() {
    return [34, 52, 44, 70, 92].map(function (b, i) {
      return kutu('left:' + (27 + i * 23) + 'px;bottom:8px;width:15px;height:' + b + 'px;border-radius:4px;background:' + (i === 4 ? Y : A) +
        ';transform-origin:bottom;animation:ekoBoy 1.1s ease-in-out ' + (i * 0.12) + 's infinite');
    }).join('');
  }
  var CIZIM = {
    ana: ['Eko-Log', 'Ekonomi ve Diyalog Topluluğu', cubuklar()],
    parite: ['Pariteler', 'Güncel kurlar alınıyor',
      kutu('left:0;top:0;width:160px;height:120px;overflow:hidden',
        tam('<path d="M22 104L48 78L68 90L96 48L114 60L138 22" stroke="' + Y + '" stroke-width="5"/><circle cx="138" cy="22" r="6" fill="' + Y + '" stroke="none"/>') +
        kutu('left:12px;top:0;width:150px;height:112px;background:' + Z + ';animation:ekoAc 1.5s ease-in-out infinite')) +
      tam('<path d="M14 12V110H150" stroke="#2c4266" stroke-width="3"/>')],
    sozluk: ['Ekonomi Sözlüğü', 'Sayfalar çevriliyor',
      tam('<path d="M80 30C60 16 36 16 20 24V96C36 88 60 88 80 100C100 88 124 88 140 96V24C124 16 100 16 80 30V100"/>') +
      kutu('left:80px;top:24px;width:52px;height:70px;border:3px solid ' + A + ';border-left:0;border-radius:0 10px 10px 0;box-sizing:border-box;background:rgba(214,188,132,.3);transform-origin:left center;animation:ekoCevir 1.1s ease-in-out infinite')],
    sim: ['Simülasyon Merkezi', 'Karar masası hazırlanıyor',
      [[28, A], [60, M], [92, Y]].map(function (s, i) {
        return kutu('left:18px;top:' + (s[0] - 2) + 'px;width:124px;height:5px;border-radius:3px;background:#2c4266') +
          kutu('left:22px;top:' + (s[0] - 10) + 'px;width:20px;height:20px;border-radius:50%;background:' + s[1] +
            ';animation:ekoKay ' + (0.9 + i * 0.2) + 's ease-in-out infinite alternate');
      }).join('')],
    uye: ['Üye Alanı', 'Hesabın açılıyor',
      tam('<circle cx="80" cy="46" r="17" fill="' + A + '" stroke="none"/><path d="M50 96C50 66 110 66 110 96Z" fill="' + A + '" stroke="none"/>') +
      kutu('left:22px;top:2px;width:116px;height:116px;border-radius:50%;box-sizing:border-box;border:4px solid transparent;border-top-color:' + M + ';border-right-color:' + M + ';animation:ekoDon 1s linear infinite')],
    meslek: ['Meslekler', 'Kariyer dosyaları açılıyor',
      tam('<path d="M58 40V28H102V40"/><rect x="26" y="40" width="108" height="66" rx="10"/><path d="M26 68H134"/><rect x="70" y="60" width="20" height="17" rx="3" fill="' + A + '"/>', 'animation:ekoZipla 1s ease-in-out infinite')],
    il: ['Kalkınma', 'İl verileri yükleniyor',
      kutu('left:52px;top:106px;width:56px;height:10px;border-radius:50%;background:#000;animation:ekoGolge 1s ease-in-out infinite') +
      tam('<path d="M80 108C58 80 48 66 48 50a32 32 0 0 1 64 0C112 66 102 80 80 108Z" fill="' + A + '" stroke="none"/><circle cx="80" cy="50" r="12" fill="' + Z + '" stroke="none"/>', 'animation:ekoZipla 1s ease-in-out infinite')],
    yayin: ['Gazete ve Dergi', 'Baskı hazırlanıyor',
      tam('<rect x="30" y="10" width="100" height="100" rx="6"/><path d="M44 30H116" stroke-width="8"/>') +
      [50, 66, 82, 96].map(function (y, i) {
        return kutu('left:44px;top:' + (y - 2) + 'px;width:72px;height:4px;border-radius:2px;background:#8fa6cc;transform-origin:left;animation:ekoYaz 1.4s ease-out ' + (i * 0.16) + 's infinite backwards');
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
  var s = document.createElement('style');
  s.textContent = 'html.boot::after{display:none!important}' +
    '#eko-yukle{transition:opacity .3s;display:flex;visibility:visible!important;position:fixed;inset:0;z-index:2147483646;flex-direction:column;align-items:center;justify-content:center;background:' + Z + ';text-align:center}' +
    '#eko-yukle i{will-change:transform}' +
    '@keyframes ekoBoy{0%,100%{transform:scaleY(.35)}50%{transform:scaleY(1)}}' +
    '@keyframes ekoAc{0%{transform:translateX(0)}65%,100%{transform:translateX(150px)}}' +
    '@keyframes ekoCevir{0%{transform:perspective(300px) rotateY(0)}100%{transform:perspective(300px) rotateY(-180deg)}}' +
    '@keyframes ekoKay{from{transform:translateX(0)}to{transform:translateX(96px)}}' +
    '@keyframes ekoDon{to{transform:rotate(360deg)}}' +
    '@keyframes ekoZipla{0%,100%{transform:translateY(0)}50%{transform:translateY(-12px)}}' +
    '@keyframes ekoGolge{0%,100%{transform:scale(1);opacity:.6}50%{transform:scale(.55);opacity:.3}}' +
    '@keyframes ekoYaz{0%{transform:scaleX(0)}60%,100%{transform:scaleX(1)}}';
  document.head.appendChild(s);
  var d = document.createElement('div');
  d.id = 'eko-yukle';
  d.setAttribute('aria-hidden', 'true');
  d.innerHTML = '<div style="position:relative;width:160px;height:120px">' + c[2] + '</div>' +
    '<div style="margin-top:22px;font:700 27px Georgia,serif;color:' + A + '">' + c[0] + '</div>' +
    '<div style="margin-top:8px;font:14px system-ui,sans-serif;color:#8fa6cc">' + c[1] + '</div>';
  document.documentElement.appendChild(d);

  // En az bir tur animasyon gösterilir; sayfa tam yüklenip sakinleşmeden de kapanmaz (en çok 7 sn).
  var EN_AZ = 1600, basla = Date.now(), kapaniyor = false;
  requestAnimationFrame(function () { basla = Date.now(); });   // süre ilk görünmeden sayılır
  function kapat() {
    if (kapaniyor) return;
    kapaniyor = true;
    setTimeout(function () {
      d.style.opacity = '0';
      d.style.pointerEvents = 'none';
      setTimeout(function () { d.remove(); }, 350);
    }, Math.max(0, EN_AZ - (Date.now() - basla)));
  }
  function sakinlesince() { requestAnimationFrame(function () { setTimeout(kapat, 250); }); }
  if (document.readyState === 'complete') sakinlesince(); else window.addEventListener('load', sakinlesince);
  document.addEventListener('DOMContentLoaded', function () { setTimeout(kapat, 3000); });
  setTimeout(kapat, 7000);
}

/* ---- Alt bilgideki araçlar: "Düzeltme öner" ve "Hafif görünüm" ---- */
function sayfaAraclari() {
  if (window !== window.top) return;
  var D = document, ALICI = 'ekologtopluluk0@gmail.com';
  function acik() { try { return localStorage.getItem('eko_hafif') === '1'; } catch (e) { return false; } }
  var st = D.createElement('style');
  st.textContent =
    'html.eko-hafif *,html.eko-hafif *::before,html.eko-hafif *::after{animation-duration:.001s!important;animation-delay:0s!important;animation-iteration-count:1!important;' +
    'transition-duration:0s!important;scroll-behavior:auto!important;backdrop-filter:none!important;-webkit-backdrop-filter:none!important}' +
    'html.eko-hafif video{display:none!important}' +
    '#eko-arac{display:flex;flex-wrap:wrap;gap:10px;justify-content:flex-start;padding:14px 92px 86px 22px;position:relative;z-index:2}' +
    '#eko-arac button{background:transparent;color:inherit;border:1px solid currentColor;border-radius:999px;padding:8px 14px;font:600 13px system-ui,sans-serif;cursor:pointer;opacity:.85}' +
    '#eko-oneri{position:fixed;inset:0;z-index:2147483000;background:rgba(4,9,18,.75);display:flex;align-items:center;justify-content:center;padding:16px}' +
    '#eko-oneri .k{width:100%;max-width:440px;background:#0e1c33;color:#f3f1ea;border:1px solid #2a4168;border-radius:16px;padding:18px;font:15px/1.5 system-ui,sans-serif;text-align:left}' +
    '#eko-oneri textarea{width:100%;box-sizing:border-box;min-height:110px;margin:10px 0;border-radius:10px;border:1px solid #2e4770;background:#08121f;color:#fff;padding:10px;font:inherit}' +
    '#eko-oneri .d{display:flex;flex-wrap:wrap;gap:8px}#eko-oneri button{border:1px solid #2e4770;border-radius:10px;padding:10px 14px;font:700 14px system-ui,sans-serif;background:transparent;color:#f3f1ea;cursor:pointer}' +
    '#eko-oneri button.a{background:#d6bc84;border-color:#d6bc84;color:#14100a}';
  D.head.appendChild(st);
  D.documentElement.classList.toggle('eko-hafif', acik());

  function el(t, ozellik, cocuklar) {
    var e = D.createElement(t);
    for (var k in ozellik) e[k] = ozellik[k];
    (cocuklar || []).forEach(function (c) { e.appendChild(c); });
    return e;
  }
  function oneri() {
    var alan = el('textarea', { placeholder: 'Neresi yanlış ya da eksik? Doğrusunu biliyorsan kaynağıyla yaz.' });
    var bilgi = el('p', { textContent: '' });
    function metin() { return alan.value.trim() + '\n\nSayfa: ' + D.title + '\n' + location.href; }
    function bos() { if (alan.value.trim()) return false; bilgi.textContent = 'Önce önerini yaz.'; alan.focus(); return true; }
    var kutu = el('div', { id: 'eko-oneri' });
    var gonder = el('button', { type: 'button', className: 'a', textContent: 'E-posta ile gönder', onclick: function () {
      if (bos()) return;
      bilgi.textContent = 'E-posta uygulaman açılıyor. Açılmazsa "Kopyala" ile ' + ALICI + ' adresine gönder.';
      location.href = 'mailto:' + ALICI + '?subject=' + encodeURIComponent('Eko-Log düzeltme önerisi') + '&body=' + encodeURIComponent(metin());
    } });
    var kopyala = el('button', { type: 'button', textContent: 'Kopyala', onclick: function () {
      if (bos()) return;
      var tamam = function () { bilgi.textContent = 'Kopyalandı. ' + ALICI + ' adresine yapıştırıp gönder.'; };
      var elle = function () { alan.value = metin(); alan.select(); try { D.execCommand('copy'); tamam(); } catch (e) { bilgi.textContent = 'Metni seçip kopyala.'; } };
      if (navigator.clipboard) navigator.clipboard.writeText(metin()).then(tamam, elle); else elle();
    } });
    var kapat = el('button', { type: 'button', textContent: 'Kapat', onclick: function () { kutu.remove(); } });
    kutu.appendChild(el('div', { className: 'k' }, [el('b', { textContent: 'Düzeltme öner' }), alan, el('div', { className: 'd' }, [gonder, kopyala, kapat]), bilgi]));
    kutu.onclick = function (e) { if (e.target === kutu) kutu.remove(); };
    D.body.appendChild(kutu);
    alan.oninput = function () { bilgi.textContent = ''; };
    alan.focus();
  }
  function ekle() {
    if (D.getElementById('eko-arac')) return;
    var f = D.querySelectorAll('footer');
    if (!f.length) return;
    var hafif = el('button', { type: 'button' });
    function yaz() { hafif.textContent = acik() ? 'Normal görünüme dön' : 'Hafif görünüm'; hafif.setAttribute('aria-pressed', String(acik())); }
    hafif.onclick = function () {
      try { localStorage.setItem('eko_hafif', acik() ? '0' : '1'); } catch (e) {}
      D.documentElement.classList.toggle('eko-hafif', acik());
      yaz();
    };
    yaz();
    f[f.length - 1].appendChild(el('div', { id: 'eko-arac' }, [el('button', { type: 'button', textContent: 'Düzeltme öner', onclick: oneri }), hafif]));
  }
  // Kilit ekranında, sayfanın içinde ne olduğunu da göster.
  var IC = [
    [/iibf-laboratuvar/i, 'İİBF Laboratuvarı: işletme, iktisat, ekonometri, maliye, kamu yönetimi ve uluslararası bölümleri için uygulamalı araçlar.'],
    [/a-grubu/i, 'A Grubu Makam Simülasyonu: 12 meslek, 24 ay; bir makamı bütçesi ve kadrosuyla yönetirsin.'],
    [/mevzuat/i, 'Mevzuat: idari yargı ve kamu hukuku kanun metinleri, dipnotlarıyla.']
  ].filter(function (x) { return x[0].test(location.pathname); })[0];
  if (IC) {
    var izle = new MutationObserver(function () {
      var baslik = D.querySelector('#pwl-ov h2, .lb-card h3');
      if (!baslik || D.getElementById('eko-onizleme')) return;
      baslik.parentNode.insertBefore(el('p', { id: 'eko-onizleme', textContent: IC[1] }), baslik.nextSibling);
    });
    izle.observe(D.documentElement, { childList: true, subtree: true });
  }
  ekle();
  window.addEventListener('load', function () { ekle(); setTimeout(ekle, 1500); });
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
      // Açılış ekranı her sayfaya, <head> başına (yönetim paneli hariç).
      var bas = /<meta[^>]+charset[^>]*>/i.exec(metin) || /<head[^>]*>/i.exec(metin);
      if (bas && r.url.indexOf('yonetim-') === -1 && metin.indexOf('id="eko-yuk"') === -1) {
        var n = bas.index + bas[0].length;
        metin = metin.slice(0, n) + '<script id="eko-yuk">(' + sayfaYukleniyor.toString().replace(/<\/script/gi, '<\\/script') + ')();</script>' + metin.slice(n);
      }
      if (metin.indexOf('site-notu-js') === -1) {
        var i = sonBody(metin);
        metin = i === -1 ? metin + '\n' + ETIKET : metin.slice(0, i) + ETIKET + metin.slice(i);
      }
      if (r.url.indexOf('yonetim-') === -1 && metin.indexOf('id="eko-arac-js"') === -1) {
        var son = sonBody(metin);
        var arac = '<script id="eko-arac-js">(' + sayfaAraclari.toString().replace(/<\/script/gi, '<\\/script') + ')();</script>\n';
        metin = son === -1 ? metin + arac : metin.slice(0, son) + arac + metin.slice(son);
      }
      var h = new Headers(res.headers);
      h.delete('content-length');             // govde degisti
      h.delete('content-encoding');           // fetch govdeyi zaten acti
      return new Response(metin, { status: res.status, statusText: res.statusText, headers: h });
    } catch (err) { return res; }
  };
})();
