package tr.com.ekolog.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// The reading list: links and notes kept on the phone, newest first.
final class Liste {
    private static final Pattern LINK = Pattern.compile("https?://\\S+");

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("liste", Context.MODE_PRIVATE);
    }

    static JSONArray all(Context c) {
        try {
            return new JSONArray(prefs(c).getString("kayit", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    static boolean add(Context c, String subject, String text) {
        String body = text == null ? "" : text.trim();
        Matcher m = LINK.matcher(body);
        String url = m.find() ? m.group() : "";
        String title = subject == null ? "" : subject.trim();
        if (title.isEmpty()) title = body.replace(url, "").trim();
        if (title.isEmpty()) title = url;
        if (title.isEmpty()) return false;
        if (title.length() > 300) title = title.substring(0, 300);
        try {
            JSONArray old = all(c), next = new JSONArray();
            next.put(new JSONObject().put("t", title).put("u", url));
            for (int i = 0; i < old.length() && next.length() < 100; i++) {
                JSONObject o = old.getJSONObject(i);
                boolean same = url.isEmpty() ? o.optString("t").equals(title) : o.optString("u").equals(url);
                if (!same) next.put(o);
            }
            prefs(c).edit().putString("kayit", next.toString()).apply();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    static void remove(Context c, int index) {
        JSONArray list = all(c);
        list.remove(index);
        prefs(c).edit().putString("kayit", list.toString()).apply();
    }
}
