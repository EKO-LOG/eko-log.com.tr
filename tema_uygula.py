#!/usr/bin/env python3
"""Eko-Log lacivert + altın temasını il ve laboratuvar sayfalarına toplu uygular.

  il-*.html     (kalkinma/ klasörü)   -> Kalkınma/il sayfası düzeni
  iibf-*.html   (laboratuvarlar)      -> dış sayfa + içine gömülü laboratuvar uygulaması (d-... base64 bloğu)

Tema kaynağı: temayı içeren bir index.html (id="navy-gold" bloğu olan; ana index.html ya da kalkinma/index.html).
Temayı index.html'de değiştirip betiği tekrar çalıştırırsan tüm sayfalar güncellenir (bloklar yerinde değiştirilir, çoğalmaz).

Kullanım:  python tema_uygula.py   (Windows: python ya da py;  Mac/Linux: python3)
  python tema_uygula.py [klasör] [--index yol/index.html]
  (klasör verilmezse betiğin bulunduğu klasör; alt klasörler de taranır)
Tekrar çalıştırmak güvenlidir; değişen her dosya için *.bak yedeği bırakır.
"""
import re, sys, os, glob, shutil, base64
try:
    sys.stdout.reconfigure(encoding='utf-8', errors='replace')
except Exception:
    pass

BLOKLAR = ['navy-gold', 'navy-gold-all', 'navy-gold-light', 'premium-feel']   # index.html'den alınır

IL_EK = r'''
/* ===== Kalkınma sayfası: lacivert + altın uyumu (index.html'deki alt sayfa kartıyla aynı) ===== */
html:root:root:root{--ac2:#7f9cf5;--ok:#3ecf9b;--bad:#e5707a;--ac:var(--g2);--card:var(--surf)}
html[data-theme="light"]:root:root:root{--ac2:#2f5fcf;--ok:#1a8a62;--bad:#c0392b;--ac:var(--g2)}
body>.aurora.banner{background:rgba(12,24,41,.92)!important;color:var(--ink)!important;border:1px solid var(--line)!important;border-radius:28px;width:calc(100% - 24px);max-width:1084px;margin:calc(86px + env(safe-area-inset-top,0px)) auto 0!important;padding:22px 0!important;box-shadow:inset 0 0 60px -40px var(--gold),0 14px 30px -22px #000;overflow:hidden}
body:not(.hasann)>.aurora.banner{margin-top:calc(54px + env(safe-area-inset-top,0px))!important}
body>.aurora.banner>i{display:none!important}
body>.aurora.banner .wrap{padding-left:18px;padding-right:18px}
body>.aurora.banner h1{font:800 clamp(26px,6vw,40px)/1.15 system-ui,sans-serif!important;letter-spacing:0!important;color:var(--ink)!important;background:none!important;-webkit-text-fill-color:currentColor}
body>.aurora.banner p{color:var(--mut)!important;font-size:16px!important;line-height:1.5;margin-top:8px!important}
body>.aurora.banner .crumb{background:#0b1626!important;border:1px solid var(--line);color:var(--mut);font:600 12.5px system-ui,sans-serif;padding:4px 12px;margin-bottom:12px;backdrop-filter:none}
body>.aurora.banner .crumb a{color:var(--g2)}
body>.wave{display:none!important}
.k,.card{background:var(--surf)!important;border:1px solid var(--line)!important;border-radius:18px!important;box-shadow:0 14px 30px -22px #000!important}
.k b{background:none!important;-webkit-text-fill-color:currentColor;color:var(--g2)!important;font-family:system-ui,sans-serif!important}
h2{font-family:system-ui,sans-serif;letter-spacing:0;font-weight:700;border-image:linear-gradient(var(--g2),var(--g1)) 1}
h3{font-family:system-ui,sans-serif;letter-spacing:0}
.secnav{top:calc(var(--hdr) + 8px)!important;background:var(--glass)!important;border:1px solid var(--line)!important}
body.hasann .secnav{top:calc(var(--hdr) + 40px)!important}
.secnav a.on,.secnav a[aria-current]{background:linear-gradient(180deg,#d4ad6d,#b88f52);color:#1b1407}
.tabs button{background:#0b1626!important;border:1px solid var(--line);box-shadow:none!important;border-radius:10px!important;font-family:system-ui,sans-serif!important}
.tabs button.on,.iller button.on,.w .btn{background:linear-gradient(180deg,#d4ad6d,#b88f52)!important;color:#1b1407!important;border-color:transparent}
.w .btn{border-radius:10px!important;font:600 15px system-ui,sans-serif!important}
.iller button{background:#0b1626!important;border-radius:10px!important}
.iller button.on:hover{filter:brightness(1.06)}
.row .t i{background:linear-gradient(90deg,var(--blu),#12b5c4)!important}
.row.hl .t i,.col .lo i{background:linear-gradient(90deg,var(--g1),var(--g2))!important}
.col i{background:linear-gradient(180deg,#12b5c4,var(--blu))!important}
.col .fc i{background:repeating-linear-gradient(45deg,var(--blu),var(--blu) 5px,transparent 5px,transparent 9px)!important}
.steps b{background:none!important;-webkit-text-fill-color:currentColor;color:var(--g2)!important}
.steps div{background:#0b1626!important}
.tl p:before{background:linear-gradient(180deg,var(--g2),var(--g1))!important}
#ara{background:#0b1626!important}
footer{border-top-color:var(--line)}
html[data-theme="light"] body>.aurora.banner{background:rgba(255,255,255,.92)!important;box-shadow:inset 0 0 60px -44px var(--gold),0 14px 30px -24px rgba(19,34,58,.35)}
html[data-theme="light"] body>.aurora.banner .crumb,html[data-theme="light"] .tabs button,html[data-theme="light"] .iller button,html[data-theme="light"] .steps div,html[data-theme="light"] #ara{background:#fff!important}
html[data-theme="light"] .k,html[data-theme="light"] .card{box-shadow:0 12px 28px -24px rgba(19,34,58,.35)!important}
'''

