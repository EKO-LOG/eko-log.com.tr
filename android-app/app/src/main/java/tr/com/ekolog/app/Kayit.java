package tr.com.ekolog.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

// Pitch and interview practice: record, listen again, share. Recordings stay on the phone.
public class Kayit extends Activity {
    private MediaRecorder recorder;
    private MediaPlayer player;
    private File current;
    private Button record;
    private Chronometer clock;
    private LinearLayout saved;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout column = Ui.screen(this, "Pitch / mülakat kaydı");
        clock = new Chronometer(this);
        clock.setTextSize(40);
        column.addView(clock);
        record = Ui.button(this, column, "● Kayda başla", () -> {
            if (recorder != null) stop();
            else if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) start();
            else requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        });
        Ui.text(this, column, "Dinlemek için dokunun, paylaşmak ya da silmek için basılı tutun.", 14);
        saved = new LinearLayout(this);
        saved.setOrientation(LinearLayout.VERTICAL);
        column.addView(saved);
        show();
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] names, int[] results) {
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) start();
        else Toast.makeText(this, "Kayıt için mikrofon izni gerekiyor.", Toast.LENGTH_LONG).show();
    }

    private File folder() {
        File f = new File(getFilesDir(), "paylas");
        f.mkdirs();
        return f;
    }

    @SuppressWarnings("deprecation")
    private void start() {
        silence();
        current = new File(folder(), "kayit-" + new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US)
                .format(new Date()) + ".m4a");
        MediaRecorder r = new MediaRecorder();
        try {
            r.setAudioSource(MediaRecorder.AudioSource.MIC);
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            r.setAudioEncodingBitRate(96000);
            r.setAudioSamplingRate(44100);
            r.setOutputFile(current.getAbsolutePath());
            r.prepare();
            r.start();
        } catch (Exception e) {
            r.release();
            current.delete();
            Toast.makeText(this, "Kayıt başlatılamadı.", Toast.LENGTH_LONG).show();
            return;
        }
        recorder = r;
        clock.setBase(SystemClock.elapsedRealtime());
        clock.start();
        record.setText("■ Bitir");
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void stop() {
        if (recorder == null) return;
        try {
            recorder.stop();
        } catch (Exception e) {
            current.delete();
        }
        recorder.release();
        recorder = null;
        clock.stop();
        record.setText("● Kayda başla");
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        show();
    }

    private void show() {
        saved.removeAllViews();
        File[] files = folder().listFiles((dir, name) -> name.endsWith(".m4a"));
        if (files == null) return;
        Arrays.sort(files, Collections.reverseOrder());
        for (File f : files) {
            Button b = Ui.button(this, saved, f.getName().replace("kayit-", "").replace(".m4a", ""), () -> play(f));
            b.setOnLongClickListener(v -> {
                options(f);
                return true;
            });
        }
    }

    // Tapping again while something plays stops it.
    private void play(File f) {
        if (recorder != null) return;
        if (player != null) {
            silence();
            return;
        }
        try {
            player = new MediaPlayer();
            player.setDataSource(f.getAbsolutePath());
            player.prepare();
            player.setOnCompletionListener(p -> silence());
            player.start();
        } catch (Exception e) {
            silence();
        }
    }

    private void silence() {
        if (player != null) player.release();
        player = null;
    }

    private void options(File f) {
        new AlertDialog.Builder(this)
                .setItems(new String[]{"Paylaş", "Sil"}, (d, i) -> {
                    if (i == 1) {
                        silence();
                        f.delete();
                        show();
                        return;
                    }
                    Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".dosya", f);
                    startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("audio/mp4")
                            .putExtra(Intent.EXTRA_STREAM, uri)
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION), "Paylaş"));
                })
                .show();
    }

    @Override
    protected void onStop() {
        stop();
        silence();
        super.onStop();
    }
}
