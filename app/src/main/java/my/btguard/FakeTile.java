package my.btguard;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class FakeTile extends TileService {
    @Override public void onStartListening() { draw(!Bt.prefs(this).getBoolean("fakeOff", false) && Bt.isOn(this)); }

    @Override public void onClick() {
        boolean off = Bt.prefs(this).getBoolean("fakeOff", false);
        if (!Bt.isOn(this)) {            // реально выключен: включаем
            Bt.prefs(this).edit().putBoolean("fakeOff", false).putBoolean("allowOff", false).apply();
            Bt.set(this, true);
            draw(true);
        } else {                         // только меняем вид плитки
            Bt.prefs(this).edit().putBoolean("fakeOff", !off).apply();
            draw(off);
        }
    }

    private void draw(boolean on) {
        Tile t = getQsTile();
        if (t == null) return;
        t.setLabel("Bluetooth");
        t.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.updateTile();
    }
}
