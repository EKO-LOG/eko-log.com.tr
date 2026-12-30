package tr.com.ekolog.app;

import android.app.Activity;
import android.app.AlertDialog;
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

public class MainActivity extends Activity {
    private static final String HOME = "https://eko-log.com.tr/";
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private SwipeRefreshLayout refresh;
    private View splash;
    private boolean animationDone;
    private boolean pageReady;
    private volatile boolean pageAtTop = true;
    private String failedUrl;
    private LinearLayout bar;
    private ImageView bell, rotate;
    private boolean fullscreen;

    private static final String[][] TABS = {
            {"Ana Sayfa", "#/"}, {"Pariteler", "#/pariteler"}, {"Simülasyon", "simulasyon-merkezi.html"},
            {"Sözlük", "ansiklopedi.html#/sozluk"}, {"Üye", "#/hesap"}};
    private static final int[] TAB_ICONS = {
            R.drawable.ic_home, R.drawable.ic_parite, R.drawable.ic_sim, R.drawable.ic_sozluk, R.drawable.ic_uye};
    // topic id, label shown to the member
    static final String[][] TOPICS = {
            {"duyurular", "Genel duyurular"}, {"gazete", "Diyalog Gazetesi"},
            {"etkinlik", "Etkinlikler"}, {"simulasyon", "Simülasyonlar"}};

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
            + "{son=Date.now();EkoApp.tik()}},true);})()";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        web = new WebView(this);
        refresh = new SwipeRefreshLayout(this);
        refresh.addView(web);
        refresh.setOnChildScrollUpCallback((parent, child) -> !pageAtTop || web.getScrollY() > 0);
        refresh.setOnRefreshListener(() -> {
            if (failedUrl != null) retryPage();
            else web.reload();
        });
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        FrameLayout area = new FrameLayout(this);
        area.addView(refresh);
        bell = floating(R.drawable.ic_zil, "Bildirim tercihleri", Gravity.TOP | Gravity.END, 62);
        bell.setOnClickListener(v -> askTopics());
        area.addView(bell);
        rotate = floating(R.drawable.ic_dondur, "Yatay tam ekran", Gravity.BOTTOM | Gravity.START, 16);
        rotate.setOnClickListener(v -> setFullscreen(!fullscreen));
        area.addView(rotate);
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
            public void onPageFinished(WebView v, String url) {
                if (failedUrl == null) v.evaluateJavascript(BRIDGE_JS, null);
                refresh.setRefreshing(false);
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
        if (state == null) checkForUpdate();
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
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2);
        }
        applyTopics();
    }

    private void applyTopics() {
        SharedPreferences prefs = getSharedPreferences("bildirim", MODE_PRIVATE);
        for (String[] t : TOPICS) {
            if (prefs.getBoolean(t[0], true)) FirebaseMessaging.getInstance().subscribeToTopic(t[0]);
            else FirebaseMessaging.getInstance().unsubscribeFromTopic(t[0]);
        }
    }

    private void askTopics() {
        SharedPreferences prefs = getSharedPreferences("bildirim", MODE_PRIVATE);
        String[] labels = new String[TOPICS.length];
        boolean[] chosen = new boolean[TOPICS.length];
        for (int i = 0; i < TOPICS.length; i++) {
            labels[i] = TOPICS[i][1];
            chosen[i] = prefs.getBoolean(TOPICS[i][0], true);
        }
        new AlertDialog.Builder(this)
                .setTitle("Hangi bildirimleri almak istersiniz?")
                .setMultiChoiceItems(labels, chosen, (d, i, on) -> chosen[i] = on)
                .setPositiveButton("Kaydet", (d, w) -> {
                    SharedPreferences.Editor edit = prefs.edit();
                    for (int i = 0; i < TOPICS.length; i++) edit.putBoolean(TOPICS[i][0], chosen[i]);
                    edit.apply();
                    applyTopics();
                })
                .setNegativeButton("Vazgeç", null)
                .show();
    }

    // Channels let members also mute a category from the Android settings.
    private void createTopicChannels() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager manager = getSystemService(NotificationManager.class);
        for (String[] t : TOPICS) {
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
                failedUrl = null;
                pageAtTop = true;
                web.loadUrl(HOME + path);
            });
            row.addView(tab, new LinearLayout.LayoutParams(0, -1, 1));
        }
        return row;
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
        else if (path.startsWith("#/hesap")) active = 4;
        for (int i = 0; i < bar.getChildCount(); i++) bar.getChildAt(i).setAlpha(i == active ? 1f : 0.45f);
        bell.setVisibility(active == 0 ? View.VISIBLE : View.GONE);
        boolean wide = path.startsWith("ticaret-yollari") || path.startsWith("futbol-veri") || active == 2;
        if (!wide && fullscreen) setFullscreen(false);
        rotate.setVisibility(wide ? View.VISIBLE : View.GONE);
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
        Uri u = intent.getData();
        String extra = intent.getStringExtra("url");
        if (u == null && extra != null) u = Uri.parse(extra);
        web.loadUrl(u != null && isOurs(u) ? u.toString() : HOME);
    }

    private void openOutside(Uri u) {
        String scheme = u.getScheme();
        if (!("https".equals(scheme) || "http".equals(scheme) || "mailto".equals(scheme)
                || "tel".equals(scheme) || "whatsapp".equals(scheme))) return;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, u));
        } catch (Exception ignored) { }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.getData() != null || intent.getStringExtra("url") != null) load(intent);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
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
}
