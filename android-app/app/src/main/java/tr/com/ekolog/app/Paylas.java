package tr.com.ekolog.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

// "Okuma listesine ekle" in other apps' share menu. Saves and closes, so the reader stays where they were.
public class Paylas extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        CharSequence text = getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT);
        boolean ok = Liste.add(this, getIntent().getStringExtra(Intent.EXTRA_SUBJECT),
                text == null ? null : text.toString());
        Toast.makeText(this, ok ? "Okuma listesine eklendi." : "Eklenecek bir metin bulunamadı.",
                Toast.LENGTH_SHORT).show();
        finish();
    }
}
