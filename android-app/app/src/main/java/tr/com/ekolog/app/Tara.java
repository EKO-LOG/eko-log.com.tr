package tr.com.ekolog.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.FileProvider;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import org.json.JSONArray;
import java.io.File;
import java.util.Locale;

// Finds dictionary terms in a photo of a page. The picture is read on the phone and not sent anywhere.
public class Tara extends Activity {
    private static final Locale TR = new Locale("tr", "TR");
    private LinearLayout found;
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout column = Ui.screen(this, "Terim tara");
        Ui.text(this, column, "Ders notunu ya da gazeteyi çekin, sözlükteki terimleri bulalım.", 15);
        Ui.button(this, column, "Fotoğraf çek", this::capture);
        Ui.button(this, column, "Galeriden seç", () ->
                startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 2));
        status = Ui.text(this, column, "", 15);
        found = new LinearLayout(this);
        found.setOrientation(LinearLayout.VERTICAL);
        column.addView(found);
    }

    private Uri photo() {
        File folder = new File(getCacheDir(), "paylas");
        folder.mkdirs();
        return FileProvider.getUriForFile(this, getPackageName() + ".dosya", new File(folder, "foto.jpg"));
    }

    private void capture() {
        Uri target = photo();
        Intent camera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                .putExtra(MediaStore.EXTRA_OUTPUT, target)
                .addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        camera.setClipData(ClipData.newRawUri("", target));
        try {
            startActivityForResult(camera, 1);
        } catch (Exception e) {
            status.setText("Kamera uygulaması bulunamadı.");
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (res != RESULT_OK) return;
        Uri image = req == 1 ? photo() : data == null ? null : data.getData();
        if (image != null) read(image);
    }

    private void read(Uri image) {
        status.setText("Okunuyor...");
        found.removeAllViews();
        try {
            TextRecognizer reader = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            reader.process(InputImage.fromFilePath(this, image))
                    .addOnSuccessListener(result -> match(result.getText()))
                    .addOnFailureListener(e -> status.setText(
                            "Okunamadı. İlk kullanımda internet açıkken bir dakika sonra tekrar deneyin."));
        } catch (Exception e) {
            status.setText("Fotoğraf açılamadı.");
        }
    }

    private static String plain(String s) {
        return " " + s.toLowerCase(TR).replaceAll("[^\\p{L}\\p{N}]+", " ").trim() + " ";
    }

    private void match(String page) {
        if (isDestroyed()) return;
        JSONArray terms;
        try {
            terms = Terim.read(this);
        } catch (Exception e) {
            status.setText("Önce uygulamada Sözlük sayfasını bir kez açın.");
            return;
        }
        String text = plain(page.replaceAll("-\\n", ""));
        int count = 0;
        for (int i = 0; i < terms.length() && count < 40; i++) {
            JSONArray term = terms.optJSONArray(i);
            if (term == null) continue;
            String name = term.optString(0), meaning = term.optString(1);
            String key = plain(name.split("\\(")[0]);
            if (key.trim().length() < 3) continue;
            // Longer terms may carry Turkish suffixes, short ones must match exactly.
            if (!text.contains(key.trim().length() >= 5 ? key.substring(0, key.length() - 1) : key)) continue;
            Ui.button(this, found, name, () -> new AlertDialog.Builder(this)
                    .setTitle(name)
                    .setMessage(meaning)
                    .setPositiveButton("Kapat", null)
                    .show());
            count++;
        }
        status.setText(count == 0 ? "Sözlükte eşleşen terim bulunamadı." : count + " terim bulundu.");
    }
}
