package my.btguard;

import android.content.*;

public class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Bt.prefs(c).getBoolean("guard", false)) c.startForegroundService(new Intent(c, GuardService.class));
    }
}
