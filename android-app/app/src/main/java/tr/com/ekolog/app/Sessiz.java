package tr.com.ekolog.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;

// Quiet hours: notifications arriving then are kept and shown as one summary afterwards.
public class Sessiz extends BroadcastReceiver {
    static final String PREFIX = "sessiz-";

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("bildirim", Context.MODE_PRIVATE);
    }

    static boolean enabled(Context c) {
        return prefs(c).getBoolean("sessiz", false);
    }

    static boolean quietNow(Context c) {
        int from = prefs(c).getInt("sessiz_bas", 23), to = prefs(c).getInt("sessiz_bit", 8);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return from < to ? hour >= from && hour < to : from > to && (hour >= from || hour < to);
    }

    private static JSONArray waiting(Context c) {
        try {
            return new JSONArray(prefs(c).getString("bekleyen", "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    static synchronized void hold(Context c, String title, String url) {
        JSONArray list = waiting(c);
        try {
            if (list.length() < 50) list.put(new JSONObject().put("t", title).put("u", url == null ? "" : url));
        } catch (Exception ignored) { }
        prefs(c).edit().putString("bekleyen", list.toString()).apply();
        schedule(c);
    }

    private static void schedule(Context c) {
        Calendar at = Calendar.getInstance();
        at.set(Calendar.HOUR_OF_DAY, prefs(c).getInt("sessiz_bit", 8));
        at.set(Calendar.MINUTE, 0);
        at.set(Calendar.SECOND, 0);
        if (at.getTimeInMillis() <= System.currentTimeMillis()) at.add(Calendar.DAY_OF_MONTH, 1);
        PendingIntent pi = PendingIntent.getBroadcast(c, 0, new Intent(c, Sessiz.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.getTimeInMillis(), pi);
    }

    // After a restart the alarm is gone, so set it again or show what is waiting.
    static void restore(Context c) {
        if (waiting(c).length() == 0) return;
        if (enabled(c) && quietNow(c)) schedule(c);
        else flush(c);
    }

    static synchronized void flush(Context c) {
        JSONArray list = waiting(c);
        if (list.length() == 0) return;
        prefs(c).edit().remove("bekleyen").apply();
        Notification.InboxStyle lines = new Notification.InboxStyle();
        for (int i = 0; i < list.length(); i++) lines.addLine(list.optJSONObject(i).optString("t"));
        JSONObject latest = list.optJSONObject(list.length() - 1);
        post(c, 7002, "duyurular", list.length() + " yeni bildirim", latest.optString("t"), latest.optString("u"), lines);
    }

    static void show(Context c, String channel, String title, String text, String url) {
        post(c, (int) System.currentTimeMillis(), channel == null ? "duyurular" : channel, title, text, url,
                new Notification.BigTextStyle().bigText(text));
    }

    private static void post(Context c, int id, String channel, String title, String text, String url,
                             Notification.Style style) {
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (url != null && !url.isEmpty()) open.putExtra("url", url);
        PendingIntent tap = PendingIntent.getActivity(c, id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, channel)
                : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_notify)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(style)
                .setContentIntent(tap)
                .setAutoCancel(true);
        c.getSystemService(NotificationManager.class).notify(id, b.build());
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        flush(c);
    }
}
