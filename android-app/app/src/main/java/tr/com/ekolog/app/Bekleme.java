package tr.com.ekolog.app;

import android.os.Handler;
import android.os.Looper;
import android.service.dreams.DreamService;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

// Standby screen while charging: the time and a dictionary term that changes every half minute.
public class Bekleme extends DreamService {
    private final Handler timer = new Handler(Looper.getMainLooper());

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);
        int pad = Math.round(32 * getResources().getDisplayMetrics().density);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER);
        column.setPadding(pad, pad, pad, pad);
        column.setBackgroundColor(0xFF08131F);
        TextClock clock = new TextClock(this);
        clock.setTextSize(56);
        clock.setTextColor(0xFFF0DCB4);
        clock.setGravity(Gravity.CENTER);
        column.addView(clock);
        TextView term = new TextView(this);
        term.setTextSize(24);
        term.setTextColor(0xFFD4AA62);
        term.setGravity(Gravity.CENTER);
        term.setPadding(0, pad, 0, pad / 3);
        column.addView(term);
        TextView meaning = new TextView(this);
        meaning.setTextSize(16);
        meaning.setTextColor(0xFFC9D2DE);
        meaning.setGravity(Gravity.CENTER);
        column.addView(meaning);
        setContentView(column);
        timer.post(new Runnable() {
            @Override
            public void run() {
                String[] next = Terim.random(Bekleme.this);
                term.setText(next == null ? "Eko-Log" : next[0]);
                meaning.setText(next == null ? "Terimler için uygulamada Sözlük sayfasını bir kez açın." : next[1]);
                timer.postDelayed(this, 30_000);
            }
        });
    }

    @Override
    public void onDetachedFromWindow() {
        timer.removeCallbacksAndMessages(null);
        super.onDetachedFromWindow();
    }
}
