package tr.com.ekolog.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.provider.Settings;
import androidx.core.content.FileProvider;
import java.io.File;
import android.os.BatteryManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import com.google.firebase.messaging.FirebaseMessaging;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowInsets;
import android.webkit.*;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.ViewGroup;
import android.view.WindowInsetsController;
import android.util.Base64;
import android.view.View;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;
import java.util.Locale;
import java.util.List;
import android.view.WindowManager;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.os.SystemClock;
import android.view.KeyEvent;

public class MainActivity extends Activity implements SensorEventListener {
    private static final String HOME = "https://eko-log.com.tr/";
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private SwipeRefreshLayout refresh;
    private View splash;
    private boolean animationDone;
    private boolean pageReady;
    private volatile boolean pageAtTop = true;
    private String failedUrl;
    private long lastRetry;
    private String loadingUrl;
    private long loadingSince;
    private LinearLayout bar;
    private ImageView bell, rotate;
    private boolean fullscreen;
    private ImageView speak;
    private TextToSpeech tts;
    private boolean ttsReady;
    private boolean pendingMember;
    private TextView noData;
    private byte[] pendingFile;
    private boolean secure;
    private ImageView list;
    private ImageView tool;
    private String toolPath = "";
    private JSONObject pendingImport;
    private TextView resume;
    private SensorManager sensors;
    private long firstShake, lastShake;
    private AlertDialog shakeDialog;
    private static final String[][] SIMS = {
            {"bakan", "Bakanlık"}, {"borsa", "Borsa"}, {"burokrat", "Bürokrat"}, {"girisim", "Girişim"},
            {"hakimlik", "Duruşma"}, {"ihale", "İhale"}, {"kur", "Dış Ticaret"}, {"muzakere", "Müzakere"},
            {"ppk", "Merkez Bankası"}, {"smmm", "Mali Müşavirlik"}, {"vaka", "Karar Masası"}, {"valilik", "Valilik"}};

    // The site's service worker already saves its files; this adds the folder addresses it misses,
    // asks the browser to keep the copy and reports when the download has settled.
    private static final String OFFLINE_JS = "(function(){if(window.__ekoCd||!window.caches||!navigator.serviceWorker)return;"
            + "window.__ekoCd=1;if(navigator.storage&&navigator.storage.persist)navigator.storage.persist();"
            + "navigator.serviceWorker.register('/sw.js').catch(function(){});var son=0,ayni=0;"
            + "async function bak(){try{var ad=(await caches.keys()).filter(function(k){return /^ekolog-v[0-9]+$/.test(k)}).sort().pop();"
            + "if(ad){var c=await caches.open(ad);for(var d of ['eko-plus/','mevzuat/','kalkinma/','a-grubu/']){"
            + "var r=await c.match('/'+d+'index.html');if(r)await c.put('/'+d,r)}var n=(await c.keys()).length;"
            + "ayni=n===son?ayni+1:0;son=n;if(n>100&&ayni>=3){EkoApp.hazir();return}}}catch(e){}setTimeout(bak,5000)}"
            + "bak()})()";
    private static final String MEMBER_PATH = "#/uye-sekme";

    private static final String[][] TABS = {
            {"Ana Sayfa", "#/"}, {"Pariteler", "#/pariteler"}, {"Simülasyon", "simulasyon-merkezi.html"},
            {"Sözlük", "ansiklopedi.html#/sozluk"}, {"Üye", MEMBER_PATH}};
    private static final int[] TAB_ICONS = {
            R.drawable.ic_home, R.drawable.ic_parite, R.drawable.ic_sim, R.drawable.ic_sozluk, R.drawable.ic_uye};
    // Adds navigator.share and reports whether the touched area is scrolled to its top.
    private static final String BRIDGE_JS = "(function(){if(window.__eko)return;window.__eko=1;"
            + "if(!navigator.share){navigator.canShare=function(d){return !!d&&!d.files};"
            + "navigator.share=function(d){d=d||{};if(d.files)return Promise.reject(new TypeError('files'));"
            + "EkoApp.share([d.title,d.text,d.url].filter(Boolean).join('\\n'));return Promise.resolve()};}"
            + "document.addEventListener('touchstart',function(e){var n=e.target,top=true;"
            + "while(n&&n.nodeType===1){if(n.scrollTop>0){top=false;break}n=n.parentNode}"
            + "EkoApp.atTop(top)},{capture:true,passive:true});"
            + "document.addEventListener('click',function(e){if(e.target.closest&&e.target.closest("
            + "'button,[role=button],input[type=radio],input[type=checkbox]'))EkoApp.tik()},true);"
            + "var son=0;document.addEventListener('input',function(e){if(e.target.type==='range'&&Date.now()-son>70)"
            + "{son=Date.now();EkoApp.tik()}},true);"
            // A short click sound on the simulation pages, if the member wants it.
            + "if(!window.__ekoSes&&location.pathname.indexOf('/sim/')===0){window.__ekoSes=1;var ac=null;"
            + "document.addEventListener('click',function(e){if(!e.target.closest||!e.target.closest("
            + "'button,[role=button],input[type=radio],input[type=checkbox]')||!EkoApp.sesAcik())return;"
            + "try{ac=ac||new AudioContext();var o=ac.createOscillator(),g=ac.createGain(),t=ac.currentTime;"
            + "o.frequency.value=620;g.gain.setValueAtTime(0.08,t);g.gain.exponentialRampToValueAtTime(0.001,t+0.09);"
            + "o.connect(g);g.connect(ac.destination);o.start(t);o.stop(t+0.1)}catch(x){}},true)}"
            // Keeps the site's search button above the Eko Can button.
            + "var st=document.createElement('style');st.textContent='html:root body header .bar .v3-search"
            + "{bottom:calc(100px + env(safe-area-inset-bottom,0px))!important}';document.head.appendChild(st);"
            // Signed in from the member tab: continue to the member area.
            + "try{if(sessionStorage.getItem('eko_git')&&localStorage.getItem('eko_uye')){"
            + "sessionStorage.removeItem('eko_git');location.replace('/eko-plus/')}}catch(e){}"
            // Files the site builds in the page (CSV, Word, certificate) are handed to the app to save.
            + "function al(w,a){var h=a.href||'';if(!a.hasAttribute('download')||!/^(blob|data):/.test(h))return false;"
            + "var ad=a.getAttribute('download')||'eko-log';w.fetch(h).then(function(r){return r.blob()}).then(function(b){"
            + "var f=new FileReader();f.onload=function(){EkoApp.kaydet(ad,String(f.result).split(',')[1]||'',b.type||'')};"
            + "f.readAsDataURL(b)});return true}"
            + "function kanca(w){try{if(w.__ekoDl)return;var P=w.HTMLAnchorElement.prototype,o=P.click;"
            + "P.click=function(){if(!al(w,this))o.apply(this,arguments)};"
            + "w.document.addEventListener('click',function(e){var a=e.target.closest&&e.target.closest('a[download]');"
            + "if(a&&al(w,a))e.preventDefault()},true);w.__ekoDl=1}catch(e){}}"
            // Once a second: hook same-site frames and report whether a password box is on screen.
            + "function bak(){kanca(window);var docs=[document];document.querySelectorAll('iframe').forEach(function(i){"
            + "try{if(i.contentDocument){kanca(i.contentWindow);docs.push(i.contentDocument)}}catch(e){}});"
            + "var g=docs.some(function(d){return Array.prototype.some.call(d.querySelectorAll('input[type=password]'),"
            + "function(x){return x.getClientRects().length>0&&x.checkVisibility({checkOpacity:true,checkVisibilityCSS:true})})});"
            + "EkoApp.gizli(g)}try{kanca(window)}catch(e){}setInterval(function(){try{bak()}catch(e){}},1000)})()";

