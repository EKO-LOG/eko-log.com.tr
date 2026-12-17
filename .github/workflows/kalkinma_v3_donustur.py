#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Eko-Log Kalkınma sayfaları (il-*.html + kalkinma/index.html) için tasarım güncelleme betiği.

Ne yapar (her dosyada):
  1. Index'in yeni tasarım katmanlarını (boot, navy-gold, eko-v3, v3-alt, ubi, fix3 + Source Serif 4)
     referans index.html'den alıp sayfaya uygular; eski brand-txt-css kalıbını kaldırır.
  2. Üst çubuğa arama ikonu ve akan şerit (USD/EUR + duyurular) ekler, Eko Can butonunu ekler.
  3. Başlangıç temasını koyu yapar (kayıt yoksa açık mod asla otomatik seçilmez).
  4. Çekmece menüden "Görünüm" (Koyu/Açık) alanını kaldırır; "Katıl" menünün en altında düz satır olur.
  5. Menüyü standart menüyle eşitler (Topluluk / Gündem / Eko Can ...).
  6. Banner (body > .aurora.banner) ve sekme çubuğunu (.secnav) yeni başlık yüksekliğine uyarlar.

Güvenli: tekrar çalıştırılabilir (zaten dönüştürülmüş dosyayı atlar), her dosya sonunda doğrulanır,
doğrulama başarısızsa o dosyaya yazmaz.

Kullanım:
  python3 kalkinma_v3_donustur.py KLASÖR                       # KLASÖR içindeki il-*.html ve index.html yerinde güncellenir
  python3 kalkinma_v3_donustur.py KLASÖR --out CIKTI_KLASORU    # orijinallere dokunmadan başka klasöre yazar
  python3 kalkinma_v3_donustur.py KLASÖR --dry-run              # yazmadan ne olacağını gösterir
  python3 kalkinma_v3_donustur.py KLASÖR --ref ../index.html    # referans ana sayfa (varsayılan: KLASÖR/../index.html)
  python3 kalkinma_v3_donustur.py KLASÖR --pattern "il-*.html"  # sadece belirli dosyalar
  python3 kalkinma_v3_donustur.py KLASÖR --force                # eski/yarım dönüştürülmüş sayfaları temizleyip baştan uygular
