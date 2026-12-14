/* Eko-Log · Sorbil Karne ve Sponsor Modülü v2 (genel karne)
   Ne yapar: (1) laboratuvardaki test sorularında doğru/yanlış cevapları kaydeder,
   (2) "Karnem" bölümünde yanlışları doğru cevapla ve konu bazlı eksiklerle gösterir,
   (3) eksikleri kapatmak için "Sponsor" etiketli Sorbil önerisi çıkarır.
   Simülasyonlar SorbilKarne.reklam(kutu, {...}) ile aynı kartı sonuç ekranlarına ekler. */
(function(){
if(window.SorbilKarne)return;
var D=document;
/* ======== AYAR: tek yerden değişir ======== */
var CFG=Object.assign({
  url:'',   /* içerik ayarından (content.json → sp.url) gelir; boşsa hiçbir şey gösterilmez */
  ad:'Sorbil',
  etiket:'Sponsor',
  baslik:'Eksiklerini Sorbil ile kapat',
  utm:'utm_source=eko-log&utm_medium=sponsor&utm_campaign=karne'
},window.SORBIL_CFG||{});

/* ======== Depo (localStorage kapalıysa bellek) ======== */
var ON=false; /* Sponsor kapalı başlar; yalnızca content.json → sp.on === true ise açılır */
var KEY='sorbil_karne_v1',MEM=[];
function load(){try{var v=JSON.parse(localStorage.getItem(KEY)||'null');if(Array.isArray(v))return v}catch(e){}return MEM}
function save(a){MEM=a;try{localStorage.setItem(KEY,JSON.stringify(a))}catch(e){}}
function kaynak(){if(CFG.kaynak)return CFG.kaynak;return String(D.title||'Eko-Log').replace(/\s*[·|–-]\s*Eko-Log.*$/i,'').replace(/\s+/g,' ').trim().slice(0,60)}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return{'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]})}
function txt(e){return e?String(e.textContent||'').replace(/\s+/g,' ').trim():''}

/* ======== Kayıt ======== */
function sade(x){return String(x==null?'':x).replace(/<[^>]*>/g,' ').replace(/\s+/g,' ').trim()}
function kayit(o){
  if(!o||!o.soru)return;
  ['soru','konu','verilen','dogruCevap','aciklama','kaynak'].forEach(function(k){if(o[k]!=null)o[k]=sade(o[k])});
  var a=load().filter(function(r){return !(r.k===(o.kaynak||kaynak())&&r.q===o.soru)});
  a.push({t:Date.now(),k:o.kaynak||kaynak(),c:o.konu||'Genel',q:String(o.soru).slice(0,300),
    v:String(o.verilen||'').slice(0,200),d:String(o.dogruCevap||'').slice(0,200),ok:!!o.dogruMu,e:String(o.aciklama||'').slice(0,400)});
  if(a.length>1500)a=a.slice(a.length-1500);
  save(a);render();
  if(!o.dogruMu&&o.kutu)ipucu(o.kutu,o.konu);
}
function benim(){var k=kaynak();return load().filter(function(r){return r.k===k})}
function ozet(){
  var r=benim(),y=r.filter(function(x){return !x.ok}),c={};
  y.forEach(function(x){c[x.c]=(c[x.c]||0)+1});
  var konular=Object.keys(c).map(function(k){return{konu:k,yanlis:c[k]}}).sort(function(a,b){return b.yanlis-a.yanlis});
  return{toplam:r.length,dogru:r.length-y.length,yanlis:y.length,konular:konular,kayitlar:r}
}

/* Tüm laboratuvar ve simülasyonlar (aynı tarayıcıdaki bütün kayıtlar) */
function tum(){
  var r=load(),k={},c={},y=0;
  r.forEach(function(x){
    var o=k[x.k]||(k[x.k]={kaynak:x.k,toplam:0,dogru:0,yanlis:0});o.toplam++;
    if(x.ok)o.dogru++;else{o.yanlis++;y++;var key=x.c+'||'+x.k;c[key]=(c[key]||0)+1}
  });
  var kay=Object.keys(k).map(function(n){return k[n]}).sort(function(a,b){return b.yanlis-a.yanlis||b.toplam-a.toplam});
  var kon=Object.keys(c).map(function(n){var p=n.split('||');return{konu:p[0],kaynak:p[1],yanlis:c[n]}}).sort(function(a,b){return b.yanlis-a.yanlis});
  return{toplam:r.length,dogru:r.length-y,yanlis:y,kaynaklar:kay,konular:kon}
}

/* ======== Sponsor kartı ======== */
function link(konu){
  var u=CFG.url,q=CFG.utm+'&utm_content='+encodeURIComponent((konu||kaynak()).slice(0,60))+'&utm_term='+encodeURIComponent(kaynak());
  return u+(u.indexOf('?')>-1?'&':'?')+q;
}
function kart(o){
  if(!ON)return '';
  o=o||{};
  var konu=o.konu||'',n=o.yanlis,satir;
  if(o.mesaj)satir=esc(o.mesaj);
  else if(n>0&&konu)satir='<b>'+n+' yanlışın</b> var; en çok zorlandığın konu <b>'+esc(konu)+'</b>. Bu eksiği '+esc(CFG.ad)+' üzerinde çalışarak kapatabilirsin.';
  else if(n>0)satir='<b>'+n+' yanlışın</b> var. Eksik konularını '+esc(CFG.ad)+' üzerinde çalışarak kapatabilirsin.';
  else satir='Bu konuyu '+esc(CFG.ad)+' üzerinde pekiştirmek istersen yeni sorularla devam edebilirsin.';
  return '<div class="sbl-ad" role="complementary" aria-label="'+esc(CFG.etiket)+'"><span class="sbl-tag">'+esc(CFG.etiket)+'</span>'+
    '<h4>'+esc(o.baslik||CFG.baslik)+'</h4><p>'+satir+'</p>'+
    '<a class="sbl-cta" href="'+esc(link(konu))+'" target="_blank" rel="sponsored noopener">'+esc(o.dugme||(CFG.ad+'\'de eksiklerimi kapat'))+' →</a></div>';
}
function reklam(el,o){
  if(typeof el==='string')el=D.querySelector(el);
  if(!el||!ON)return null;stil();
  var w=D.createElement('div');w.className='sbl-wrap';w.innerHTML=kart(o);
  var eski=el.querySelector(':scope>.sbl-wrap');if(eski)eski.remove();
  el.appendChild(w);return w;
}

/* ======== Satır içi ipucu (yanlış cevap altında) ======== */
function ipucu(kutu,konu){
  if(!ON||!kutu||kutu.querySelector('.sbl-hint'))return;stil();
  var h=D.createElement('div');h.className='sbl-hint';
  h.innerHTML='<span class="sbl-tag">'+esc(CFG.etiket)+'</span> Bu konuda eksik görünüyor. <a href="'+esc(link(konu))+'" target="_blank" rel="sponsored noopener">'+esc(CFG.ad)+'\'de pekiştir →</a>';
  kutu.appendChild(h);
}

/* ======== Karne bölümü ======== */
var host=null,acik=false,genel=false;
function ensure(){
  if(host&&D.body.contains(host))return host;
  stil();host=D.createElement('section');host.id='sorbil-karne';host.hidden=true;
  (CFG.host&&D.querySelector(CFG.host)||D.body).appendChild(host);return host;
}
function render(){
  if(!ON){if(host)host.hidden=true;return}
  var s=ozet(),g=tum();if(!s.toplam&&!g.toplam)return;
  var h=ensure();h.hidden=false;
  var coklu=g.kaynaklar.length>1,bos=!s.toplam;
  if(bos||!coklu)genel=bos?true:false;
  var b=bos?g:s,pct=Math.round(100*b.dogru/b.toplam);
  var out='<button type="button" class="sbl-head" aria-expanded="'+acik+'"><span>📊 '+(bos?'Genel karnem':'Karnem')+'</span><span class="sbl-sum">'+b.dogru+' doğru · '+b.yanlis+' yanlış · %'+pct+'</span></button>';
  if(acik){
    out+='<div class="sbl-body">';
    if(coklu&&!bos)out+='<div class="sbl-tabs"><button type="button" class="sbl-tab'+(genel?'':' on')+'" data-v="bu">Bu sayfa</button><button type="button" class="sbl-tab'+(genel?' on':'')+'" data-v="tum">Tüm bölümler ('+g.kaynaklar.length+')</button></div>';
    if(genel){
      out+='<h5>Bölümlere göre</h5><ul class="sbl-top sbl-src">'+g.kaynaklar.map(function(x){
        return'<li><b>'+esc(x.kaynak)+'</b><span>'+x.dogru+' doğru · '+x.yanlis+' yanlış · %'+Math.round(100*x.dogru/x.toplam)+'</span></li>'}).join('')+'</ul>';
      if(g.konular.length)out+='<h5>En çok zorlandığın konular</h5><ul class="sbl-top">'+g.konular.slice(0,8).map(function(k){
        return'<li><b>'+esc(k.konu)+'</b><span>'+esc(k.kaynak)+' · '+k.yanlis+' yanlış</span></li>'}).join('')+'</ul>';
      else out+='<p class="sbl-ok">Hiçbir bölümde yanlışın yok. Böyle devam!</p>';
      out+='<div class="sbl-slot">'+kart({yanlis:g.yanlis,konu:g.konular[0]&&g.konular[0].konu})+'</div>';
      out+='<button type="button" class="sbl-reset sbl-reset-all">Tüm karneyi sıfırla</button></div>';
    }else{
      var yz=s.kayitlar.filter(function(r){return !r.ok}).reverse(),dz=s.kayitlar.filter(function(r){return r.ok}).reverse();
      if(s.konular.length){
        out+='<h5>Eksik konuların</h5><ul class="sbl-top">'+s.konular.map(function(k){return'<li><b>'+esc(k.konu)+'</b><span>'+k.yanlis+' yanlış</span></li>'}).join('')+'</ul>';
      }
      if(yz.length){
        out+='<h5>Yanlışların ve doğru cevapları</h5>'+yz.map(function(r){
          return'<div class="sbl-it bad"><div class="sbl-q">'+esc(r.q)+'</div>'+
            '<div class="sbl-a"><span>Senin cevabın</span> '+esc(r.v||'—')+'</div>'+
            '<div class="sbl-a ok"><span>Doğru cevap</span> '+esc(r.d||'—')+'</div>'+
            (r.e?'<div class="sbl-e">'+esc(r.e)+'</div>':'')+'<small>'+esc(r.c)+'</small></div>'}).join('');
      }else out+='<p class="sbl-ok">Şu ana kadar yanlışın yok. Böyle devam!</p>';
      if(dz.length){
        out+='<details><summary>Doğru yaptıkların ('+dz.length+')</summary>'+dz.map(function(r){
          return'<div class="sbl-it"><div class="sbl-q">'+esc(r.q)+'</div><div class="sbl-a ok"><span>Doğru cevap</span> '+esc(r.d||r.v)+'</div><small>'+esc(r.c)+'</small></div>'}).join('')+'</details>';
      }
      out+='<div class="sbl-slot">'+kart({yanlis:s.yanlis,konu:s.konular[0]&&s.konular[0].konu})+'</div>';
      out+='<button type="button" class="sbl-reset">Bu sayfanın karnesini sıfırla</button></div>';
    }
  }else if(b.yanlis){
    out+='<div class="sbl-slot">'+kart({yanlis:b.yanlis,konu:(bos?g.konular:s.konular)[0]&&(bos?g.konular:s.konular)[0].konu})+'</div>';
  }
  h.innerHTML=out;
}
D.addEventListener('click',function(e){
  var t=e.target;if(!t||!t.closest)return;
  var h=t.closest('#sorbil-karne .sbl-head');if(h){acik=!acik;render();return}
  var tb=t.closest('#sorbil-karne .sbl-tab');if(tb){genel=tb.getAttribute('data-v')==='tum';render();return}
  if(t.closest('#sorbil-karne .sbl-reset-all')){save([]);acik=false;genel=false;if(host)host.hidden=true;return}
  if(t.closest('#sorbil-karne .sbl-reset')){var k=kaynak();save(load().filter(function(r){return r.k!==k}));acik=false;genel=false;if(host)host.hidden=true;render();return}
},false);

/* ======== Otomatik yakalama: seçenek düğmelerinin doğru/yanlış sınıfları ======== */
var OK=/(^|\s)(ok|correct|dogru|right|is-correct|isCorrect)(\s|$)/,BAD=/(^|\s)(bad|no|wrong|yanlis|incorrect|is-wrong|isWrong)(\s|$)/,tick=new WeakMap();
function kutuBul(b){
  var w=b.parentElement;
  /* seçenekleri taşıyan kap: >=2 düğme içeren en yakın ata */
  while(w&&w!==D.body&&w.querySelectorAll('button').length<2)w=w.parentElement;
  return w;
}
function soruMetni(w,kutu){
  var q=kutu.querySelector('.xquiz-q,.q');
  if(q&&!q.querySelector('button'))return txt(q);
  var p=w.previousElementSibling,i=0;
  while(p&&i<3){if(!p.querySelector('button')&&txt(p).length>8)return txt(p);p=p.previousElementSibling;i++}
  var c=kutu.querySelectorAll('p,h4,h3,strong,div');
  for(i=0;i<c.length;i++){if(!c[i].querySelector('button')&&!/(fb|feedback|exp|csf)/.test(c[i].className)&&txt(c[i]).length>12&&!w.contains(c[i]))return txt(c[i])}
  return '';
}
function konuBul(kutu){
  var m=kutu.closest('[id]');while(m&&!/^(m\d+|mod[-_]?\w+)$/i.test(m.id))m=m.parentElement&&m.parentElement.closest('[id]');
  if(m){var h0=m.querySelector('h2,h1');if(h0&&txt(h0))return txt(h0).slice(0,70)}
  var s=kutu.closest('section,[data-p],.sub');
  if(s){var h=s.querySelector('h1,h2,h3');if(h&&txt(h))return txt(h).slice(0,70)}
  var p=kutu.previousElementSibling,i=0;
  while(p&&i<12){if(/^H[1-4]$/.test(p.tagName)&&txt(p))return txt(p).slice(0,70);p=p.previousElementSibling;i++}
  var hh=D.querySelector('main h1,h1');return hh?txt(hh).slice(0,70):kaynak();
}
function isle(b){
  var w=kutuBul(b);if(!w)return;
  var bs=[].slice.call(w.querySelectorAll('button'));
  var yanlis=bs.filter(function(x){return BAD.test(x.className)})[0],dogru=bs.filter(function(x){return OK.test(x.className)})[0];
  if(!dogru&&!yanlis)return;
  var kutu=w.parentElement&&w.parentElement!==D.body?w.parentElement:w;
  var imza=(yanlis?'y':'d')+txt(dogru)+txt(yanlis);
  if(tick.get(w)===imza)return;
  var soru=soruMetni(w,kutu);if(!soru)return;
  tick.set(w,imza);
  var ac=kutu.querySelector('.ek-fb,.xquiz-feedback,.csf,.exp,.fb,[class*="feedback"]');
  var acik=txt(ac).replace(/^[\s✅❌✔✖✓✗]*(Doğru cevap işaretlendi|Doğru|Yanlış)[.!]?\s*/i,'');
  var seçilen=yanlis||dogru;
  kayit({soru:soru,konu:konuBul(kutu),verilen:txt(seçilen),dogruCevap:txt(dogru),dogruMu:!yanlis,aciklama:acik,kutu:kutu});
}

/* ======== Simülasyon sonuç ekranı algılayıcı ========
   Her kayıt: {desen:RegExp, hedef:(el)=>kapsayıcı | CSS seçici, konu, mesaj}
   Ekranda desen görünür olunca kart, hedef kapsayıcının sonuna bir kez eklenir. */
function gorunur(e){return !!(e&&(e.offsetWidth||e.offsetHeight||e.getClientRects().length))}
function bul(re){
  var w=D.createTreeWalker(D.body,NodeFilter.SHOW_TEXT,{acceptNode:function(n){return re.test(n.nodeValue)?1:3}}),n;
  while((n=w.nextNode())){var e=n.parentElement;if(e&&!/^(SCRIPT|STYLE)$/.test(e.tagName)&&gorunur(e))return e}
  return null;
}
function sonEkran(liste){
  var t=null,son=0;
  function tara(){
    son=Date.now();
    if(!ON){[].forEach.call(D.querySelectorAll('.sbl-wrap[data-sbl]'),function(x){x.remove()});return}
    liste.forEach(function(o,idx){
      var el=bul(o.desen);
      if(!el){[].forEach.call(D.querySelectorAll('.sbl-wrap[data-sbl="'+idx+'"]'),function(x){x.remove()});return}
      var h=typeof o.hedef==='function'?o.hedef(el):o.hedef?(el.closest(o.hedef)||D.querySelector(o.hedef)):el.parentElement;
      if(!h||h.querySelector('.sbl-wrap'))return;
      var w=reklam(h,{konu:o.konu,mesaj:o.mesaj,baslik:o.baslik,yanlis:o.yanlis});if(w)w.dataset.sbl=idx;
    });
  }
  new MutationObserver(function(){
    if(t)return;
    t=setTimeout(function(){t=null;tara()},Math.max(250,900-(Date.now()-son)));
  }).observe(D.body,{childList:true,subtree:true,attributes:true,attributeFilter:['class','style','hidden']});
  setTimeout(tara,600);
}
var bek=null,bekL=[];
function basla(){
  new MutationObserver(function(ms){
    var gor=[];
    ms.forEach(function(m){
      if(m.type==='attributes'&&m.target.tagName==='BUTTON'){
        var c=m.target.className,v=m.oldValue||'';
        if((OK.test(c)&&!OK.test(v))||(BAD.test(c)&&!BAD.test(v)))gor.push(m.target)
      }
    });
    if(!gor.length)return;
    bekL=bekL.concat(gor);clearTimeout(bek);bek=setTimeout(function(){var l=bekL;bekL=[];l.forEach(isle)},40);
  }).observe(D.body,{attributes:true,attributeFilter:['class'],attributeOldValue:true,subtree:true});
  yapilandir(function(){
    if(!ON)return;
    stil();render();
    if(CFG.sonEkran&&CFG.sonEkran.length)sonEkran(CFG.sonEkran);
    if(CFG.statik){stil();var w=D.createElement('section');w.id='sorbil-statik';w.style.cssText='max-width:1060px;margin:28px auto 40px;padding:0 16px';w.innerHTML=kart({mesaj:CFG.statik,baslik:CFG.statikBaslik});(CFG.host&&D.querySelector(CFG.host)||D.body).appendChild(w)}
  });
}
/* ======== Yapılandırma: content.json → sp (yönetim paneli → Sponsorluk) ======== */
function taban(){try{if(location.protocol==='about:'&&parent!==window)return parent.location.href}catch(e){}return location.href}
function yapilandir(cb){
  function url(){return /^https:\/\//i.test(CFG.url||'')}
  if(CFG.aktif===true){ON=url();return cb()}
  var kez=false;
  function bitti(sp){
    if(kez)return;kez=true;
    try{
      if(sp&&sp.on===true&&sp[CFG.tur||'lab']!==false){
        ['ad','url','etiket','baslik','dugme'].forEach(function(k){if(sp[k])CFG[k]=String(sp[k])});
        ON=url();
      }
      cb();
    }catch(e){}
  }
  try{var c=JSON.parse(sessionStorage.getItem('sbl_sp')||'null');if(c&&Date.now()-c.t<300000)return bitti(c.sp)}catch(e){}
  var adr=['../content.json','content.json','/content.json'],i=0;
  (function dene(){
    if(i>=adr.length)return bitti(null);
    var u;try{u=new URL(adr[i++],taban()).href+'?v='+Math.floor(Date.now()/300000)}catch(e){return dene()}
    fetch(u,{cache:'no-cache'}).then(function(r){if(!r.ok)throw 0;return r.json()}).then(function(j){
      var sp=(j&&j.sp)||{};
      try{sessionStorage.setItem('sbl_sp',JSON.stringify({t:Date.now(),sp:sp}))}catch(e){}
      bitti(sp);
    },dene);
  })();
}

function stil(){
  if(D.getElementById('sbl-css'))return;
  var s=D.createElement('style');s.id='sbl-css';
  s.textContent=
'#sorbil-karne{max-width:1060px;margin:28px auto 40px;padding:0 16px;color:var(--fg,var(--ink,#13202a));font:15px/1.55 system-ui,-apple-system,"Segoe UI",sans-serif}'+
'#sorbil-karne .sbl-head{width:100%;display:flex;justify-content:space-between;gap:10px;align-items:center;text-align:left;cursor:pointer;border:1px solid var(--bd,var(--line,#d5dde1));background:var(--card,var(--surf,#fff));color:inherit;border-radius:14px;padding:13px 16px;font:700 15px system-ui}'+
'.sbl-sum{font-weight:600;color:var(--mut,#5b6b76);font-size:13px}'+
'.sbl-body{border:1px solid var(--bd,var(--line,#d5dde1));border-top:0;border-radius:0 0 14px 14px;padding:6px 16px 16px;background:var(--card,var(--surf,#fff))}'+
'.sbl-body h5{margin:16px 0 8px;font:700 13px system-ui;text-transform:uppercase;letter-spacing:.04em;color:var(--mut,#5b6b76)}'+
'.sbl-top{list-style:none;margin:0;padding:0;display:grid;gap:6px}.sbl-top li{display:flex;justify-content:space-between;gap:10px;padding:8px 12px;border-radius:10px;background:rgba(196,32,46,.08)}.sbl-top span{color:var(--mut,#5b6b76);font-size:13px}'+
'.sbl-it{padding:11px 12px;margin:0 0 8px;border:1px solid var(--bd,var(--line,#d5dde1));border-radius:12px}.sbl-it.bad{border-left:4px solid #d1323f}'+
'.sbl-q{font-weight:600;margin-bottom:6px}.sbl-a{font-size:14px}.sbl-a span{display:inline-block;min-width:96px;font-size:12px;color:var(--mut,#5b6b76)}.sbl-a.ok{color:#14803c;font-weight:600}'+
'.sbl-e{margin-top:6px;font-size:13px;color:var(--mut,#5b6b76)}.sbl-it small{display:block;margin-top:6px;color:var(--mut,#5b6b76);font-size:12px}'+
'.sbl-ok{color:#14803c;font-weight:600}#sorbil-karne details{margin-top:10px}#sorbil-karne summary{cursor:pointer;font-weight:600;padding:6px 0}'+
'.sbl-reset{margin-top:12px;border:1px solid var(--bd,var(--line,#d5dde1));background:transparent;color:inherit;border-radius:999px;padding:8px 16px;cursor:pointer;font:600 13px system-ui}'+
'.sbl-slot{margin-top:14px}'+
'.sbl-ad{position:relative;border:1px solid #f0b429;background:#fff6dc;color:#1b1400;border-radius:14px;padding:14px 16px 16px;margin:12px 0;text-align:left;white-space:normal}'+
'.sbl-ad h4{margin:6px 0 4px;font:800 17px/1.25 system-ui;color:#1b1400}.sbl-ad p{margin:0 0 12px;font-size:14px;line-height:1.5;color:#3a2e0a}'+
'.sbl-tag{display:inline-block;font:700 10px/1 system-ui;letter-spacing:.08em;text-transform:uppercase;border:1px solid currentColor;border-radius:4px;padding:3px 6px;color:#a86d00;opacity:.9}'+
'.sbl-cta{display:inline-block;background:#f0b429;color:#1b1400!important;text-decoration:none;font:800 14px system-ui;border-radius:999px;padding:10px 18px}.sbl-cta:hover{filter:brightness(1.06)}'+
'.sbl-hint{margin-top:8px;font-size:12.5px;color:var(--mut,#5b6b76)}.sbl-hint a{color:inherit;font-weight:700}'+
'.sbl-wrap{margin:14px 0}'+
'.sbl-tabs{display:flex;gap:6px;margin:12px 0 2px}.sbl-tab{border:1px solid var(--bd,var(--line,#d5dde1));background:transparent;color:inherit;border-radius:999px;padding:6px 14px;cursor:pointer;font:600 13px system-ui}.sbl-tab.on{background:#f0b429;border-color:#f0b429;color:#1b1400}'+
'.sbl-src li{background:rgba(120,140,160,.10)}'+
'';
  D.head.appendChild(s);
}
window.SorbilKarne={sonEkran:sonEkran,kayit:kayit,reklam:reklam,ozet:ozet,tum:tum,kart:kart,ayar:CFG,link:link,ac:function(){acik=true;render()},acikMi:function(){return ON}};
if(D.body)basla();else D.addEventListener('DOMContentLoaded',basla);
})();