LAB_EK = r'''
/* ===== İİBF Laboratuvarı: lacivert + altın uyumu ===== */
html:root:root:root{--ok:#3ecf9b;--mid:#e0b25c;--bad:#e5707a;--ac:var(--g2)}
html[data-theme="light"]:root:root:root{--ok:#1a8a62;--mid:#9a6f2c;--bad:#c0392b}
html.dm-on header .dm-txt{font:800 19px/1 system-ui,sans-serif!important;letter-spacing:.02em!important;background:none!important;color:var(--ink)!important;-webkit-text-fill-color:currentColor;text-shadow:none!important;filter:none!important;padding:4px 2px!important}
html.dm-on header .dm-txt::after{content:"";display:inline-block;width:5px;height:5px;border-radius:50%;background:var(--gold);margin-left:4px;vertical-align:middle}
.bar .back{color:var(--g2)}
footer{background:#0b1626!important;color:var(--mut)!important;border-top:1px solid var(--line)}
.btn,.hero .btn{background:linear-gradient(180deg,#d4ad6d,#b88f52)!important;color:#1b1407!important;border-radius:10px!important;font:600 15px system-ui,sans-serif!important}
.btn.o,.btn.line,.hero .btn.o{background:#0b1626!important;color:var(--ink)!important;border:1px solid var(--line)!important;box-shadow:none!important}
.card,.rc,.acc,.fact,details.case,.dp div{background:var(--surf)!important;border:1px solid var(--line)!important;border-radius:18px!important;box-shadow:0 14px 30px -22px #000!important}
.fact b,.code{background:none!important;-webkit-text-fill-color:currentColor}
.fact b{color:var(--g2)!important;font-family:system-ui,sans-serif!important}
.code{background:linear-gradient(180deg,#d4ad6d,#b88f52)!important;color:#1b1407!important}
.chip,.opts button,.lb-tabs button{background:#0b1626!important;border:1px solid var(--line)!important;box-shadow:none!important;color:var(--ink)!important;border-radius:10px!important;font-family:system-ui,sans-serif!important}
.chip[aria-pressed="true"],.lb-tabs button[aria-pressed="true"]{background:linear-gradient(180deg,#d4ad6d,#b88f52)!important;color:#1b1407!important;border-color:transparent!important}
.opts button.r{background:var(--ok)!important;color:#08121f!important}.opts button.w{background:var(--bad)!important;color:#08121f!important}
input,textarea,select,.lb-f input,.lb-f select{background:#0b1626!important;border:1px solid var(--line)!important;color:var(--ink)!important}
.lb-m,.lb-st li,.sum,pre{background:var(--soft)!important}
#lab-box iframe{background:var(--bg)!important}
h1,h2,h3,h4,.h2,.q,.rc .v,.dp b{font-family:system-ui,sans-serif;letter-spacing:0}
.aurora.banner,.aurora.hero{background:rgba(12,24,41,.92)!important;color:var(--ink)!important;border:1px solid var(--line)!important;border-radius:28px;width:calc(100% - 24px);max-width:1084px;margin:calc(54px + env(safe-area-inset-top,0px)) auto 0!important;padding:22px 0!important;box-shadow:inset 0 0 60px -40px var(--gold),0 14px 30px -22px #000;overflow:hidden}
.aurora.banner>i,.aurora.hero>i{display:none!important}
.aurora.banner .wrap,.aurora.hero .wrap{padding-left:18px;padding-right:18px}
.aurora.banner h1,.aurora.hero h1{font:800 clamp(26px,6vw,40px)/1.15 system-ui,sans-serif!important;letter-spacing:0!important;color:var(--ink)!important;background:none!important;-webkit-text-fill-color:currentColor}
.aurora.banner p,.aurora.hero p{color:var(--mut)!important;font-size:16px!important;line-height:1.5;margin-top:8px!important}
.aurora .crumb{background:#0b1626!important;border:1px solid var(--line);color:var(--mut);font:600 12.5px system-ui,sans-serif;padding:4px 12px;margin-bottom:12px;backdrop-filter:none}
.aurora .crumb a{color:var(--g2)}
.wave{display:none!important}
.tab,.tile{--c:var(--gold);background:var(--surf)!important;color:var(--ink)!important;border:1px solid var(--c);border-radius:18px!important;box-shadow:inset 0 0 40px -26px var(--c),0 14px 30px -22px #000!important}
.tab{opacity:.85}.tab[aria-selected="true"]{opacity:1;border-color:var(--g2);box-shadow:inset 0 0 40px -18px var(--gold),0 14px 30px -22px #000!important}
.tab:nth-child(3n+2),.tile:nth-child(3n+2){--c:var(--grn)}.tab:nth-child(3n),.tile:nth-child(3n){--c:var(--blu)}
.tab::before,.tile::before,.tile::after{display:none!important}
.tab span,.tile p{color:var(--mut)!important;opacity:1!important}
.tab b,.tile h3{font-family:system-ui,sans-serif!important;font-weight:600;letter-spacing:0;color:var(--ink)!important}
.tile small{color:var(--g2)!important;opacity:1!important;font-weight:600;text-transform:uppercase;letter-spacing:.06em}
.tile .go{background:#0b1626!important;border:1px solid var(--c);color:var(--g2);backdrop-filter:none}
.tile .tg em,.labs .tile em.st{background:#0b1626!important;color:var(--g2)!important;border:1px solid var(--line)}
.soon{background:transparent!important}
.pill{color:#08121f}
.steps .card::before{color:var(--g2)}
.prog i,.meter i{background:linear-gradient(90deg,var(--g1),var(--g2))}
.ck input{accent-color:var(--g1)}
.subn{background:var(--bg)}
html[data-theme="light"] .aurora.banner,html[data-theme="light"] .aurora.hero{background:rgba(255,255,255,.92)!important;box-shadow:inset 0 0 60px -44px var(--gold),0 14px 30px -24px rgba(19,34,58,.35)}
html[data-theme="light"] footer{background:#13223a!important;color:#cbd5e4!important}
html[data-theme="light"] :is(.chip,.opts button,.lb-tabs button,input,textarea,select,.lb-f input,.lb-f select,.btn.o,.aurora .crumb,.tile .go,.tile .tg em,.labs .tile em.st){background:#fff!important}
html[data-theme="light"] .btn:not(.o):not(.line){color:#1b1407!important}
html[data-theme="light"] :is(.card,.rc,.acc,.fact,details.case,.dp div,.tab,.tile){box-shadow:0 12px 28px -24px rgba(19,34,58,.35)!important}
html[data-theme="light"] .opts button.r,html[data-theme="light"] .opts button.w{color:#fff!important}
'''

