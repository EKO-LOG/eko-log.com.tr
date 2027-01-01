package tr.com.ekolog.app;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.firebase.messaging.FirebaseMessaging;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

// Notification categories, managed by the club from the send page.
final class Turler {
    private static final String ADDRESS = "https://eko-bildirim.eko-log.workers.dev/turler";
    private static final String DEFAULT = "[{\"id\":\"duyurular\",\"ad\":\"Genel duyurular\"},"
            + "{\"id\":\"gazete\",\"ad\":\"Diyalog Gazetesi\"},"
            + "{\"id\":\"etkinlik\",\"ad\":\"Etkinlikler\"},"
            + "{\"id\":\"simulasyon\",\"ad\":\"Simülasyonlar\"}]";

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("bildirim", Context.MODE_PRIVATE);
    }

    private static List<String[]> parse(String json) throws Exception {
        JSONArray array = new JSONArray(json);
        List<String[]> out = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject t = array.getJSONObject(i);
            String id = t.getString("id");
            if (id.matches("[a-z0-9-]{1,40}")) out.add(new String[]{id, t.getString("ad")});
        }
        return out;
    }

    // Each entry is {topic id, label shown to the member}.
    static List<String[]> list(Context c) {
        try {
            return parse(prefs(c).getString("turler", DEFAULT));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // Downloads the current list; true when it changed. Call off the main thread.
    static boolean refresh(Context c) {
        try {
            HttpURLConnection http = (HttpURLConnection) new URL(ADDRESS).openConnection();
            http.setConnectTimeout(8000);
            http.setReadTimeout(8000);
            String json;
            try (Scanner in = new Scanner(http.getInputStream(), "UTF-8")) {
                json = new JSONObject(in.useDelimiter("\\A").next()).getJSONArray("turler").toString();
            }
            if (json.equals(prefs(c).getString("turler", DEFAULT))) return false;
            List<String[]> fresh = parse(json);
            if (fresh.isEmpty()) return false;
            Set<String> ids = new HashSet<>();
            for (String[] t : fresh) ids.add(t[0]);
            for (String[] old : list(c)) {
                if (ids.contains(old[0])) continue;
                FirebaseMessaging.getInstance().unsubscribeFromTopic(old[0]);
                FirebaseMessaging.getInstance().unsubscribeFromTopic(Sessiz.PREFIX + old[0]);
            }
            prefs(c).edit().putString("turler", json).apply();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