    // The site keeps the session in localStorage until the member signs out.
    private static final String MEMBER_JS = "(function(){if(localStorage.getItem('eko_uye')){"
            + "location.href='/eko-plus/';return 'git'}if(window.EkoUye){sessionStorage.setItem('eko_git','1');"
            + "EkoUye.openAuth('in');return 'ok'}return 'yok'})()";

    // Page text from the top of the screen downwards, or the selected text.
    private static final String READ_JS = "(function(){var s=String(getSelection()).trim();if(s)return s;"
            + "var out=[],n=0;document.querySelectorAll('h1,h2,h3,h4,p,li').forEach(function(e){"
            + "if(n>12000||e.closest('header,nav,footer,.dm,.uye-box,.uye-ov,li p'))return;"
            + "var r=e.getBoundingClientRect();if(!r.width||r.bottom<90||getComputedStyle(e).visibility==='hidden')return;"
            + "var t=e.innerText.trim();if(t){out.push(t);n+=t.length}});return out.join('. ')})()";

    // Term list for the morning notification.
    private static final String TERMS_JS = "(function(){try{return EKO_TERMS().map(function(x){return [x.t,x.d||'']})}"
            + "catch(e){return []}})()";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        web = new WebView(this);
        refresh = new SwipeRefreshLayout(this);
        // Without an explicit size the WebView wraps its content and the page sees a 0px tall screen.
        refresh.addView(web, new ViewGroup.LayoutParams(-1, -1));
        refresh.setOnChildScrollUpCallback((parent, child) -> !pageAtTop || web.getScrollY() > 0);
        refresh.setOnRefreshListener(() -> {
            if (failedUrl != null) retryPage();
            else web.reload();
        });
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        FrameLayout area = new FrameLayout(this);
        area.addView(refresh);
        noData = new TextView(this);
        noData.setText("Pariteler canlı veridir.\nGörmek için internete bağlanın.\n\nTekrar denemek için dokunun.");
        noData.setTextColor(0xFFF0DCB4);
        noData.setTextSize(17);
        noData.setGravity(Gravity.CENTER);
        noData.setBackgroundColor(getColor(R.color.bar));
        noData.setClickable(true);
        noData.setVisibility(View.GONE);
        noData.setOnClickListener(v -> {
            if (!online()) return;
            web.reload();
            noData.setVisibility(View.GONE);
        });
        area.addView(noData);
        bell = floating(R.drawable.ic_zil, "Bildirim tercihleri", Gravity.TOP | Gravity.END, 62);
        bell.setOnClickListener(v -> askTopics());
        area.addView(bell);
        rotate = floating(R.drawable.ic_dondur, "Yatay tam ekran", Gravity.BOTTOM | Gravity.START, 16);
        rotate.setOnClickListener(v -> setFullscreen(!fullscreen));
        area.addView(rotate);
        speak = floating(R.drawable.ic_ses, "Sesli oku", Gravity.BOTTOM | Gravity.START, 16);
        speak.setOnClickListener(v -> toggleReading());
        area.addView(speak);
        list = floating(R.drawable.ic_liste, "Okuma listesi", Gravity.TOP | Gravity.END, 62);
        list.setOnClickListener(v -> showList());
        area.addView(list);
        tool = toolButton();
        area.addView(tool);
        resume = resumeButton();
        area.addView(resume);
        sensors = getSystemService(SensorManager.class);
        page.addView(area, new LinearLayout.LayoutParams(-1, 0, 1));
        bar = tabBar();
        page.addView(bar, new LinearLayout.LayoutParams(-1, dp(60)));
        root.addView(page);

        if (state == null) showSplash(root);

        setContentView(root);

