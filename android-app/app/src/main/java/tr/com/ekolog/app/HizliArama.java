package tr.com.ekolog.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import java.util.Locale;

// A floating window over whatever is open, searching the saved dictionary without internet.
public class HizliArama extends Activity {
    private static final Locale TR = new Locale("tr", "TR");
    private JSONArray terms = new JSONArray();
    private TextView results;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle("Eko-Log Sözlük");
        try {
            terms = Terim.read(this);
        } catch (Exception ignored) { }
        int pad = Math.round(16 * getResources().getDisplayMetrics().density);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(pad, pad, pad, pad);
        EditText box = new EditText(this);
        box.setHint("Terim yazın");
        box.setSingleLine(true);
        column.addView(box);
        results = new TextView(this);
        results.setTextSize(15);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(results);
        column.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        Button full = new Button(this);
        full.setText("Uygulamada aç");
        full.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class)
                    .putExtra("ara", box.getText().toString().trim())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
            finish();
        });
        column.addView(full);
        setContentView(column);
        getWindow().setLayout(-1, Math.round(getResources().getDisplayMetrics().heightPixels * 0.6f));
        box.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                search(s.toString().trim().toLowerCase(TR));
            }
        });
        box.requestFocus();
        search("");
    }

    // Terms that start with the words come first, then those that contain them.
    private void search(String words) {
        if (terms.length() == 0) {
            results.setText("Sözlük henüz kaydedilmedi. Uygulamada Sözlük sayfasını bir kez açın.");
            return;
        }
        if (words.length() < 2) {
            results.setText("En az iki harf yazın.");
            return;
        }
        StringBuilder first = new StringBuilder(), then = new StringBuilder();
        int found = 0;
        for (int i = 0; i < terms.length() && found < 12; i++) {
            JSONArray term = terms.optJSONArray(i);
            if (term == null) continue;
            String name = term.optString(0), low = name.toLowerCase(TR);
            if (!low.contains(words)) continue;
            (low.startsWith(words) ? first : then).append(name).append('\n').append(term.optString(1)).append("\n\n");
            found++;
        }
        results.setText(found == 0 ? "Bulunamadı." : first.append(then).toString());
    }
}
