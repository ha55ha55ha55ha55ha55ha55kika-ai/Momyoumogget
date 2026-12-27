package my.btguard;

import android.app.*;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.bluetooth.BluetoothAdapter;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.widget.Toast;

public class GuardService extends Service {
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (i.getIntExtra(BluetoothAdapter.EXTRA_STATE, 0) == BluetoothAdapter.STATE_OFF) check();
        }
    };

    private void check() {
        if (Bt.isOn(this) || Bt.prefs(this).getBoolean("allowOff", false) || fromSettings()) return;
        // показываем "выключен", а на самом деле включаем обратно
        Bt.prefs(this).edit().putBoolean("fakeOff", true).apply();
        Toast.makeText(this, "Bluetooth выключен", Toast.LENGTH_SHORT).show();
        handler.postDelayed(() -> Bt.set(this, true), 500);
    }

    /** true, если последним на экране было приложение "Настройки". */
    private boolean fromSettings() {
        if (getSystemService(KeyguardManager.class).isKeyguardLocked()) return false;
        android.content.pm.ResolveInfo r = getPackageManager().resolveActivity(new Intent(Settings.ACTION_SETTINGS), 0);
        if (r == null) return false;
        long now = System.currentTimeMillis();
        UsageEvents events = getSystemService(UsageStatsManager.class).queryEvents(now - 3600_000, now);
        UsageEvents.Event e = new UsageEvents.Event();
        String last = "";
        while (events != null && events.getNextEvent(e))
            if (e.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) last = e.getPackageName();
        return last.equals(r.activityInfo.packageName);
    }

    @Override public void onCreate() {
        super.onCreate();
        NotificationChannel ch = new NotificationChannel("g", "Служба", NotificationManager.IMPORTANCE_MIN);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
        startForeground(1, new Notification.Builder(this, "g")
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setContentTitle("Служба работает").build());
        registerReceiver(receiver, new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED));
    }

    @Override public int onStartCommand(Intent i, int f, int id) { check(); return START_STICKY; }
    @Override public void onDestroy() { unregisterReceiver(receiver); super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }
}
