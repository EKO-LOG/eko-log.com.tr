/* ---- Uygulama açılış ekranı (yalnızca uygulamada, oturumda bir kez). Deneme: adrese ?acilis ekleyin ---- */
(function(){
  'use strict';
  var dene=/[?&]acilis/.test(location.search);
  if(window.top!==window||!/^\/(index\.html)?$/.test(location.pathname))return;
  if(!dene){
    if(!(matchMedia('(display-mode: standalone)').matches||navigator.standalone))return;
    try{if(sessionStorage.getItem('eko_acilis'))return;sessionStorage.setItem('eko_acilis','1')}catch(e){}
  }
  var d=document.createElement('div');
  d.id='eko-acilis';
  d.innerHTML='<style>'+
   '#eko-acilis{position:fixed;inset:0;z-index:2147483647;display:flex;flex-direction:column;align-items:center;justify-content:center;background:radial-gradient(circle at 50% 38%,#4a0a12,#0b1220 70%);color:#fff;font-family:system-ui,sans-serif;text-align:center;transition:opacity .45s}'+
   '#eko-acilis .l{width:168px;height:168px;border-radius:50%;background:#fff;box-shadow:0 0 0 8px rgba(212,170,98,.25),0 18px 50px rgba(0,0,0,.5);animation:ekoL .7s cubic-bezier(.2,1.5,.4,1) both}'+
   '#eko-acilis .l img{width:100%;height:100%}'+
   '#eko-acilis h1{margin:26px 0 4px;font-size:36px;color:#fff;animation:ekoY .6s .35s both}'+
   '#eko-acilis p{margin:0;font-size:14px;letter-spacing:.04em;color:#d4aa62;animation:ekoY .6s .5s both}'+
   '#eko-acilis .g{display:flex;align-items:flex-end;gap:8px;height:52px;margin-top:34px}'+
   '#eko-acilis .g i{width:10px;border-radius:4px 4px 0 0;background:#d4aa62;transform-origin:bottom;animation:ekoG .6s both}'+
   '@keyframes ekoL{from{transform:scale(.4);opacity:0}}'+
   '@keyframes ekoY{from{transform:translateY(16px);opacity:0}}'+
   '@keyframes ekoG{from{transform:scaleY(0)}}'+
   '@media (prefers-reduced-motion:reduce){#eko-acilis *{animation:none!important}}'+
   '</style><div class="l"><img src="/icon-512.png" alt=""></div><h1>Eko-Log</h1><p>Ekonomi ve Diyalog Topluluğu</p>'+
   '<div class="g">'+[18,28,23,38,33,52].map(function(h,i){return '<i style="height:'+h+'px;animation-delay:'+(0.6+i*0.12)+'s"></i>'}).join('')+'</div>';
  var bitti=false;
  function kapat(){if(bitti)return;bitti=true;d.style.opacity='0';setTimeout(function(){d.remove()},450)}
  d.onclick=kapat;
  (document.body||document.documentElement).appendChild(d);
  setTimeout(kapat,2300);
})();