IL_NOT = re.compile(r'Şimdilik[^<]{0,160}?hazır[^<]{0,120}?\(Plaka sırasıyla\.\)')
IL_NOT_YENI = 'Plaka sırasıyla 81 il. Dosyası bulunan illere dokunarak geçebilirsin; tüm liste için <a href="index.html" style="color:var(--g2)">Kalkınma ana sayfasına</a> bak.'

def blok(s, tag, i):
    m = re.search(r'<%s[^>]*\bid="%s"[^>]*>(.*?)</%s>' % (tag, re.escape(i), tag), s, re.S)
    return m.group(1) if m else None

def referans_bul(klasor, acik):
    if acik:
        adaylar = [acik]
    else:
        hepsi = glob.glob(os.path.join(klasor, '**', '*.html'), recursive=True)
        adaylar = sorted(hepsi, key=lambda y: (os.path.basename(y) != 'index.html', y.count(os.sep), y))
    for y in adaylar:
        if y and os.path.exists(y) and not y.endswith('.bak'):
            try:
                s = open(y, encoding='utf-8', errors='replace').read()
            except Exception:
                continue
            if 'id="navy-gold"' in s and 'id="theme-toggle-js"' in s:
                return y, s
    sys.exit('HATA: Tema içeren index.html bulunamadı.\n'
             '  -> Bu konuşmada verdiğim TEMALI index.html dosyasını sitenin kök klasörüne koy\n'
             '     (eski index.html\'in üstüne yaz), sonra betiği tekrar çalıştır.\n'
             '  -> Ya da elle göster: python tema_uygula.py . --index yol/index.html')

