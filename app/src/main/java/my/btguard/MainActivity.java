package my.btguard;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private static final int BG = 0xFF0B1220, CARD = 0xFF172033, TEXT = 0xFFF1F5F9, DIM = 0xFF94A3B8;
    private LinearLayout root;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        if (Build.VERSION.SDK_INT >= 31)
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 1);
    }

    @Override protected void onResume() { super.onResume(); draw(); }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private void draw() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(32), dp(20), dp(24));
        text(root, "BT Guard", 30, TEXT);
        text(root, "Связь остаётся включённой", 15, DIM);
        radio("bt", 0xFF448AFF);
        radio("wifi", 0xFF14B8A6);

        LinearLayout c = card();
        text(c, "Значки сверху", 20, TEXT);
        text(c, "Нужно один раз выдать доступ через ADB", 14, DIM);
        button(c, "Скрыть значки", 0xFF334155, () -> icons(true));
        button(c, "Вернуть значки", 0xFF334155, () -> icons(false));

        LinearLayout s = card();
        text(s, "Настройка", 20, TEXT);
        button(s, "Доступ к статистике (для «Настроек»)", 0xFF334155,
                () -> startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        button(s, "Не отключать в фоне", 0xFF334155,
                () -> startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:" + getPackageName()))));

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.addView(root);
        setContentView(sv);
    }

    private void radio(String k, int color) {
        boolean on = Bt.isOn(this, k), guard = Bt.get(this, "guard_" + k);
        LinearLayout c = card();
        Switch sw = new Switch(this);
        sw.setText(Bt.name(k));
        sw.setTextSize(22);
        sw.setTextColor(TEXT);
        sw.setChecked(guard);
        sw.setOnCheckedChangeListener((v, checked) -> {
            Bt.put(this, "guard_" + k, checked);
            Bt.put(this, "allow_" + k, false);
            startForegroundService(new Intent(this, GuardService.class));
            later();
        });
        c.addView(sw);
        text(c, (guard ? "Защита включена" : "Защита выключена") + ", сейчас " + (on ? "работает" : "выключен"),
                14, guard ? color : DIM);
        button(c, on ? "Выключить по-настоящему" : "Включить", on ? 0xFF334155 : color, () -> {
            Bt.put(this, "allow_" + k, on);
            Bt.put(this, "fake_" + k, false);
            Bt.set(this, k, !on);
        });
    }

    private void icons(boolean hide) {
        try {
            String old = Settings.Secure.getString(getContentResolver(), "icon_blacklist");
            java.util.Set<String> set = new java.util.LinkedHashSet<>();
            if (old != null && !old.isEmpty()) java.util.Collections.addAll(set, old.split(","));
            if (hide) { set.add("bluetooth"); set.add("wifi"); }
            else { set.remove("bluetooth"); set.remove("wifi"); }
            Settings.Secure.putString(getContentResolver(), "icon_blacklist", String.join(",", set));
            Toast.makeText(this, "Готово", 0).show();
        } catch (SecurityException e) {
            Toast.makeText(this, "Сначала выдай доступ через ADB", 1).show();
        }
    }

    private void later() { root.postDelayed(this::draw, 1500); }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(18), dp(18), dp(14));
        c.setBackground(shape(CARD, 24));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(16);
        root.addView(c, p);
        return c;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private void text(LinearLayout to, String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0, dp(3), 0, dp(3));
        to.addView(t);
    }

    private void button(LinearLayout to, String s, int color, Runnable action) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        b.setBackground(shape(color, 14));
        b.setOnClickListener((View v) -> { action.run(); later(); });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(48));
        p.topMargin = dp(10);
        to.addView(b, p);
    }
}
