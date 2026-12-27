package my.btguard;

import android.content.*;

public class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Bt.prefs(c).getBoolean("guard_bt", false) || Bt.get(c, "guard_wifi")) c.startForegroundService(new Intent(c, GuardService.class));
    }
}