        // Android 15+ draws edge to edge: keep the page clear of the system bars and keyboard.
        if (Build.VERSION.SDK_INT >= 35) {
            page.setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(i.left, i.top, i.right, i.bottom);
                if (!fullscreen) bar.setVisibility(insets.isVisible(WindowInsets.Type.ime()) ? View.GONE : View.VISIBLE);
                return WindowInsets.CONSUMED;
            });
        }

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);

        web.addJavascriptInterface(new Bridge(), "EkoApp");

        web.setWebViewClient(new WebViewClient() {
            // Also called for in-page (#/...) navigation.
            @Override
            public void doUpdateVisitedHistory(WebView v, String url, boolean reload) {
                updateChrome(url);
            }

            @Override
            public void onPageStarted(WebView v, String url, android.graphics.Bitmap icon) {
                stowButtons(true);
                v.postDelayed(() -> stowButtons(false), 3000);
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                stowButtons(false);
                if (failedUrl == null) {
                    v.evaluateJavascript(BRIDGE_JS, null);
                    if (pendingMember) {
                        pendingMember = false;
                        v.evaluateJavascript(MEMBER_JS, null);
                    }
                    applyDownloadRule();
                    v.evaluateJavascript(OFFLINE_JS, null);
                    applyImport();
                    v.postDelayed(MainActivity.this::saveTerms, 3000);
                }
                refresh.setRefreshing(false);
                loadingUrl = null;
                pageReady = true;
                hideSplashWhenReady();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (isOurs(u)) {
                    failedUrl = null;
                    return false;
                }
                openOutside(u);
                return true;
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (!r.isForMainFrame()) return;
                // A passing network fault often clears at once: try one more time before giving up.
                long now = SystemClock.elapsedRealtime();
                if (now - lastRetry > 15000) {
                    lastRetry = now;
                    String again = r.getUrl().toString();
                    v.postDelayed(() -> v.loadUrl(again), 600);
                    return;
                }
                loadingUrl = null;
                refresh.setRefreshing(false);
                failedUrl = r.getUrl().toString();
                v.loadDataWithBaseURL(null, OFFLINE_HTML, "text/html", "utf-8", null);
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                try {
                    startActivityForResult(p.createIntent(), 1);
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }
        });

        web.setDownloadListener((url, ua, cd, type, len) -> openOutside(Uri.parse(url)));

        if (state == null || web.restoreState(state) == null) load(getIntent());
        if (state == null && getResources().getBoolean(R.bool.self_update)) checkForUpdate();
        setUpNotifications();
    }

    private static final String OFFLINE_HTML = "<meta name=viewport content='width=device-width,initial-scale=1'>"
            + "<body style='background:#08131F;color:#fff;font-family:sans-serif;text-align:center;padding:30vh 24px 0'>"
            + "<h2>İnternet bağlantısı yok</h2><p>Bağlantınızı kontrol edip tekrar deneyin.</p>"
            + "<button onclick='EkoApp.retry()' style='padding:14px 32px;border:0;border-radius:24px;"
            + "background:#C9A35F;font-size:16px'>Tekrar dene</button></body>";

    private class Bridge {
        @JavascriptInterface
        public void share(String text) {
            runOnUiThread(() -> startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                    .setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Paylaş")));
        }

        @JavascriptInterface
        public void atTop(boolean top) {
            pageAtTop = top;
        }

        @JavascriptInterface
        public void tik() {
            runOnUiThread(() -> web.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP));
        }

        @JavascriptInterface
        public void kaydet(String name, String base64, String type) {
            if (base64.length() > 30_000_000) return;
            runOnUiThread(() -> {
                if (name.endsWith(".ics") && Takvim.fromFile(MainActivity.this,
                        new String(Base64.decode(base64, Base64.DEFAULT), java.nio.charset.StandardCharsets.UTF_8))) {
                    return;
                }
                saveFile(name, base64, type);
            });
        }

        // Blocks screenshots and the recent-apps preview while a password box is visible.
        @JavascriptInterface
        public void gizli(boolean hide) {
            runOnUiThread(() -> {
                if (hide == secure) return;
                secure = hide;
                if (hide) getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            });
        }

        @JavascriptInterface
        public boolean sesAcik() {
            return getSharedPreferences("bildirim", MODE_PRIVATE).getBoolean("ses", true);
        }

        // Answer to the size question asked by the offline package dialog.
        @JavascriptInterface
        public void paket(int files, int megabytes) {
            runOnUiThread(() -> showPackage(files, megabytes));
        }

        @JavascriptInterface
        public void hazir() {
            runOnUiThread(() -> {
                SharedPreferences prefs = getSharedPreferences("uygulama", MODE_PRIVATE);
                if (prefs.getBoolean("cevrimdisi", false)) return;
                prefs.edit().putBoolean("cevrimdisi", true).apply();
                toast("Eko-Log artık internet olmadan da açılıyor.");
            });
        }

        @JavascriptInterface
        public void retry() {
            runOnUiThread(MainActivity.this::retryPage);
        }
    }

    private void retryPage() {
        if (failedUrl == null) return;
        String url = failedUrl;
        failedUrl = null;
        pageAtTop = true;
        web.loadUrl(url);
    }

    // The animated opening screen lives in assets, so it plays without waiting for the network.
    private void showSplash(FrameLayout root) {
        WebView view = new WebView(this);
        view.setBackgroundColor(0xFF0B1220);
        view.getSettings().setJavaScriptEnabled(true);
        try (InputStream page = getAssets().open("acilis.html");
             InputStream logo = getResources().openRawResource(R.drawable.logo)) {
            String html = new Scanner(page, "UTF-8").useDelimiter("\\A").next();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = logo.read(buffer)) > 0; ) bytes.write(buffer, 0, n);
            html = html.replace("__LOGO__",
                    "data:image/png;base64," + Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP));
            view.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
        } catch (Exception e) {
            return;
        }
        view.setOnTouchListener((v, event) -> true);
        // The three seconds start when the animation is on screen, not while it is still loading.
        view.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String url) {
                v.postDelayed(() -> {
                    animationDone = true;
                    hideSplashWhenReady();
                }, 3000);
            }
        });
        // Before Android 15 the system bars are separate: give them the splash colours.
        getWindow().setStatusBarColor(0xFF23111D);
        getWindow().setNavigationBarColor(0xFF090F1D);
        splash = view;
        root.addView(view);
        view.postDelayed(this::hideSplash, 8000);
    }

    private void hideSplashWhenReady() {
        if (animationDone && pageReady) hideSplash();
    }

    private void hideSplash() {
        if (splash == null) return;
        View view = splash;
        splash = null;
        getWindow().setStatusBarColor(getColor(R.color.bar));
        getWindow().setNavigationBarColor(getColor(R.color.bar));
        view.animate().alpha(0f).setDuration(450).withEndAction(() -> view.setVisibility(View.GONE));
    }

    // Reads {"versionCode": 4, "url": "https://..."} from the site. A missing file means no update.
    private void checkForUpdate() {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(HOME + "app-version.json").openConnection();
                c.setConnectTimeout(5000);
                c.setReadTimeout(5000);
                c.setUseCaches(false);
                if (c.getResponseCode() != 200) return;
                JSONObject o;
                try (InputStream in = c.getInputStream()) {
                    o = new JSONObject(new Scanner(in, "UTF-8").useDelimiter("\\A").next());
                }
                long mine = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
                Uri link = Uri.parse(o.getString("url"));
                if (o.getInt("versionCode") <= mine || !"https".equals(link.getScheme())) return;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    new AlertDialog.Builder(this)
                            .setMessage("Uygulamanın yeni sürümü hazır.")
                            .setPositiveButton("İndir", (d, w) -> openOutside(link))
                            .setNegativeButton("Sonra", null)
                            .show();
                });
            } catch (Exception ignored) { }
        }).start();
    }

    private void setUpNotifications() {
        createTopicChannels();
        Terim.schedule(this);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2);
        }
        applyTopics();
        // Pick up categories added or removed from the send page.
        new Thread(() -> {
            if (Turler.refresh(this)) runOnUiThread(() -> {
                createTopicChannels();
                applyTopics();
            });
        }).start();
    }

    private void applyTopics() {
        SharedPreferences prefs = getSharedPreferences("bildirim", MODE_PRIVATE);
        for (String[] t : Turler.list(this)) {
            // With quiet hours on, the app takes the silent copy of each topic and decides when to show it.
            boolean on = prefs.getBoolean(t[0], true), quiet = Sessiz.enabled(this);
            if (on && !quiet) FirebaseMessaging.getInstance().subscribeToTopic(t[0]);
            else FirebaseMessaging.getInstance().unsubscribeFromTopic(t[0]);
            if (on && quiet) FirebaseMessaging.getInstance().subscribeToTopic(Sessiz.PREFIX + t[0]);
            else FirebaseMessaging.getInstance().unsubscribeFromTopic(Sessiz.PREFIX + t[0]);
        }
    }

    private void askTopics() {
        SharedPreferences prefs = getSharedPreferences("bildirim", MODE_PRIVATE);
        // The last row is the morning term, which the phone schedules itself.
        List<String[]> topics = Turler.list(this);
        int last = topics.size();
        String[] labels = new String[last + 4];
        boolean[] chosen = new boolean[last + 4];
        labels[last + 2] = "Simülasyon sesleri";
        chosen[last + 2] = prefs.getBoolean("ses", true);
        labels[last + 3] = "Sessiz saatler (bildirimler sonra özet gelir)";
        chosen[last + 3] = Sessiz.enabled(this);
        labels[last + 1] = "Sallayınca rastgele terim";
        chosen[last + 1] = prefs.getBoolean("salla", true);
        labels[last] = "Her sabah Günün Terimi";
        chosen[last] = prefs.getBoolean("terim", true);
        for (int i = 0; i < last; i++) {
            labels[i] = topics.get(i)[1];
            chosen[i] = prefs.getBoolean(topics.get(i)[0], true);
        }
        new AlertDialog.Builder(this)
                .setTitle("Bildirim ve uygulama tercihleri")
                .setMultiChoiceItems(labels, chosen, (d, i, on) -> chosen[i] = on)
                .setPositiveButton("Kaydet", (d, w) -> {
                    SharedPreferences.Editor edit = prefs.edit();
                    for (int i = 0; i < last; i++) edit.putBoolean(topics.get(i)[0], chosen[i]);
                    edit.putBoolean("terim", chosen[last]);
                    edit.putBoolean("salla", chosen[last + 1]);
                    edit.putBoolean("ses", chosen[last + 2]);
                    boolean wasQuiet = Sessiz.enabled(this);
                    edit.putBoolean("sessiz", chosen[last + 3]);
                    edit.apply();
                    applyTopics();
                    if (chosen[last + 3] && !wasQuiet) askQuietHours();
                    if (!chosen[last + 3] && wasQuiet) Sessiz.flush(this);
                })
                .setNegativeButton("Vazgeç", null)
                .setNeutralButton("Diğer", (d, w) -> showMore())
                .show();
    }

    private void showMore() {
        String[] items = {"Sessiz saatleri ayarla", "Çevrimdışı paket", "Çalışmamı yedekle / paylaş",
                "Yedekten geri yükle", "Bekleme ekranını ayarla", "Hata bildir"};
        new AlertDialog.Builder(this)
                .setItems(items, (d, i) -> {
                    if (i == 0) askQuietHours();
                    else if (i == 1) askPackageSize();
                    else if (i == 2) backup();
                    else if (i == 3) pickBackup();
                    else if (i == 4) openStandbySettings();
                    else reportProblem();
                })
                .setNegativeButton("Kapat", null)
                .show();
    }

    // Start hour first, then end hour. Saving also switches quiet hours on.
    private void askQuietHours() {
        SharedPreferences prefs = getSharedPreferences("bildirim", MODE_PRIVATE);
        new TimePickerDialog(this, (a, from, m1) -> {
            TimePickerDialog end = new TimePickerDialog(this, (b, to, m2) -> {
                prefs.edit().putInt("sessiz_bas", from).putInt("sessiz_bit", to).putBoolean("sessiz", true).apply();
                applyTopics();
                toast("Sessiz saatler: " + from + ":00 - " + to + ":00");
            }, prefs.getInt("sessiz_bit", 8), 0, true);
            end.setTitle("Sessizlik bitişi (yalnızca saat)");
            end.show();
            toast("Şimdi bitiş saatini seçin.");
        }, prefs.getInt("sessiz_bas", 23), 0, true).show();
        toast("Sessizlik başlangıç saatini seçin.");
    }

    private void askPackageSize() {
        if (failedUrl != null) return;
        web.evaluateJavascript("(async function(){var n=0,mb=0;try{for(var k of await caches.keys())"
                + "if(/^ekolog-v[0-9]+$/.test(k))n+=(await (await caches.open(k)).keys()).length;"
                + "mb=Math.round((await navigator.storage.estimate()).usage/1048576)}catch(e){}EkoApp.paket(n,mb)})()", null);
    }

    private void showPackage(int files, int megabytes) {
        if (isFinishing() || isDestroyed()) return;
        SharedPreferences prefs = getSharedPreferences("uygulama", MODE_PRIVATE);
        String[] modes = {"Her zaman indir", "Yalnızca Wi-Fi ve şarjdayken", "Toplu indirme yapma"};
        int[] chosen = {prefs.getInt("indirme", 0)};
        new AlertDialog.Builder(this)
                .setTitle(files + " dosya, yaklaşık " + megabytes + " MB")
                .setSingleChoiceItems(modes, chosen[0], (d, i) -> chosen[0] = i)
                .setPositiveButton("Kaydet", (d, w) -> {
                    prefs.edit().putInt("indirme", chosen[0]).apply();
                    applyDownloadRule();
                })
                .setNeutralButton("İndirileni sil", (d, w) -> {
                    prefs.edit().putInt("indirme", 2).putBoolean("cevrimdisi", false).apply();
                    applyDownloadRule();
                    web.evaluateJavascript("caches.keys().then(function(a){a.forEach(function(k){"
                            + "if(/^ekolog-v[0-9]+$/.test(k))caches.delete(k)})})", null);
                    toast("Silindi. Toplu indirme kapatıldı.");
                })
                .setNegativeButton("Kapat", null)
                .show();
    }

    // The site's service worker skips its bulk download while this mark is present.
    private void applyDownloadRule() {
        String url = web.getUrl();
        if (url == null || !url.startsWith(HOME)) return;
        int mode = getSharedPreferences("uygulama", MODE_PRIVATE).getInt("indirme", 0);
        boolean allowed = mode == 0 || (mode == 1 && unmetered() && charging());
        web.evaluateJavascript("if(window.caches)caches.open('eko-ayar').then(function(c){return "
                + (allowed ? "c.delete('/__indirme-dur')" : "c.put('/__indirme-dur',new Response('1'))") + "})", null);
    }

    private boolean unmetered() {
        ConnectivityManager manager = getSystemService(ConnectivityManager.class);
        return manager.getActiveNetwork() != null && !manager.isActiveNetworkMetered();
    }

    private boolean charging() {
        return getSystemService(BatteryManager.class).isCharging();
    }

    private void pickBackup() {
        startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("*/*"), 3);
    }

    // Each page offers its own tool, named on the button.
    private void updateTool(String path) {
        toolPath = path;
        String label = null;
        int icon = 0;
        if (path.startsWith("ansiklopedi.html")) {
            label = "Kameradan terim tara";
            icon = R.drawable.ic_tara;
        } else if (path.equals("simulasyon-merkezi.html")) {
            label = "QR ile rol dağıt";
            icon = R.drawable.ic_qr;
        } else if (path.startsWith("meslek.html") || path.startsWith("#/meslek")) {
            label = "Mülakat kaydı";
            icon = R.drawable.ic_mik;
        } else if (path.startsWith("eko-plus")) {
            label = "Kayıt ve yedek";
            icon = R.drawable.ic_yedek;
        } else if (path.equals("kalkinma/") || path.equals("kalkinma/index.html")) {
            label = "Bulunduğum il";
            icon = R.drawable.ic_il;
        }
        tool.setVisibility(label == null ? View.GONE : View.VISIBLE);
        if (label == null) return;
        tool.setImageResource(icon);
        tool.setContentDescription(label);
        // Under the reading list button where that one is shown.
        FrameLayout.LayoutParams place = (FrameLayout.LayoutParams) tool.getLayoutParams();
        place.topMargin = dp(list.getVisibility() == View.VISIBLE ? 114 : 62);
        // A small round button, centred under the reading list button.
        tool.setLayoutParams(place);
    }

    private void useTool() {
        if (toolPath.startsWith("ansiklopedi.html")) startActivity(new Intent(this, Tara.class));
        else if (toolPath.startsWith("simulasyon")) startActivity(new Intent(this, Roller.class));
        else if (toolPath.startsWith("kalkinma")) openProvince();
        else if (!toolPath.startsWith("eko-plus")) startActivity(new Intent(this, Kayit.class));
        else {
            String[] items = {"Pitch / mülakat kaydı", "Çalışmamı yedekle / paylaş", "Yedekten geri yükle"};
            new AlertDialog.Builder(this)
                    .setItems(items, (d, i) -> {
                        if (i == 0) startActivity(new Intent(this, Kayit.class));
                        else if (i == 1) backup();
                        else pickBackup();
                    })
                    .setNegativeButton("Kapat", null)
                    .show();
        }
    }

    private ImageView toolButton() {
        ImageView v = floating(R.drawable.ic_tara, "Sayfa aracı", Gravity.TOP | Gravity.END, 62);
        v.setPadding(dp(9), dp(9), dp(9), dp(9));
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) v.getLayoutParams();
        p.width = dp(38);
        p.height = dp(38);
        p.setMarginEnd(dp(19));
        v.setLayoutParams(p);
        v.setOnClickListener(x -> useTool());
        // A long press names the tool.
        v.setOnLongClickListener(x -> {
            toast(String.valueOf(v.getContentDescription()));
            return true;
        });
        return v;
    }

    // Floating buttons are moved off screen while a page is opening, so its loading screen stays clean.
    private void stowButtons(boolean stow) {
        for (View v : new View[]{bell, rotate, speak, list, tool, resume}) {
            if (v != null) v.setTranslationY(stow ? dp(4000) : 0);
        }
    }

    private void openStandbySettings() {
        try {
            startActivity(new Intent(Settings.ACTION_DREAM_SETTINGS));
            toast("Listeden Eko-Log'u seçin.");
        } catch (Exception e) {
            toast("Bu telefonda bekleme ekranı ayarı bulunamadı.");
        }
    }

    private void backup() {
        String url = web.getUrl();
        if (failedUrl != null || url == null || !url.startsWith(HOME)) {
            toast("Önce bir sayfanın açılmasını bekleyin.");
            return;
        }
        web.evaluateJavascript(Yedek.COLLECT_JS, json -> {
            try {
                String site = new org.json.JSONArray("[" + json + "]").getString(0);
                byte[] data = Yedek.build(this, new JSONObject(site))
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8);
                String name = "eko-log-yedek-" + new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        .format(new java.util.Date()) + ".ekolog";
                new AlertDialog.Builder(this)
                        .setTitle("Yedek hazır")
                        .setMessage("Google Drive'a koymak için Kaydet deyip açılan ekranda Drive'ı seçin.")
                        .setPositiveButton("Kaydet", (d, w) -> saveFile(name,
                                Base64.encodeToString(data, Base64.NO_WRAP), "application/octet-stream"))
                        .setNeutralButton("Paylaş", (d, w) -> shareBackup(name, data))
                        .setNegativeButton("Vazgeç", null)
                        .show();
            } catch (Exception e) {
                toast("Yedek hazırlanamadı.");
            }
        });
    }

    private void shareBackup(String name, byte[] data) {
        try {
            File folder = new File(getCacheDir(), "paylas");
            folder.mkdirs();
            File file = new File(folder, name);
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {
                out.write(data);
            }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".dosya", file);
            startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("application/vnd.ekolog")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION), "Paylaş"));
        } catch (Exception e) {
            toast("Dosya paylaşılamadı.");
        }
    }

    // Nothing is changed until the member confirms.
    private void readBackup(Uri source) {
        try (InputStream in = getContentResolver().openInputStream(source)) {
            ByteArrayOutputStream data = new ByteArrayOutputStream();
            byte[] part = new byte[8192];
            for (int n; (n = in.read(part)) > 0; ) {
                data.write(part, 0, n);
                if (data.size() > 3_000_000) throw new Exception("big");
            }
            JSONObject file = new JSONObject(data.toString("UTF-8"));
            if (file.getInt("ekolog") != 1) throw new Exception("version");
            new AlertDialog.Builder(this)
                    .setTitle("Yedek yüklensin mi?")
                    .setMessage(file.optString("tarih") + " tarihli dosya. Aynı adlı kayıtlarınızın üzerine yazılır. "
                            + "Yalnızca güvendiğiniz birinden gelen dosyayı yükleyin.")
                    .setPositiveButton("Yükle", (d, w) -> {
                        pendingImport = file;
                        applyImport();
                    })
                    .setNegativeButton("Vazgeç", null)
                    .show();
        } catch (Exception e) {
            toast("Bu dosya Eko-Log yedeği değil ya da okunamadı.");
        }
    }

    private void applyImport() {
        String url = web.getUrl();
        if (pendingImport == null || failedUrl != null || url == null || !url.startsWith(HOME)) return;
        JSONObject file = pendingImport;
        pendingImport = null;
        web.evaluateJavascript(Yedek.apply(this, file), null);
        applyTopics();
        toast("Yedek yüklendi.");
    }

    private void openProvince() {
        if (checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.ACCESS_COARSE_LOCATION"}, 3);
            return;
        }
        toast("Konumunuza bakılıyor...");
        Konum.province(this, slug -> {
            if (isFinishing() || isDestroyed()) return;
            if (slug == null) toast("İl bulunamadı, listeden seçin.");
            failedUrl = null;
            web.loadUrl(HOME + "kalkinma/" + (slug == null ? "" : "il-" + slug + ".html"));
        });
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] names, int[] results) {
        if (req != 3) return;
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) openProvince();
        else toast("Konum izni verilmedi. İli Kalkınma sayfasından seçebilirsiniz.");
    }

    private void saveFile(String name, String base64, String type) {
        try {
            pendingFile = Base64.decode(base64, Base64.DEFAULT);
            String mime = type.split(";")[0].trim();
            Intent save = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType(mime.isEmpty() ? "application/octet-stream" : mime)
                    .putExtra(Intent.EXTRA_TITLE, name.replaceAll("[\\\\/:*?\"<>|]", "-"));
            startActivityForResult(save, 2);
        } catch (Exception e) {
            pendingFile = null;
            toast("Dosya kaydedilemedi.");
        }
    }

    private void openMember() {
        if (failedUrl != null) {
            failedUrl = null;
            pendingMember = true;
            web.loadUrl(HOME);
            return;
        }
        web.evaluateJavascript(MEMBER_JS, result -> {
            if ("\"git\"".equals(result)) refresh.setRefreshing(true);
            if ("\"yok\"".equals(result)) {
                pendingMember = true;
                web.loadUrl(HOME);
            }
        });
    }

    private void reportProblem() {
        String version = "?";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException ignored) { }
        String body = "Sorunu buraya yazın:\n\n\n---\nUygulama: " + version
                + "\nTelefon: " + Build.MANUFACTURER + " " + Build.MODEL
                + "\nAndroid: " + Build.VERSION.RELEASE
                + "\nSayfa: " + web.getUrl();
        Uri mail = Uri.parse("mailto:ekologtopluluk0@gmail.com?subject=" + Uri.encode("Eko-Log uygulama hatası")
                + "&body=" + Uri.encode(body));
        try {
            startActivity(new Intent(Intent.ACTION_SENDTO, mail));
        } catch (Exception e) {
            toast("E-posta uygulaması bulunamadı.");
        }
    }

    private void saveTerms() {
        String url = web.getUrl();
        if (url == null || !url.startsWith(HOME)) return;
        // The dictionary page has the full list; other pages only fill an empty cache.
        if (!url.startsWith(HOME + "ansiklopedi.html") && Terim.file(this).exists()) return;
        web.evaluateJavascript(TERMS_JS, json -> Terim.save(this, json));
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private void toggleReading() {
        if (tts != null && tts.isSpeaking()) {
            stopReading();
            return;
        }
        if (tts == null) {
            tts = new TextToSpeech(this, status -> {
                ttsReady = status == TextToSpeech.SUCCESS
                        && tts.setLanguage(new Locale("tr", "TR")) >= TextToSpeech.LANG_AVAILABLE;
                if (ttsReady) readPage();
                else {
                    toast("Telefonda Türkçe ses paketi bulunamadı.");
                    tts.shutdown();
                    tts = null;
                }
            });
        } else if (ttsReady) {
            readPage();
        }
    }

    private void readPage() {
        web.evaluateJavascript(READ_JS, json -> {
            String text;
            try {
                text = new org.json.JSONArray("[" + json + "]").getString(0);
            } catch (org.json.JSONException e) {
                return;
            }
            if (tts == null || text.isEmpty() || "null".equals(text)) return;
            // The engine accepts a limited length per call, so cut at sentence ends.
            int from = 0, part = 0;
            while (from < text.length()) {
                int to = Math.min(from + 3000, text.length());
                int dot = text.lastIndexOf(". ", to);
                if (to < text.length() && dot > from) to = dot + 1;
                tts.speak(text.substring(from, to), TextToSpeech.QUEUE_ADD, null, "p" + part++);
                from = to;
            }
            toast("Okunuyor. Durdurmak için tekrar dokunun.");
        });
    }

    private void stopReading() {
        if (tts != null) tts.stop();
    }

    @Override
    protected void onStop() {
        stopReading();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }

    // Channels let members also mute a category from the Android settings.
    private void createTopicChannels() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager manager = getSystemService(NotificationManager.class);
        for (String[] t : Turler.list(this)) {
            manager.createNotificationChannel(
                    new NotificationChannel(t[0], t[1], NotificationManager.IMPORTANCE_DEFAULT));
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private ImageView floating(int icon, String label, int gravity, int top) {
        ImageView v = new ImageView(this);
        v.setImageResource(icon);
        v.setContentDescription(label);
        v.setPadding(dp(10), dp(10), dp(10), dp(10));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0xD9101C2C);
        circle.setStroke(dp(1), 0x88D4AA62);
        v.setBackground(circle);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(44), dp(44), gravity);
        p.setMargins(dp(16), dp(top), dp(16), dp(16));
        v.setLayoutParams(p);
        v.setVisibility(View.GONE);
        return v;
    }

    private LinearLayout tabBar() {
        LinearLayout row = new LinearLayout(this);
        row.setBackgroundColor(getColor(R.color.bar));
        for (int i = 0; i < TABS.length; i++) {
            String path = TABS[i][1];
            LinearLayout tab = new LinearLayout(this);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER);
            ImageView icon = new ImageView(this);
            icon.setImageResource(TAB_ICONS[i]);
            tab.addView(icon, new LinearLayout.LayoutParams(dp(23), dp(23)));
            TextView label = new TextView(this);
            label.setText(TABS[i][0]);
            label.setTextSize(11);
            label.setTextColor(0xFFF0DCB4);
            label.setGravity(Gravity.CENTER);
            tab.addView(label, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, -2));
            tab.setContentDescription(TABS[i][0]);
            tab.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (MEMBER_PATH.equals(path)) {
                    openMember();
                    return;
                }
                openTab(HOME + path);
            });
            row.addView(tab, new LinearLayout.LayoutParams(0, -1, 1));
        }
        return row;
    }

    // A tab that has to download a page shows a spinner, and tapping it again does not start over.
    private void openTab(String url) {
        long now = SystemClock.elapsedRealtime();
        if (url.equals(loadingUrl) && now - loadingSince < 10000) return;
        String current = web.getUrl();
        if (failedUrl != null || current == null || !withoutHash(current).equals(withoutHash(url))) {
            loadingUrl = url;
            loadingSince = now;
            refresh.setRefreshing(true);
        }
        failedUrl = null;
        pageAtTop = true;
        web.loadUrl(url);
    }

    private static String withoutHash(String url) {
        int i = url.indexOf('#');
        return i < 0 ? url : url.substring(0, i);
    }

    // Highlights the current tab and shows the page-specific buttons.
    private void updateChrome(String url) {
        if (url == null || !url.startsWith(HOME) || bar == null) return;
        String path = url.substring(HOME.length());
        int active = -1;
        if (path.isEmpty() || path.equals("#/") || path.equals("index.html")) active = 0;
        else if (path.startsWith("#/parite")) active = 1;
        else if (path.startsWith("simulasyon") || path.startsWith("sim/")) active = 2;
        else if (path.startsWith("ansiklopedi.html")) active = 3;
        else if (path.startsWith("eko-plus")) active = 4;
        for (int i = 0; i < bar.getChildCount(); i++) bar.getChildAt(i).setAlpha(i == active ? 1f : 0.45f);
        bell.setVisibility(active == 0 ? View.VISIBLE : View.GONE);
        boolean wide = path.startsWith("ticaret-yollari") || path.startsWith("futbol-veri")
                || path.startsWith("sim/") || path.startsWith("simulasyon-merkezi.html#/");
        if (!wide && fullscreen) setFullscreen(false);
        rotate.setVisibility(wide ? View.VISIBLE : View.GONE);
        boolean reading = path.matches("(ansiklopedi\\.html|#/(yayin|gazete|dergi|makale|meslek|kavram|arsiv|iktisatci)).*");
        speak.setVisibility(reading ? View.VISIBLE : View.GONE);
        list.setVisibility(reading || active == 0 ? View.VISIBLE : View.GONE);
        // Below the bell on the home page, in its place elsewhere.
        FrameLayout.LayoutParams place = (FrameLayout.LayoutParams) list.getLayoutParams();
        place.topMargin = dp(active == 0 ? 114 : 62);
        list.setLayoutParams(place);
        updateTool(path);
        updateResume(path);
        stopReading();
        // The screen stays awake during simulations and long articles.
        if (path.matches("(sim/|simulasyon-merkezi\\.html#/|a-grubu/|#/yayin|#/makale).*")) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        noData.setVisibility(path.startsWith("#/parite") && !online() ? View.VISIBLE : View.GONE);
    }

    private boolean online() {
        ConnectivityManager cm = getSystemService(ConnectivityManager.class);
        NetworkCapabilities n = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return n != null && n.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    @SuppressWarnings("deprecation")
    private void setFullscreen(boolean on) {
        fullscreen = on;
        setRequestedOrientation(on ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        bar.setVisibility(on ? View.GONE : View.VISIBLE);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c == null) return;
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            if (on) c.hide(WindowInsets.Type.systemBars());
            else c.show(WindowInsets.Type.systemBars());
        } else {
            getWindow().getDecorView().setSystemUiVisibility(on ? View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY : 0);
        }
    }

    private boolean isOurs(Uri u) {
        return "https".equals(u.getScheme()) && "eko-log.com.tr".equals(u.getHost());
    }

    private void load(Intent intent) {
        String words = intent.getStringExtra("ara");
        if (words != null) {
            search(words);
            return;
        }
        Uri u = intent.getData();
        // A .ekolog file opened from another app.
        if (u != null && "content".equals(u.getScheme())) {
            intent.setData(null);
            if (web.getUrl() == null) web.loadUrl(HOME);
            readBackup(u);
            return;
        }
        String extra = intent.getStringExtra("url");
        if (u == null && extra != null) u = Uri.parse(extra);
        String target = u != null && isOurs(u) ? u.toString() : HOME;
        if (target.equals(HOME + MEMBER_PATH)) {
            pendingMember = true;
            target = HOME;
        }
        web.loadUrl(target);
    }

    private void openOutside(Uri u) {
        String scheme = u.getScheme();
        if (!("https".equals(scheme) || "http".equals(scheme) || "mailto".equals(scheme)
                || "tel".equals(scheme) || "whatsapp".equals(scheme))) return;
        if (Takvim.fromLink(this, u)) return;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, u));
        } catch (Exception ignored) { }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.getData() != null || intent.getStringExtra("url") != null
                || intent.getStringExtra("ara") != null) load(intent);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == 2) {
            byte[] bytes = pendingFile;
            pendingFile = null;
            if (res != RESULT_OK || data == null || data.getData() == null || bytes == null) return;
            try (java.io.OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                out.write(bytes);
                toast("Dosya kaydedildi.");
            } catch (Exception e) {
                toast("Dosya kaydedilemedi.");
            }
            return;
        }
        if (req == 3) {
            if (res == RESULT_OK && data != null && data.getData() != null) readBackup(data.getData());
            return;
        }
        if (req == 1 && fileCallback != null) {
            fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
            fileCallback = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (fullscreen) setFullscreen(false);
        else if (failedUrl != null) super.onBackPressed();
        else if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    // Looks the words up in the site's dictionary once that page is ready.
    private void search(String words) {
        if (words.length() > 80) words = words.substring(0, 80);
        failedUrl = null;
        pageAtTop = true;
        web.loadUrl(HOME + "ansiklopedi.html#/sozluk");
        fillSearch(JSONObject.quote(words), 40);
    }

    private void fillSearch(String quoted, int tries) {
        web.postDelayed(() -> web.evaluateJavascript("(function(){var q=document.getElementById('szq');"
                + "if(location.pathname!=='/ansiklopedi.html'||!q||!q.oninput)return 0;location.hash='#/sozluk';"
                + "q.value=" + quoted + ";q.dispatchEvent(new Event('input'));return 1})()", result -> {
            if (!"1".equals(result) && tries > 1 && failedUrl == null) fillSearch(quoted, tries - 1);
        }), 300);
    }

    private void showList() {
        org.json.JSONArray items = Liste.all(this);
        String[] titles = new String[items.length()];
        for (int i = 0; i < titles.length; i++) titles[i] = items.optJSONObject(i).optString("t");
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Okuma listesi")
                .setPositiveButton("Bu sayfayı ekle", (d, w) -> {
                    Liste.add(this, web.getTitle(), web.getUrl());
                    toast("Okuma listesine eklendi.");
                })
                .setNegativeButton("Kapat", null);
        if (titles.length == 0) {
            b.setMessage("Liste boş. Başka bir uygulamada Paylaş > Okuma listesine ekle diyebilir "
                    + "ya da bu sayfayı ekleyebilirsiniz.");
        } else {
            b.setItems(titles, (d, i) -> openSaved(items.optJSONObject(i)));
        }
        AlertDialog dialog = b.create();
        dialog.show();
        if (titles.length == 0) return;
        toast("Silmek için basılı tutun.");
        dialog.getListView().setOnItemLongClickListener((parent, view, i, id) -> {
            Liste.remove(this, i);
            dialog.dismiss();
            showList();
            return true;
        });
    }

    private void openSaved(JSONObject item) {
        Uri u = Uri.parse(item.optString("u"));
        if (item.optString("u").isEmpty()) {
            new AlertDialog.Builder(this).setMessage(item.optString("t")).setPositiveButton("Kapat", null).show();
        } else if (isOurs(u)) {
            failedUrl = null;
            web.loadUrl(u.toString());
        } else {
            openOutside(u);
        }
    }

    private TextView resumeButton() {
        TextView v = new TextView(this);
        v.setTextColor(0xFFF0DCB4);
        v.setTextSize(14);
        v.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(24));
        shape.setColor(0xF2101C2C);
        shape.setStroke(dp(1), 0x88D4AA62);
        v.setBackground(shape);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        p.setMargins(dp(16), 0, dp(16), dp(16));
        v.setLayoutParams(p);
        v.setVisibility(View.GONE);
        v.setOnClickListener(x -> {
            String last = getSharedPreferences("uygulama", MODE_PRIVATE).getString("son_sim", null);
            if (last != null) web.loadUrl(HOME + "sim/" + last + ".html");
        });
        return v;
    }

    // Remembers the last simulation and offers it again on the simulation centre.
    private void updateResume(String path) {
        SharedPreferences prefs = getSharedPreferences("uygulama", MODE_PRIVATE);
        for (String[] sim : SIMS) {
            if (path.startsWith("sim/" + sim[0] + ".html")) prefs.edit().putString("son_sim", sim[0]).apply();
        }
        String last = prefs.getString("son_sim", null);
        resume.setVisibility(View.GONE);
        if (!path.startsWith("simulasyon-merkezi.html")) return;
        for (String[] sim : SIMS) {
            if (sim[0].equals(last)) {
                resume.setText("\u25B6 Devam et: " + sim[1]);
                resume.setVisibility(View.VISIBLE);
            }
        }
    }

    // On reading pages the volume keys turn the page, unless something is playing.
    private boolean volumeScrolls(int key) {
        return (key == KeyEvent.KEYCODE_VOLUME_UP || key == KeyEvent.KEYCODE_VOLUME_DOWN)
                && splash == null && speak.getVisibility() == View.VISIBLE
                && (tts == null || !tts.isSpeaking())
                && !getSystemService(AudioManager.class).isMusicActive();
    }

    @Override
    public boolean onKeyDown(int key, KeyEvent event) {
        if (!volumeScrolls(key)) return super.onKeyDown(key, event);
        web.evaluateJavascript("window.scrollBy({top:" + (key == KeyEvent.KEYCODE_VOLUME_DOWN ? "" : "-")
                + "innerHeight*0.8,behavior:'smooth'})", null);
        return true;
    }

    @Override
    public boolean onKeyUp(int key, KeyEvent event) {
        return volumeScrolls(key) || super.onKeyUp(key, event);
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyDownloadRule();
        Sensor motion = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (motion != null) sensors.registerListener(this, motion, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        sensors.unregisterListener(this);
        super.onPause();
    }

    // Two sharp movements within half a second count as a shake, on the home and dictionary pages.
    @Override
    public void onSensorChanged(SensorEvent e) {
        float x = e.values[0], y = e.values[1], z = e.values[2];
        if (Math.sqrt(x * x + y * y + z * z) < 2.3 * SensorManager.GRAVITY_EARTH) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastShake < 2000) return;
        if (now - firstShake > 500) {
            firstShake = now;
        } else if (now - firstShake > 80) {
            lastShake = now;
            randomTerm();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    private void randomTerm() {
        String url = web.getUrl();
        if (splash != null || url == null || !getSharedPreferences("bildirim", MODE_PRIVATE).getBoolean("salla", true)) {
            return;
        }
        if (bell.getVisibility() != View.VISIBLE && !url.startsWith(HOME + "ansiklopedi.html")) return;
        if (shakeDialog != null && shakeDialog.isShowing()) shakeDialog.dismiss();
        String[] term = Terim.random(this);
        if (term == null) return;
        web.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        shakeDialog = new AlertDialog.Builder(this)
                .setTitle(term[0])
                .setMessage(term[1])
                .setPositiveButton("Sözlükte aç", (d, w) -> search(term[0]))
                .setNegativeButton("Kapat", null)
                .show();
    }
}
