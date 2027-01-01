package tr.com.ekolog.app;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

// Android shows notifications itself while the app is in the background; this covers the open app.
public class PushService extends FirebaseMessagingService {
    @Override
    public void onMessageReceived(RemoteMessage message) {
        RemoteMessage.Notification n = message.getNotification();
        if (n == null) {
            quietCopy(message);
            return;
        }
        int id = (int) System.currentTimeMillis();
        String channel = "duyurular";
        String from = message.getFrom();
        for (String[] t : Turler.list(this)) {
            if (("/topics/" + t[0]).equals(from)) channel = t[0];
        }
        Intent open = new Intent(this, MainActivity.class)
                .putExtra("url", message.getData().get("url"))
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap = PendingIntent.getActivity(this, id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, channel)
                : new Notification.Builder(this);
        b.setSmallIcon(R.drawable.ic_notify)
                .setContentTitle(n.getTitle())
                .setContentText(n.getBody())
                .setContentIntent(tap)
                .setAutoCancel(true);
        getSystemService(NotificationManager.class).notify(id, b.build());
    }

    // Data-only copy sent for members who use quiet hours.
    private void quietCopy(RemoteMessage message) {
        String title = message.getData().get("title");
        String text = message.getData().get("body");
        if (title == null || text == null) return;
        String url = message.getData().get("url");
        if (Sessiz.enabled(this) && Sessiz.quietNow(this)) Sessiz.hold(this, title, url);
        else Sessiz.show(this, message.getData().get("tur"), title, text, url);
    }
}
