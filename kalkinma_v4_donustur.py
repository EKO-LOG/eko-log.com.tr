#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Eko-Log Kalkınma sayfaları (il-*.html) için tasarım eşitleme betiği  —  v4

v3'ten farkı (neden v3 "uygulamıyordu"):
  v3 yalnızca eko-v3 / v3-alt / ubi / fix3 / navy-gold bloklarını yeniliyordu. Çekmece menü
  (drawer-menu-css/js, drawer-sub-css), bar-off, navy-gold-all, navy-gold-light, premium-feel,
  theme-extra, ann-css/ann-js bloklarına HİÇ dokunmuyordu; eski il sayfalarında bunlar eski
  kaldığı için sayfa yeni tasarımda görünmüyordu (menü etiketleri bile eski kalıyordu).
  Ayrıca referansı varsayılan olarak ../index.html (ana site) alıyor, menü/şerit/buton gibi
  parçaları betiğin içine gömülü kopyadan yazıyordu.

v4 ne yapar:
  * Referans = kalkinma/index.html (varsayılan). Tüm ortak tasarım blokları id'ye göre
    referanstan okunur; sayfada varsa DEĞİŞTİRİLİR, yoksa referanstaki sıraya göre EKLENİR.
  * Üst menü (nav), arama ikonu, akan şerit, Eko Can butonu da referanstan alınır.
  * Sayfaya özgü içerik (il verisi, il-ortak.js, sayfanın kendi <style>/<script>'leri) dokunulmaz.
  * Tekrar çalıştırılabilir (idempotent). Sonuç doğrulanır; doğrulama başarısızsa yazmaz.

Kullanım:
  python3 kalkinma_v4_donustur.py KLASÖR                      # KLASÖR/index.html referans, il-*.html yerinde güncellenir
  python3 kalkinma_v4_donustur.py KLASÖR --out CIKTI          # orijinallere dokunmadan CIKTI'ya yazar
  python3 kalkinma_v4_donustur.py KLASÖR --dry-run            # yazmadan rapor
  python3 kalkinma_v4_donustur.py KLASÖR --ref yol/index.html # başka referans
  python3 kalkinma_v4_donustur.py KLASÖR --pattern "il-ad*.html"
"""
import argparse, glob, os, re, sys

# Referanstan id'ye göre eşitlenen bloklar — SIRA önemlidir (ekleme konumu buna göre bulunur)
SYNC = [
    ('style',  'boot-css'),
    ('style',  'drawer-menu-css'),
    ('style',  'drawer-sub-css'),
    ('style',  'bar-off'),
    ('style',  'ann-css'),
    ('style',  'navy-gold'),
    ('style',  'navy-gold-all'),
    ('style',  'navy-gold-light'),
    ('style',  'premium-feel'),
    ('style',  'theme-extra'),
    ('script', 'drawer-menu-js'),
    ('script', 'ann-js'),
    ('script', 'theme-toggle-js'),
    ('style',  'eko-v3'),
    ('script', 'eko-v3-js'),
    ('style',  'v3-alt'),
    ('style',  'ubi'),
    ('style',  'fix3'),
    ('style',  'kalkinma-v3-bridge'),
    ('style',  'dm-hide-css'),
    ('style',  'kalkinma-ust'),
    ('script', 'logo-menu'),
]
TAIL_IDS = {'eko-v3', 'eko-v3-js', 'v3-alt', 'ubi', 'fix3', 'kalkinma-v3-bridge', 'dm-hide-css', 'kalkinma-ust', 'logo-menu'}
FONT_RE = r'<link rel="stylesheet" href="https://fonts\.googleapis\.com/css2\?family=Source\+Serif[^>]*>'
BOOT_JS_RE = r'<script>\(function\(r\)\{r\.classList\.add\("boot"\).*?</script>'

# --------------------------------------------------------------------------- Simülasyon Merkezi üst çubuğu
# Referans menü (simulasyon-merkezi.html): akan şerit en üstte sabit, altında kutusuz yuvarlak logo + "Eko-Log",
# üç çizgi/menü bağlantıları yok (logoya dokunmak çekmece menüyü açar), büyüteç sağ altta, yeşil alan sayfayla kayar.
# Kalkınma sayfalarında başlık görseli `body > .aurora.banner` olduğu için seçiciler ona göre uyarlandı;
# başlığın kendi arka planı korunur (Simülasyon Merkezi'ne özgü Pexels fotoğrafı alınmaz).
UST_CSS = """<style id="kalkinma-ust">
/* Kalkınma: Simülasyon Merkezi ile aynı üst çubuk */
html:root body{--um-tk:38px}
@media(max-width:999px){html:root body{--um-tk:34px}}
html:root body header{position:absolute!important;display:block!important;top:0!important;left:0!important;right:0!important;padding:calc(var(--um-tk) + env(safe-area-inset-top,0px)) 0 50px!important;background:transparent!important;border:0!important;box-shadow:none!important;transform:none!important;filter:none!important;-webkit-backdrop-filter:none!important;backdrop-filter:none!important;z-index:40;pointer-events:none!important}
html:root body header::before,html:root body header::after{display:none!important;content:none!important}
html:root body header .v3-tkr{position:fixed!important;top:env(safe-area-inset-top,0px)!important;left:0;right:0;height:var(--um-tk);box-sizing:border-box;z-index:42;pointer-events:auto;background:rgba(5,22,19,.94)!important;border-top:0!important;border-bottom:1px solid rgba(214,188,132,.14)}
html:root body header .bar{position:fixed!important;top:calc(var(--um-tk) + env(safe-area-inset-top,0px) + 4px)!important;left:12px!important;right:auto!important;width:auto!important;max-width:none!important;height:42px!important;margin:0!important;padding:0!important;gap:8px!important;display:flex!important;align-items:center;background:none!important;border:0!important;box-shadow:none!important;pointer-events:none!important;z-index:41}
html:root body header .brand,html:root body header nav{display:none!important}
html:root body header .bar .mbtn{display:grid!important;place-items:center;order:0;width:38px!important;height:38px!important;margin:0!important;padding:0!important;pointer-events:auto!important}
html:root body header .bar .mbtn::before{display:none!important}
html:root body header .bar .mbtn img{display:block!important;width:34px!important;height:34px!important;border-radius:50%;background:#fff!important;box-shadow:0 0 0 1.5px #c9a262!important}
html:root body header .bar .brand-txt{display:inline-flex!important;order:1;align-items:center;pointer-events:auto!important;font:800 19px/1 system-ui,sans-serif!important;letter-spacing:.02em!important;text-transform:none!important;background:none!important;color:#fff!important;-webkit-text-fill-color:#fff!important;text-shadow:0 1px 3px #000,0 0 10px rgba(0,0,0,.8)!important;padding:6px 4px!important}
html:root body header .bar .brand-txt::after{content:""!important;display:block!important;width:5px;height:5px;border-radius:50%;margin:6px 0 0 4px;background:#c9a262}
html:root body header .v3-search{display:grid!important;place-items:center;position:fixed!important;right:21px;bottom:calc(104px + env(safe-area-inset-bottom,0px));width:52px!important;height:52px!important;margin:0!important;border-radius:50%;background:linear-gradient(180deg,#d4ad6d,#b88f52)!important;color:#1b1407!important;box-shadow:0 10px 24px -10px #000;pointer-events:auto!important;z-index:900}
/* Büyüteç, Eko Can butonunun (mobil 66px / masaüstü 78px) tam üstünde, ortaları hizalı ve çakışmadan durur */
@media(min-width:761px){html:root body header .v3-search{right:35px;bottom:calc(114px + env(safe-area-inset-bottom,0px))}}
html:root body #sbtn{display:none!important}
@media print{html:root body header .bar,html:root body header .v3-search{display:none!important}}
/* Başlık görseli üstteki alanı kaplar; akan şerit üstte sabit kalır */
html:root:root body>.aurora.banner{margin-top:0!important;padding-top:calc(var(--um-tk) + 50px + env(safe-area-inset-top,0px) + clamp(28px,4vw,56px))!important}
/* Sayfa içi sekme çubuğu akan şeridin altına yapışır */
html:root:root body .secnav,html:root:root body.hasann .secnav{top:calc(var(--um-tk) + env(safe-area-inset-top,0px) + 54px)!important}
html{scroll-padding-top:calc(var(--um-tk,38px) + 120px)}
</style>"""

LOGO_JS = """<script id="logo-menu">
(function(){
var D=document;
function sync(){var a=D.querySelector('header .brand'),b=D.getElementById('mbtn');if(!a||!b)return;
a.setAttribute('role','button');a.setAttribute('aria-haspopup','dialog');a.setAttribute('aria-controls','dmenu');
a.setAttribute('aria-label',b.getAttribute('aria-expanded')==='true'?'Menüyü kapat':'Menüyü aç')}
D.addEventListener('click',function(e){
var a=e.target.closest&&e.target.closest('header .brand'),b=D.getElementById('mbtn');
if(!a||!b)return;
e.preventDefault();e.stopPropagation();b.click();sync()},true);
D.addEventListener('DOMContentLoaded',sync);sync();
})();
</script>"""


def blk(tag, id_):
    return re.compile(r'<%s\b[^>]*\bid="%s"[^>]*>.*?</%s>' % (tag, re.escape(id_), tag), re.S)


def find(s, tag, id_):
    return blk(tag, id_).search(s)


def outside_code(s):
    return re.sub(r'<(script|style)\b[^>]*>.*?</\1>', '', s, flags=re.S)


def is_balanced(s):
    o = outside_code(s)
    return (len(re.findall(r'<style\b', s)) == len(re.findall(r'</style>', s)) and
            len(re.findall(r'<script\b', s)) == len(re.findall(r'</script>', s)) and
            len(re.findall(r'<header\b', o)) == 1 and o.count('</header>') == 1)


# --------------------------------------------------------------------------- referans
def load_reference(path):
    r = open(path, encoding='utf-8-sig').read()
    ref = {'blocks': {}}
    for tag, id_ in SYNC:
        m = find(r, tag, id_)
        if not m:
            if id_ in ('kalkinma-ust', 'logo-menu'):
                continue
            if id_ in ('ann-css', 'ann-js'):      # duyuru şeridi isteğe bağlı
                continue
            sys.exit('HATA: referansta <%s id="%s"> yok (%s)' % (tag, id_, path))
        ref['blocks'][id_] = m.group(0)
    ref['blocks']['kalkinma-ust'] = UST_CSS      # betiğe gömülü (Simülasyon Merkezi üst çubuğu)
    ref['blocks']['logo-menu'] = LOGO_JS
    def need(rx, what, flags=re.S):
        m = re.search(rx, r, flags)
        if not m: sys.exit('HATA: referansta %s bulunamadı' % what)
        return m.group(0)
    ref['font'] = need(FONT_RE, 'Source Serif 4 font bağlantısı', 0)
    ref['boot-js'] = need(BOOT_JS_RE, 'boot scripti')
    hm = re.search(r'<header\b[^>]*>.*?</header>', r, re.S)
    if not hm: sys.exit('HATA: referansta <header> yok')
    h = hm.group(0)
    ref['header'] = h
    ref['nav'] = need_in(h, r'<nav\b[^>]*>.*?</nav>', 'nav')
    ref['search'] = need_in(h, r'<a class="v3-search".*?</svg></a>', 'arama ikonu')
    ref['ticker'] = need_in(h, r'<div class="v3-tkr"[^>]*id="v3tk".*?</div></div>', 'akan şerit')
    ref['fab'] = need(r'<a class="v3-fab".*?</span></a>', 'Eko Can butonu')
    return ref


def need_in(h, rx, what):
    m = re.search(rx, h, re.S)
    if not m: sys.exit('HATA: referans header içinde %s bulunamadı' % what)
    return m.group(0)


# --------------------------------------------------------------------------- dönüşüm
def sync_blocks(s, ref, log):
    pos_anchor = None   # son eşitlenen bloğun bitiş konumu
    changed, added = [], []
    for tag, id_ in SYNC:
        new = ref['blocks'].get(id_)
        if new is None:
            continue
        if id_ == 'eko-v3':
            new = ref['font'] + '\n' + new            # font bağlantısı eko-v3'ün hemen öncesine
        m = find(s, tag, id_)
        if m:
            if id_ == 'eko-v3':
                # önceki font bağlantısını da temizle (tekrar eklenmesin)
                s = re.sub(FONT_RE + r'\n?', '', s)
                m = find(s, tag, id_)
            if m.group(0) != ref['blocks'][id_]:
                changed.append(id_)
            s = s[:m.start()] + new + s[m.end():]
            m = find(s, tag, id_) if id_ != 'eko-v3' else find(s, tag, id_)
            pos_anchor = m.end()
        else:
            if id_ == 'boot-css':
                hm = re.search(r'<head[^>]*>', s)
                if not hm: raise ValueError('<head> bulunamadı')
                at = hm.end()
            elif tag == 'script' or id_ in TAIL_IDS:
                # betikler <head>'de çalışırsa gövde/üst çubuk henüz yoktur: her zaman gövdenin sonuna
                at = s.rfind('</body>')
                if at < 0: raise ValueError('</body> bulunamadı')
            elif pos_anchor is None:
                he = s.find('</head>')
                if he < 0: raise ValueError('</head> bulunamadı')
                at = he
            else:
                at = pos_anchor
            ins = ('\n' if id_ != 'boot-css' else '') + new
            s = s[:at] + ins + s[at:]
            pos_anchor = at + len(ins)
            added.append(id_)
    if changed: log.append('güncellendi: ' + ', '.join(changed))
    if added:   log.append('eklendi: ' + ', '.join(added))
    return s


def convert(s, ref):
    log = []
    # eski/yetim parçalar
    s = re.sub(r'<style\b[^>]*\bid="brand-txt-css"[^>]*>.*?</style>', '', s, flags=re.S)
    # boot scripti (bir tane olsun)
    s = re.sub(BOOT_JS_RE, '', s, flags=re.S)
    s = sync_blocks(s, ref, log)
    bm = find(s, 'style', 'boot-css')
    s = s[:bm.end()] + ref['boot-js'] + s[bm.end():]
    # koyu varsayılan tema
    old = "if(t==='dark'||t==='light')r.setAttribute('data-theme',t);"
    new = "r.setAttribute('data-theme',t==='light'?'light':'dark');"
    if old in s:
        s = s.replace(old, new, 1); log.append('koyu varsayılan')
    elif new not in s and 'data-theme' not in s[:3000]:
        s = re.sub(r'(<meta charset="utf-8">)',
                   r'\1<script>(function(){try{var r=document.documentElement,t=localStorage.getItem("eko-tema");'
                   r'r.setAttribute("data-theme",t==="light"?"light":"dark")}catch(e){document.documentElement.setAttribute("data-theme","dark")}})();</script>',
                   s, count=1); log.append('koyu varsayılan eklendi')
    # header: menü + arama + akan şerit
    hm = re.search(r'<header\b[^>]*>', s)
    h0, h1 = (hm.start() if hm else -1), s.find('</header>')
    if h0 < 0 or h1 < 0: raise ValueError('<header> bulunamadı')
    # Başlığın tamamı referanstan: menü düğmesi, logo (gömülü resim), Eko-Log yazısı, menü, arama, akan şerit.
    # Eski sayfalarda bunların bir kısmı yok / logo bağlantısı kırık olduğu için parça parça değil bütün alınır.
    s = s[:h0] + ref['header'] + s[h1 + len('</header>'):]
    log.append('menü + arama + akan şerit')
    # Eko Can butonu
    s = re.sub(r'<a class="v3-fab".*?</span></a>\n?', '', s, flags=re.S)
    fe = s.find('</footer>')
    if fe >= 0:
        fe += len('</footer>'); s = s[:fe] + '\n' + ref['fab'] + s[fe:]
    else:
        s = s.replace('</body>', ref['fab'] + '\n</body>', 1)
    log.append('Eko Can butonu')
    return s, log


def main():
    ap = argparse.ArgumentParser(description='Kalkınma il sayfalarına referanstaki güncel tasarımı uygular.')
    ap.add_argument('klasor')
    ap.add_argument('--ref', help='referans sayfa (varsayılan: KLASÖR/index.html)')
    ap.add_argument('--out', help='çıktı klasörü (varsayılan: yerinde)')
    ap.add_argument('--pattern', action='append', help='dosya deseni (varsayılan: il-*.html ve index.html)')
    ap.add_argument('--dry-run', action='store_true')
    ap.add_argument('--force', action='store_true', help='(uyumluluk için; v4 her zaman eşitler)')
    a = ap.parse_args()

    ref_path = a.ref or os.path.join(a.klasor, 'index.html')
    if not os.path.isfile(ref_path):
        sys.exit('HATA: referans bulunamadı: %s  (--ref ile belirt)' % ref_path)
    print('Referans:', os.path.abspath(ref_path))
    ref = load_reference(ref_path)

    files = sorted({f for p in (a.pattern or ['il-*.html', 'index.html']) for f in glob.glob(os.path.join(a.klasor, p))})
    if not files: sys.exit('HATA: %s içinde eşleşen dosya yok' % a.klasor)
    if a.out and not a.dry_run: os.makedirs(a.out, exist_ok=True)

    ok = same = fail = 0
    for f in files:
        name = os.path.basename(f)
        try:
            s = open(f, encoding='utf-8-sig').read()
            if not is_balanced(s):
                raise ValueError('kaynakta etiketler dengesiz (style/script/header sayıları tutmuyor)')
            out, log = convert(s, ref)
            for tag, id_ in SYNC:
                if id_ in ref['blocks'] and not find(out, tag, id_):
                    raise ValueError('doğrulama: %s yok' % id_)
            if not is_balanced(out): raise ValueError('doğrulama: etiketler dengesiz')
            if out == s:
                print('GÜNCEL   %-26s (değişiklik yok)' % name); same += 1; continue
            if not a.dry_run:
                with open(os.path.join(a.out, name) if a.out else f, 'w', encoding='utf-8') as fh:
                    fh.write(out)
            print('TAMAM    %-26s %s' % (name, ' | '.join(log))); ok += 1
        except Exception as e:
            print('HATA     %-26s %s' % (name, e)); fail += 1
    print('\nÖzet: %d dönüştürüldü, %d zaten güncel, %d hata (%d dosya)%s' %
          (ok, same, fail, len(files), '  [dry-run]' if a.dry_run else ''))
    sys.exit(1 if fail else 0)


if __name__ == '__main__':
    main()
