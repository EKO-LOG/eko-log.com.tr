package tr.com.ekolog.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Shuffles roles for a group simulation; each person reads their own QR with any camera.
public class Roller extends Activity {
    private static final String[] SIMS = {"Merkez Bankası", "Müzakere", "Duruşma", "Valilik", "Bakanlık",
            "İhale", "Dış Ticaret", "Girişim", "Diğer"};
    private static final String[] ROLES = {
            "Başkan\nBaş ekonomist\nKurul üyesi\nRaportör\nBasın sözcüsü",
            "Alıcı\nSatıcı\nArabulucu\nGözlemci",
            "Hâkim\nDavacı\nDavalı\nDavacı vekili\nDavalı vekili\nTanık",
            "Vali\nVali yardımcısı\nMaliye sorumlusu\nBasın sözcüsü",
            "Bakan\nBakan yardımcısı\nDanışman\nMuhalefet sözcüsü",
            "İhale komisyonu başkanı\nKomisyon üyesi\nİstekli firma\nDenetçi",
            "İhracatçı\nİthalatçı\nBankacı\nGümrük müşaviri",
            "Kurucu\nYatırımcı\nFinans sorumlusu\nPazarlama sorumlusu",
            "Başkan\nRaportör\nAnalist\nSözcü"};
    private LinearLayout result;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout column = Ui.screen(this, "QR ile rol dağıt");
        Spinner sim = new Spinner(this);
        sim.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, SIMS));
        column.addView(sim);
        Ui.text(this, column, "Katılımcılar (her satıra bir ad)", 14);
        EditText names = new EditText(this);
        names.setMinLines(4);
        column.addView(names);
        Ui.text(this, column, "Roller (değiştirebilirsiniz)", 14);
        EditText roles = new EditText(this);
        roles.setMinLines(4);
        column.addView(roles);
        sim.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            private int last = -1;

            @Override
            public void onItemSelected(android.widget.AdapterView<?> p, android.view.View v, int i, long id) {
                if (i != last) roles.setText(ROLES[i]);
                last = i;
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> p) { }
        });
        Ui.button(this, column, "Dağıt", () -> deal(SIMS[sim.getSelectedItemPosition()],
                lines(names), lines(roles)));
        result = new LinearLayout(this);
        result.setOrientation(LinearLayout.VERTICAL);
        column.addView(result);
    }

    private static List<String> lines(EditText box) {
        List<String> out = new ArrayList<>();
        for (String line : box.getText().toString().split("\n")) {
            if (!line.trim().isEmpty()) out.add(line.trim());
        }
        return out;
    }

    private void deal(String sim, List<String> names, List<String> roles) {
        if (names.isEmpty() || roles.isEmpty()) {
            Toast.makeText(this, "En az bir ad ve bir rol yazın.", Toast.LENGTH_LONG).show();
            return;
        }
        Collections.shuffle(names);
        result.removeAllViews();
        Ui.text(this, result, "Herkes kendi adına dokunup QR kodunu okutsun.", 14);
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i), role = roles.get(i % roles.size());
            Ui.button(this, result, name, () -> code(name, "Eko-Log · " + sim + "\n" + name + "\nRolün: " + role));
        }
    }

    private void code(String name, String text) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            BitMatrix bits = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 600, 600, hints);
            int[] pixels = new int[600 * 600];
            for (int y = 0; y < 600; y++) {
                for (int x = 0; x < 600; x++) pixels[y * 600 + x] = bits.get(x, y) ? Color.BLACK : Color.WHITE;
            }
            ImageView image = new ImageView(this);
            image.setImageBitmap(Bitmap.createBitmap(pixels, 600, 600, Bitmap.Config.RGB_565));
            image.setAdjustViewBounds(true);
            new AlertDialog.Builder(this).setTitle(name).setView(image).setPositiveButton("Kapat", null).show();
        } catch (Exception e) {
            Toast.makeText(this, "QR oluşturulamadı.", Toast.LENGTH_LONG).show();
        }
    }
}