"""
import argparse, glob, os, re, sys

# --------------------------------------------------------------------------- sabitler
MARK = 'id="eko-v3"'          # (eski) kısmi işaret
FULL_MARKS = ('id="v3tk"', 'id="dm-hide-css"', 'id="kalkinma-v3-bridge"', 'id="eko-v3-js"')  # tam dönüşüm işaretleri

NAV = ('<nav aria-label="Ana menü">'
       '<a href="../simulasyon-merkezi.html">Simülasyon Merkezi</a>'
       '<a href="../index.html#/meslekler">Meslekler</a>'
       '<a href="../ansiklopedi.html#/ansiklopedi">İktisadi Ansiklopedi</a>'
       '<a href="../index.html#/piyasa">Veri ve Pariteler</a>'
       '<a href="index.html" class="on">Kalkınma</a>'
       '<a href="../index.html#/yayin">Gazete ve Dergi</a>'
       '<a href="../index.html#/etkinlik">Topluluk</a>'
       '<a href="../gundem.html">Gündem</a>'
       '<a href="../eko-bot.html">Eko Can</a>'
       '<a href="../index.html#/katil">Katıl</a></nav>')

SEARCH = ('<a class="v3-search" id="v3-search" href="../ansiklopedi.html#/sozluk" aria-label="Ara">'
          '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="11" r="7" fill="none" stroke="currentColor" stroke-width="1.8"/>'
          '<path d="M16.5 16.5L21 21" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg></a>')

_GRP = ('<span>Eko-Log · Kalkınma</span>'
        '<span data-m="usd" hidden>USD <b data-v="usd">—</b></span>'
        '<span data-m="eur" hidden>EUR <b data-v="eur">—</b></span>'
        '<span class="ann" data-ann hidden></span>')
TICKER = ('<div class="v3-tkr" id="v3tk" role="marquee" aria-label="Piyasa ve duyurular">'
          '<div class="v3-tkm">' + _GRP * 8 + '</div></div>')

FAB = ('<a class="v3-fab" href="../eko-bot.html" aria-label="Eko Can ile sohbet"><svg viewBox="0 0 32 32" aria-hidden="true">'
       '<path d="M16 3v4" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><circle cx="16" cy="3" r="1.6" fill="currentColor"/>'
       '<rect x="5" y="8" width="22" height="16" rx="7" fill="none" stroke="currentColor" stroke-width="2"/>'
       '<circle cx="12" cy="15" r="1.8" fill="currentColor"/><circle cx="20" cy="15" r="1.8" fill="currentColor"/>'
       '<path d="M12.5 19.5c2 1.6 5 1.6 7 0" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>'
       '<path d="M3 14v4M29 14v4" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg><span>Eko Can</span></a>')

TICK_JS = r'''<script id="eko-v3-js">
(function(){
  var tk=document.getElementById('v3tk');if(!tk)return;
  function tx(e){return e?(e.textContent||'').trim():''}
  function fmt(n){try{return n.toLocaleString('tr-TR',{minimumFractionDigits:2,maximumFractionDigits:2})}catch(e){return n.toFixed(2).replace('.',',')}}
  function show(k,v){[].forEach.call(tk.querySelectorAll('[data-v="'+k+'"]'),function(b){b.textContent=v||'—';var s=b.parentNode;if(s)s.hidden=!v})}
  function put(d){if(!d)return;show('usd',d.usd?fmt(d.usd):'');show('eur',d.eur?fmt(d.eur):'')}
  var KEY='eko_tk_kur',TTL=36e5,c=null;
  try{c=JSON.parse(localStorage.getItem(KEY)||'null')}catch(e){}
  if(c&&c.d)put(c.d);
  function done(d){put(d);try{localStorage.setItem(KEY,JSON.stringify({t:Date.now(),d:d}))}catch(e){}}
  function jget(u){return fetch(u,{cache:'no-store'}).then(function(r){if(!r.ok)throw 0;return r.json()})}
  if(!c||!c.t||Date.now()-c.t>TTL){
    jget('https://open.er-api.com/v6/latest/USD').then(function(j){
      var r=j&&j.rates;if(!r||!r.TRY)throw 0;done({usd:r.TRY,eur:r.EUR?r.TRY/r.EUR:0})
    }).catch(function(){
      jget('https://api.frankfurter.dev/v1/latest?base=USD').then(function(j){
        var r=j&&j.rates;if(!r||!r.TRY)return;done({usd:r.TRY,eur:r.EUR?r.TRY/r.EUR:0})
      }).catch(function(){})
    })
  }
  function ann(){
    var a=document.getElementById('ann'),items=[];
    if(a){[].forEach.call(a.querySelectorAll('span>b:not(.annclone)>b'),function(b){var t=tx(b);if(t)items.push(t)})}
    var txt=items.join('  \u2022  ');
    [].forEach.call(tk.querySelectorAll('[data-ann]'),function(e){if(txt){if(e.textContent!==txt)e.textContent=txt;e.hidden=false}else e.hidden=true});
  }
  ann();
  var an=document.getElementById('ann');if(an)new MutationObserver(ann).observe(an,{childList:true,subtree:true,characterData:true});
  setInterval(ann,4000);
  var a=document.getElementById('v3-search');
  if(a)a.addEventListener('click',function(e){var s=document.getElementById('sbtn');if(s){e.preventDefault();s.click()}});
})();
</script>'''

BRIDGE = '''<style id="kalkinma-v3-bridge">
/* Kalkınma sayfaları: yeni (daha yüksek) üst çubuğa uyum */
html{scroll-padding-top:calc(var(--v3-off) + 60px)}
html body .secnav,html body.hasann .secnav{top:calc(var(--v3-off) + 8px)!important}
@media (min-width:1000px){html body header nav a[href="index.html"]{display:none!important}}
footer .wrap{align-items:flex-start}footer p{margin:0}footer a{color:inherit;text-decoration:none}footer a:hover{text-decoration:underline}
</style>'''

DM_CSS = '''<style id="dm-hide-css">
/* Çekmece menü: Görünüm (Koyu/Açık) alanı kaldırıldı; Katıl en altta düz bir satır */
html body .dm-panel .dm-foot,html body .dm-panel .dm-ft,html body .dm-panel [class*="theme"]{display:none!important}
html body .dm-list li:has(a[href$="#/katil"]){padding:0;border-bottom:1px solid rgba(214,188,132,.14)}
html body .dm-list a[href$="#/katil"]{background:none;color:#eaf2ee;border-radius:0;min-height:60px;justify-content:space-between;font:600 21px/1.25 var(--v3-serif);padding:12px 24px}
html body .dm-list a[href$="#/katil"] svg{display:inline-block}
html body .dm-list a[href$="#/katil"]::after{content:none}
html body .dm-list{padding-bottom:calc(24px + env(safe-area-inset-bottom,0px))}
</style>'''

DARK_OLD = "if(t==='dark'||t==='light')r.setAttribute('data-theme',t);"
DARK_NEW = "r.setAttribute('data-theme',t==='light'?'light':'dark');"
DARK_INIT = ('<script>(function(){try{var r=document.documentElement,t=localStorage.getItem("eko-tema");'
             'r.setAttribute("data-theme",t==="light"?"light":"dark")}catch(e){document.documentElement.setAttribute("data-theme","dark")}})();</script>')


# --------------------------------------------------------------------------- yardımcılar
def find_block(s, tag, id_):
    return re.search(r'<%s id="%s"[^>]*>.*?</%s>' % (tag, re.escape(id_), tag), s, re.S)


def load_reference(path):
    """Tasarım katmanlarını referans index.html'den okur."""
    r = open(path, encoding='utf-8-sig').read()
    ref = {}
    for id_ in ('eko-v3', 'v3-alt', 'ubi', 'fix3', 'navy-gold', 'boot-css'):
        m = find_block(r, 'style', id_)
        if not m:
            sys.exit('HATA: referans dosyada <style id="%s"> yok: %s' % (id_, path))
        ref[id_] = m.group(0)
    m = re.search(r'<link rel="stylesheet" href="https://fonts\.googleapis\.com/css2\?family=Source\+Serif[^>]*>', r)
    if not m:
        sys.exit('HATA: referans dosyada Source Serif 4 font bağlantısı yok')
    ref['font'] = m.group(0)
    # html.boot scripti: ilk <script>
    m = re.search(r'<script>\(function\(r\)\{r\.classList\.add\("boot"\).*?</script>', r, re.S)
    if not m:
        sys.exit('HATA: referans dosyada boot scripti yok')
    ref['boot-js'] = m.group(0)
    return ref


