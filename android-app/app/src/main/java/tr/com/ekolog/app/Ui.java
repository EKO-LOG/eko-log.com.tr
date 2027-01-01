package tr.com.ekolog.app;

import android.app.Activity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

// The shared look of the tool screens.
final class Ui {
    static int dp(Activity a, int value) {
        return Math.round(value * a.getResources().getDisplayMetrics().density);
    }

    static LinearLayout screen(Activity a, String title) {
        LinearLayout column = new LinearLayout(a);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(a, 20), dp(a, 16), dp(a, 20), dp(a, 24));
        ScrollView scroll = new ScrollView(a);
        scroll.setFitsSystemWindows(true);
        scroll.addView(column);
        a.setContentView(scroll);
        text(a, column, title, 22).setTextColor(0xFFF0DCB4);
        return column;
    }

    static TextView text(Activity a, LinearLayout into, String value, int size) {
        TextView v = new TextView(a);
        v.setText(value);
        v.setTextSize(size);
        v.setPadding(0, dp(a, 6), 0, dp(a, 6));
        into.addView(v);
        return v;
    }

    static Button button(Activity a, LinearLayout into, String label, Runnable action) {
        Button v = new Button(a);
        v.setText(label);
        v.setAllCaps(false);
        v.setOnClickListener(x -> action.run());
        into.addView(v);
        return v;
    }
}
