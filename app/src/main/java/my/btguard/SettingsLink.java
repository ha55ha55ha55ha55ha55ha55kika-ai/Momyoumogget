package my.btguard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;

public class SettingsLink extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
        finish();
    }
}