def adapt_v3(css):
    """eko-v3 CSS'ini kalkınma sayfalarına uyarlar:
       - index'e özgü href seçicilerini ('#/katil' vb.) '$=' ile her dizinde çalışır hale getirir,
       - '.page > .aurora.banner' kurallarını 'body > .aurora.banner' için de çoğaltır."""
    css = re.sub(r'\[href="(?:ansiklopedi\.html)?#/([a-z0-9-]+)"\]', r'[href$="#/\1"]', css)
    css = re.sub(r'\[href="(simulasyon-merkezi|gundem|eko-bot)\.html"\]', r'[href$="\1.html"]', css)
    if 'html body>.aurora.banner' in css:
        return css, 1   # referans zaten uyarlanmış
    KEY = ' main .page:not(#p-home)>.aurora.banner'
    count = [0]

    def dup(m):
        sel, body = m.group(1), m.group(2)
        if KEY not in sel:
            return m.group(0)
        parts = sel.split(',')
        extra = [p.replace(KEY, '>.aurora.banner') for p in parts if KEY in p]
        count[0] += len(extra)
        return ','.join(parts + extra) + '{' + body + '}'

    css = re.sub(r'([^{}]+)\{([^{}]*)\}', dup, css)
    return css, count[0]


def is_full(s):
    return all(m in s for m in FULL_MARKS)


