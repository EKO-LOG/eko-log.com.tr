package tr.com.ekolog.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.regex.Pattern;

// The .ekolog file: reading list, preferences and saved work. Sign-in data is never included.
final class Yedek {
    // Only the saved work of the labs and simulations may leave or enter the site's storage.
    static final String KEYS = "^(bz-[\\w-]*|tic_\\w+|gel_\\w+|hakim(Hata|Ozel|Rozet|Sicil)|ihale(Badges|Seen|Sim|Wrong|_rapor)"
            + "|smmm[\\w-]*|dtsm-v2[\\w-]*|valilik_save_v1|karar-masasi[\\w-]*|girisim-kayit"
            + "|ekolog(-daily|-geo|-quick-v1|_borsa_kayit_v3|_borsa_profil_v1)?|muhasebe-lab[\\w-]*|muh_defter|ilk-defter"
            + "|diller-atolyesi-v1|sorbil_karne_v1|eko-mutfak-v1|eko-og-v1|eko_kpt_v1|eko_lab_\\w+|eko_maliye_solved|eko-tema)$";
    private static final Pattern MARKUP = Pattern.compile("<\\s*[a-zA-Z!/]|javascript\\s*:", Pattern.CASE_INSENSITIVE);

    static final String COLLECT_JS = "(function(){var o={},r=new RegExp(" + JSONObject.quote(KEYS) + ");"
            + "for(var i=0;i<localStorage.length;i++){var k=localStorage.key(i);if(r.test(k))o[k]=localStorage.getItem(k)}"
            + "return JSON.stringify(o)})()";

    static String build(Context c, JSONObject site) throws Exception {
        SharedPreferences prefs = c.getSharedPreferences("bildirim", Context.MODE_PRIVATE);
        JSONObject choices = new JSONObject();
        for (String key : new String[]{"terim", "salla", "ses"}) choices.put(key, prefs.getBoolean(key, true));
        for (String[] t : Turler.list(c)) choices.put(t[0], prefs.getBoolean(t[0], true));
        return new JSONObject()
                .put("ekolog", 1)
                .put("tarih", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()))
                .put("liste", Liste.all(c))
                .put("tercihler", choices)
                .put("site", site)
                .toString();
    }

    // Restores the list and preferences, and returns the script that restores the saved work.
    static String apply(Context c, JSONObject file) {
        JSONArray list = file.optJSONArray("liste");
        if (list != null) {
            for (int i = Math.min(list.length(), 100) - 1; i >= 0; i--) {
                JSONObject item = list.optJSONObject(i);
                if (item == null) continue;
                String url = item.optString("u");
                if (url.isEmpty() || url.startsWith("https://")) Liste.add(c, item.optString("t"), url);
            }
        }
        JSONObject choices = file.optJSONObject("tercihler");
        if (choices != null) {
            SharedPreferences.Editor edit = c.getSharedPreferences("bildirim", Context.MODE_PRIVATE).edit();
            for (String key : new String[]{"terim", "salla", "ses"}) {
                if (choices.has(key)) edit.putBoolean(key, choices.optBoolean(key, true));
            }
            for (String[] t : Turler.list(c)) {
                if (choices.has(t[0])) edit.putBoolean(t[0], choices.optBoolean(t[0], true));
            }
            edit.apply();
        }
        StringBuilder script = new StringBuilder("(function(){");
        JSONObject site = file.optJSONObject("site");
        if (site != null) {
            for (Iterator<String> keys = site.keys(); keys.hasNext(); ) {
                String key = keys.next(), value = site.optString(key);
                if (!key.matches(KEYS) || value.length() > 500_000 || !safe(value)) continue;
                script.append("localStorage.setItem(").append(JSONObject.quote(key)).append(',')
                        .append(JSONObject.quote(value)).append(");");
            }
        }
        return script.append("location.reload()})()").toString();
    }

    // A file from someone else must not be able to slip page code into the saved work.
    private static boolean safe(String value) {
        if (MARKUP.matcher(value).find()) return false;
        String start = value.trim();
        if (!start.startsWith("{") && !start.startsWith("[") && !start.startsWith("\"")) return true;
        try {
            return clean(new JSONTokener(start).nextValue(), 0);
        } catch (Exception e) {
            return true;
        }
    }

    private static boolean clean(Object node, int depth) {
        if (depth > 20) return false;
        if (node instanceof String) return safe((String) node);
        if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            for (int i = 0; i < a.length(); i++) if (!clean(a.opt(i), depth + 1)) return false;
        } else if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            for (Iterator<String> keys = o.keys(); keys.hasNext(); ) {
                String key = keys.next();
                if (MARKUP.matcher(key).find() || !clean(o.opt(key), depth + 1)) return false;
            }
        }
        return true;
    }
}
