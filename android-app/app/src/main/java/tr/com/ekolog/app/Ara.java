package tr.com.ekolog.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

// "Eko-Log'da Ara" in the menu that appears over selected text.
public class Ara extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        CharSequence text = getIntent().getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
        if (text != null && text.toString().trim().length() > 0) {
            startActivity(new Intent(this, MainActivity.class)
                    .putExtra("ara", text.toString().trim())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
        }
        finish();
    }
}