def strip_v3(s):
    """Daha önce (eski sürümle / yarım) eklenmiş v3 katmanlarını temizler, böylece baştan uygulanabilir."""
    for tag, id_ in (('style', 'eko-v3'), ('style', 'v3-alt'), ('style', 'ubi'), ('style', 'fix3'),
                     ('style', 'kalkinma-v3-bridge'), ('style', 'dm-hide-css'), ('script', 'eko-v3-js'),
                     ('style', 'boot-css')):
        s = re.sub(r'<%s id="%s"[^>]*>.*?</%s>' % (tag, re.escape(id_), tag), '', s, flags=re.S)
    s = re.sub(r'<script>\(function\(r\)\{r\.classList\.add\("boot"\).*?</script>', '', s, count=1, flags=re.S)
    s = re.sub(r'<a class="v3-search".*?</svg></a>', '', s, flags=re.S)
    s = re.sub(r'<div class="v3-tkr?"[^>]*id="v3tk".*?</div></div>', '', s, flags=re.S)
    s = re.sub(r'<a class="v3-fab".*?</span></a>\n?', '', s, flags=re.S)
    s = re.sub(r'<link rel="stylesheet" href="https://fonts\.googleapis\.com/css2\?family=Source\+Serif[^>]*>\n?', '', s)
    return s


def is_balanced(s):
    return (len(re.findall(r'<style\b', s)) == len(re.findall(r'</style>', s)) and
            len(re.findall(r'<script\b', s)) == len(re.findall(r'</script>', s)) and
            len(re.findall(r'<header\b', s)) == 1 and s.count('</header>') == 1)


# --------------------------------------------------------------------------- dönüşüm
def convert(s, ref, v3_css):
    log = []

    # 1) head: boot + koyu varsayılan tema
    m = re.search(r'<head[^>]*>', s)
    if not m:
        raise ValueError('<head> bulunamadı')
    s = s[:m.end()] + ref['boot-css'] + ref['boot-js'] + s[m.end():]
    log.append('boot')
    if DARK_OLD in s:
        s = s.replace(DARK_OLD, DARK_NEW, 1)
    elif DARK_NEW not in s:
        s = s.replace('<meta charset="utf-8">', '<meta charset="utf-8">' + DARK_INIT, 1)
    log.append('koyu varsayılan')

    # 2) eski blokları kaldır / yenile
    m = find_block(s, 'style', 'brand-txt-css')
    if m:
        s = s[:m.start()] + s[m.end():]
        log.append('brand-txt-css kaldırıldı')
    m = find_block(s, 'style', 'navy-gold')
    if m:
        s = s[:m.start()] + ref['navy-gold'] + s[m.end():]
        log.append('navy-gold yenilendi')
    else:
        log.append('UYARI: navy-gold bulunamadı')

    # 3) header: menü + arama + şerit
    hm = re.search(r'<header\b[^>]*>', s)
    h0, h1 = (hm.start() if hm else -1), s.find('</header>')
    if h0 < 0 or h1 < 0:
        raise ValueError('<header> bulunamadı')
    hdr = s[h0:h1]
    if re.search(r'<nav\b[^>]*>.*?</nav>', hdr, re.S):
        hdr = re.sub(r'<nav\b[^>]*>.*?</nav>', lambda _m: NAV, hdr, count=1, flags=re.S)
        log.append('menü standartlaştı')
    k = hdr.rfind('</div>')
    if k < 0:
        raise ValueError('header içinde .bar kapanışı bulunamadı')
    hdr = hdr[:k] + SEARCH + '\n</div>' + TICKER
    s = s[:h0] + hdr + s[h1:]
    log.append('arama + akan şerit')

    # 4) Eko Can butonu (footer sonrası, yoksa </body> öncesi)
    fe = s.find('</footer>')
    if fe >= 0:
        fe += len('</footer>')
        s = s[:fe] + '\n' + FAB + s[fe:]
    else:
        s = s.replace('</body>', FAB + '\n</body>', 1)
    log.append('Eko Can butonu')

    # 5) gövde sonuna tasarım katmanları
    tail = (ref['font'] + '\n' + v3_css + TICK_JS + ref['v3-alt'] + ref['ubi'] + ref['fix3'] + BRIDGE + DM_CSS)
    mm = re.search(r'</body>\s*</html>\s*$', s)
    if not mm:
        raise ValueError('dosya sonunda </body></html> bulunamadı')
    s = s[:mm.start()] + tail + '\n' + s[mm.start():]
    log.append('eko-v3 + v3-alt + ubi + fix3')
    return s, log


