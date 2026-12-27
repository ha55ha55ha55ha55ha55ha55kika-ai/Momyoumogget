package my.btguard;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
    private TextView status;
    private LinearLayout box;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (24 * getResources().getDisplayMetrics().density);
        box.setPadding(p, p * 2, p, p);
        status = new TextView(this);
        status.setTextSize(22);
        status.setPadding(0, 0, 0, p);
        box.addView(status);

        button("Включить защиту", () -> {
            Bt.prefs(this).edit().putBoolean("guard", true).putBoolean("allowOff", false).apply();
            startForegroundService(new Intent(this, GuardService.class));
        });
        button("Выключить защиту", () -> {
            Bt.prefs(this).edit().putBoolean("guard", false).apply();
            stopService(new Intent(this, GuardService.class));
        });
        button("Выключить Bluetooth по-настоящему", () -> {
            Bt.prefs(this).edit().putBoolean("allowOff", true).putBoolean("fakeOff", false).apply();
            Bt.set(this, false);
        });
        button("Включить Bluetooth", () -> {
            Bt.prefs(this).edit().putBoolean("allowOff", false).putBoolean("fakeOff", false).apply();
            Bt.set(this, true);
        });
        button("Разрешить определять «Настройки»", () ->
                startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        button("Не отключать в фоне (батарея)", () ->
                startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:" + getPackageName()))));
        ScrollView s = new ScrollView(this);
        s.addView(box);
        setContentView(s);
        if (Build.VERSION.SDK_INT >= 31)
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 1);
    }

    private void button(String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setOnClickListener(v -> { action.run(); box.postDelayed(this::refresh, 1500); refresh(); });
        box.addView(b);
    }

    private void refresh() {
        status.setText("Защита: " + (Bt.prefs(this).getBoolean("guard", false) ? "включена" : "выключена")
                + "\nBluetooth на самом деле: " + (Bt.isOn(this) ? "включён" : "выключен"));
    }

    @Override protected void onResume() { super.onResume(); refresh(); }
}
