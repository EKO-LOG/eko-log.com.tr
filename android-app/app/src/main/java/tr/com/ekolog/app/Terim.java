package tr.com.ekolog.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;

// "Günün Terimi" every morning, built on the phone from the site's own dictionary.
public class Terim extends BroadcastReceiver {
    private static final String SHOW = "tr.com.ekolog.app.TERIM";

    static File file(Context c) {
        return new File(c.getFilesDir(), "terimler.json");
    }

    static void save(Context c, String json) {
        if (json == null || json.length() < 100) return;
        try (FileOutputStream out = new FileOutputStream(file(c))) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) { }
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("bildirim", Context.MODE_PRIVATE);
    }

    // Same day number as the site: whole days in Turkey time (UTC+3).
    private static long today() {
        return (System.currentTimeMillis() + 10_800_000L) / 86_400_000L;
    }

    static void schedule(Context c) {
        Calendar at = Calendar.getInstance();
        at.set(Calendar.HOUR_OF_DAY, 9);
        at.set(Calendar.MINUTE, 0);
        at.set(Calendar.SECOND, 0);
        long now = System.currentTimeMillis();
        long first = at.getTimeInMillis();
        if (first <= now) {
            boolean stillDue = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < 12
                    && prefs(c).getLong("son_gun", 0) != today();
            first = stillDue ? now + 60_000L : first + AlarmManager.INTERVAL_DAY;
        }
        PendingIntent pi = PendingIntent.getBroadcast(c, 0, new Intent(c, Terim.class).setAction(SHOW),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        c.getSystemService(AlarmManager.class)
                .setInexactRepeating(AlarmManager.RTC_WAKEUP, first, AlarmManager.INTERVAL_DAY, pi);
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        if (!SHOW.equals(intent.getAction())) {
            schedule(c);
            Sessiz.restore(c);
            return;
        }
        if (!prefs(c).getBoolean("terim", true) || prefs(c).getLong("son_gun", 0) == today()) return;
        try {
            JSONArray list = read(c);
            if (list.length() == 0) return;
            JSONArray term = list.getJSONArray((int) ((today() * 7919) % list.length()));
            show(c, term.getString(0), term.getString(1));
            prefs(c).edit().putLong("son_gun", today()).apply();
        } catch (Exception ignored) { }
    }

    static JSONArray read(Context c) throws IOException, JSONException {
        try (FileInputStream in = new FileInputStream(file(c))) {
            byte[] data = new byte[(int) file(c).length()];
            int read = 0, n;
            while (read < data.length && (n = in.read(data, read, data.length - read)) > 0) read += n;
            return new JSONArray(new String(data, 0, read, StandardCharsets.UTF_8));
        }
    }

    // Name and definition, or null before the dictionary has been saved.
    static String[] random(Context c) {
        try {
            JSONArray list = read(c);
            JSONArray term = list.getJSONArray((int) (Math.random() * list.length()));
            return new String[]{term.getString(0), term.getString(1)};
        } catch (Exception e) {
            return null;
        }
    }

    private void show(Context c, String title, String text) {
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                    new NotificationChannel("terim", "Günün Terimi", NotificationManager.IMPORTANCE_DEFAULT));
            b = new Notification.Builder(c, "terim");
        } else {
            b = new Notification.Builder(c);
        }
        Intent open = new Intent(c, MainActivity.class)
                .putExtra("url", "https://eko-log.com.tr/ansiklopedi.html#/sozluk")
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap = PendingIntent.getActivity(c, 7001, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        b.setSmallIcon(R.drawable.ic_notify)
                .setContentTitle("Günün Terimi: " + title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(tap)
                .setAutoCancel(true);
        manager.notify(7001, b.build());
    }
}
