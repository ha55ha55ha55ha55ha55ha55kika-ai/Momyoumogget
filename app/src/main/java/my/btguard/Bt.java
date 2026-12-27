package my.btguard;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.wifi.WifiManager;

/** k: "bt" или "wifi". */
final class Bt {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("s", 0); }
    static boolean get(Context c, String key) { return prefs(c).getBoolean(key, false); }
    static void put(Context c, String key, boolean v) { prefs(c).edit().putBoolean(key, v).apply(); }
    private static WifiManager wifi(Context c) { return c.getApplicationContext().getSystemService(WifiManager.class); }
    private static BluetoothAdapter adapter(Context c) { return c.getSystemService(BluetoothManager.class).getAdapter(); }

    static boolean isOn(Context c, String k) {
        if (k.equals("wifi")) return wifi(c).isWifiEnabled();
        return adapter(c) != null && adapter(c).isEnabled();
    }

    @SuppressWarnings({"MissingPermission", "deprecation"})
    static void set(Context c, String k, boolean on) {
        try {
            if (k.equals("wifi")) wifi(c).setWifiEnabled(on);
            else if (on) adapter(c).enable();
            else adapter(c).disable();
        } catch (Exception e) {
            android.widget.Toast.makeText(c, "Нет разрешения, открой BT Guard", 1).show();
        }
    }

    static String name(String k) { return k.equals("wifi") ? "Wi-Fi" : "Bluetooth"; }
}