def main():
    ap = argparse.ArgumentParser(description='Kalkınma sayfalarına yeni Eko-Log tasarımını uygular.')
    ap.add_argument('klasor', help='il-*.html dosyalarının bulunduğu klasör (ör. kalkinma)')
    ap.add_argument('--ref', help='referans ana sayfa (varsayılan: KLASÖR/../index.html)')
    ap.add_argument('--out', help='çıktı klasörü (varsayılan: dosyaları yerinde günceller)')
    ap.add_argument('--pattern', action='append', help='dosya deseni (birden fazla verilebilir). Varsayılan: il-*.html ve index.html')
    ap.add_argument('--force', action='store_true', help='dönüştürülmüş görünen sayfaları da temizleyip yeniden uygula')
    ap.add_argument('--dry-run', action='store_true', help='dosyaya yazmadan raporla')
    a = ap.parse_args()

    cands = [a.ref] if a.ref else [os.path.join(a.klasor, '..', 'index.html'), 'index.html', os.path.join(a.klasor, 'index.html')]
    ref_path = next((c for c in cands if c and os.path.isfile(c)), None)
    if not ref_path:
        sys.exit('HATA: referans index.html bulunamadı. Denenen: %s  (--ref ile belirt)' % ', '.join(c for c in cands if c))
    print('Referans:', os.path.abspath(ref_path))
    ref = load_reference(ref_path)
    v3_css, n_dup = adapt_v3(ref['eko-v3'])
    if n_dup == 0:
        print('UYARI: banner kuralları çoğaltılamadı (eko-v3 yapısı değişmiş olabilir)')

    pats = a.pattern or ['il-*.html', 'index.html']
    files = sorted({f for p in pats for f in glob.glob(os.path.join(a.klasor, p))})
    if not files:
        sys.exit('HATA: %s içinde eşleşen dosya yok' % a.klasor)
    if a.out and not a.dry_run:
        os.makedirs(a.out, exist_ok=True)

    ok = skip = fail = 0
    for f in files:
        name = os.path.basename(f)
        try:
            s = open(f, encoding='utf-8-sig').read()
            if os.path.abspath(f) == os.path.abspath(ref_path):
                print('ATLANDI  %-28s (referans dosyanın kendisi)' % name); skip += 1; continue
            if is_full(s) and not a.force:
                print('ATLANDI  %-28s (zaten tam dönüştürülmüş; zorlamak için --force)' % name); skip += 1; continue
            if MARK in s or is_full(s) or a.force:
                s = strip_v3(s)   # eski/yarım katmanları temizle, baştan uygula
            if not is_balanced(s):
                raise ValueError('kaynak dosyada etiketler dengesiz (style/script/header sayıları tutmuyor)')
            out, log = convert(s, ref, v3_css)
            if not is_balanced(out) or MARK not in out or 'dm-hide-css' not in out:
                raise ValueError('doğrulama başarısız')
            dest = os.path.join(a.out, name) if a.out else f
            if not a.dry_run:
                with open(dest, 'w', encoding='utf-8') as fh:
                    fh.write(out)
            print('TAMAM    %-28s %s' % (name, ', '.join(l for l in log if not l.startswith('UYARI')))
                  + ''.join('\n         ' + l for l in log if l.startswith('UYARI')))
            ok += 1
        except Exception as e:
            print('HATA     %-28s %s' % (name, e)); fail += 1
    print('\nÖzet: %d dönüştürüldü, %d atlandı, %d hata (%d dosya)%s' %
          (ok, skip, fail, len(files), '  [dry-run: yazılmadı]' if a.dry_run else ''))
    sys.exit(1 if fail else 0)


if __name__ == '__main__':
    main()