def yerlestir(s, tag, i, icerik, once='</head>'):
    yeni = '<%s id="%s">%s</%s>\n' % (tag, i, icerik, tag)
    pat = re.compile(r'<%s[^>]*\bid="%s"[^>]*>.*?</%s>\n?' % (tag, re.escape(i), tag), re.S)
    if pat.search(s):
        return pat.sub(lambda m: yeni, s, count=1)
    return s.replace(once, yeni + once, 1)

def temala(s, ref, ek):
    if 'eko-tema' not in s[:8000] and ref['headjs']:
        s = s.replace('<head>', '<head>' + ref['headjs'], 1)
    if 'name="theme-color"' in s:
        s = re.sub(r'<meta name="theme-color"[^>]*>', ref['tc'], s, count=1)
    else:
        s = s.replace('</title>', '</title>\n' + ref['tc'], 1)
    for i in BLOKLAR:
        s = yerlestir(s, 'style', i, ref[i])
    s = yerlestir(s, 'style', 'theme-extra', ek)
    s = yerlestir(s, 'script', 'theme-toggle-js', ref['tt'], once='</body>')
    return s

def main():
    a = sys.argv[1:]
    acik = None
    if '--index' in a:
        k = a.index('--index'); acik = a[k + 1]; del a[k:k + 2]
    klasor = a[0] if a else os.path.dirname(os.path.abspath(__file__))
    yol, rs = referans_bul(klasor, acik)
    ref = {i: blok(rs, 'style', i) for i in BLOKLAR}
    eksik = [i for i, v in ref.items() if v is None]
    if eksik: sys.exit('Referansta eksik blok: ' + ', '.join(eksik))
    tt = blok(rs, 'script', 'theme-toggle-js')
    if tt is None: sys.exit('Referansta theme-toggle-js yok')
    if '_iv' not in tt:   # menü sonradan kurulursa tema anahtarını yeniden bağla
        tt = tt.replace("mount();sync();meta();", "mount();sync();meta();var _n=0,_iv=setInterval(function(){mount();if(++_n>40||D.querySelector('#dmenu .dm-foot'))clearInterval(_iv)},250);")
    ref['tt'] = tt
    m = re.search(r'<script>window\.__dbo=.*?</script>', rs, re.S)
    ref['headjs'] = m.group(0) if m else ''
    ref['tc'] = '<meta name="theme-color" content="#08121f">'
    print('Tema kaynağı:', yol)

    dosyalar = []
    for desen in ('il-*.html', 'iibf-*.html'):
        dosyalar += glob.glob(os.path.join(klasor, '**', desen), recursive=True)
    if not dosyalar:
        print('UYARI: il-*.html / iibf-*.html dosyası bulunamadı. Taranan klasör:', os.path.abspath(klasor))
        print('       Betiği sitenin kök klasörüne koy ya da klasör yolunu ver: python tema_uygula.py C:\\yol\\site')
    n = 0
    for f in sorted(set(dosyalar)):
        ad = os.path.basename(f)
        s = open(f, encoding='utf-8').read()
        if ad.startswith('il-'):
            yeni = IL_NOT.sub(lambda m: IL_NOT_YENI, s)
            yeni = temala(yeni, ref, IL_EK)
        else:
            yeni = s
            def ic(m):
                try:
                    d = base64.b64decode(m.group(2).strip()).decode('utf-8')
                except Exception:
                    return m.group(0)
                if '<html' not in d[:3000].lower() and '<!doctype' not in d[:300].lower():
                    return m.group(0)
                d2 = temala(d, ref, LAB_EK)
                return m.group(1) + '\n' + base64.b64encode(d2.encode('utf-8')).decode('ascii') + '\n' + m.group(3)
            yeni = re.sub(r'(<script type="text/plain" id="d-[^"]+">)(.*?)(</script>)', ic, yeni, flags=re.S)
            yeni = temala(yeni, ref, LAB_EK)
        if yeni != s:
            shutil.copyfile(f, f + '.bak')
            open(f, 'w', encoding='utf-8').write(yeni)
            n += 1
            print('güncellendi:', os.path.relpath(f, klasor))
        else:
            print('değişiklik yok:', os.path.relpath(f, klasor))
    print('Toplam güncellenen dosya:', n)

if __name__ == '__main__':
    try:
        main()
    finally:
        if len(sys.argv) == 1 and sys.stdin and sys.stdin.isatty():
            input('\nBitti. Kapatmak için Enter...')
