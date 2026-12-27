package my.btguard;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.SharedPreferences;

final class Bt {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("s", 0); }
    static BluetoothAdapter adapter(Context c) { return c.getSystemService(BluetoothManager.class).getAdapter(); }
    static boolean isOn(Context c) {
        BluetoothAdapter a = adapter(c);
        return a != null && a.isEnabled();
    }
    @SuppressWarnings({"MissingPermission", "deprecation"})
    static void set(Context c, boolean on) {
        try {
            if (on) adapter(c).enable(); else adapter(c).disable();
        } catch (Exception e) {
            android.widget.Toast.makeText(c, "Нет разрешения на Bluetooth, открой BT Guard", 1).show();
        }
    }
}
