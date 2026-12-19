package com.ffoptimizer.pro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Switch;
import android.widget.Button;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(30), dp(22), dp(20));
        root.setBackgroundColor(Color.rgb(10, 15, 25));

        TextView brand = new TextView(this);
        brand.setText("FF OPTIMIZER PRO"); brand.setTextColor(Color.rgb(80, 240, 170));
        brand.setTextSize(25); brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(brand);
        TextView sub = new TextView(this);
        sub.setText("SAFE PERFORMANCE PANEL  •  FF / FF MAX"); sub.setTextColor(Color.LTGRAY); sub.setTextSize(11);
        sub.setPadding(0, dp(7), 0, dp(24)); root.addView(sub);

        status = new TextView(this); status.setText("ROOT STATUS: NOT CHECKED");
        status.setTextColor(Color.WHITE); status.setTextSize(14);
        status.setPadding(dp(14), dp(14), dp(14), dp(14));
        status.setBackgroundColor(Color.rgb(28, 40, 54)); root.addView(status);

        Button check = new Button(this); check.setText("CHECK ROOT PERMISSION");
        root.addView(check); check.setOnClickListener(v -> checkRoot());

        addSwitch(root, "Aim Smooth", "Informational profile toggle; does not alter game aim.");
        addSwitch(root, "Lag Reduction", "Use Android's normal background-app controls; no game files changed.");
        addSwitch(root, "Touch Response", "Calibration reminder only; no hidden touch injection.");
        addSwitch(root, "Auto Hz", "Use the highest refresh rate supported by your phone and display settings.");
        addSwitch(root, "Recoil Stability", "Practice/calibration profile only; no automatic recoil or headshot input.");

        TextView note = new TextView(this);
        note.setText("120 FPS and refresh rate depend on device, game support and official settings. This safe starter app does not modify Free Fire, inject input, or promise automatic headshots.");
        note.setTextColor(Color.rgb(175, 190, 205)); note.setTextSize(12);
        note.setPadding(0, dp(22), 0, 0); root.addView(note);
        setContentView(root);
    }

    private void addSwitch(LinearLayout parent, String title, String desc) {
        LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(9), dp(14), dp(9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(10);
        card.setBackgroundColor(Color.rgb(23, 32, 46)); parent.addView(card, lp);
        Switch sw = new Switch(this); sw.setText(title); sw.setTextColor(Color.WHITE); sw.setTextSize(15);
        card.addView(sw);
        TextView detail = new TextView(this); detail.setText(desc); detail.setTextColor(Color.LTGRAY); detail.setTextSize(11);
        detail.setPadding(0, dp(4), 0, dp(2)); card.addView(detail);
    }

    private void checkRoot() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "id"});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = r.readLine(); int code = p.waitFor();
            if (code == 0 && line != null && line.contains("uid=0")) {
                status.setText("ROOT STATUS: GRANTED"); status.setTextColor(Color.rgb(80, 240, 170));
                Toast.makeText(this, "Root access confirmed", Toast.LENGTH_SHORT).show();
            } else {
                status.setText("ROOT STATUS: NOT GRANTED");
                Toast.makeText(this, "Root permission not granted", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            status.setText("ROOT STATUS: UNAVAILABLE");
            Toast.makeText(this, "su binary not available", Toast.LENGTH_SHORT).show();
        }
    }
}
