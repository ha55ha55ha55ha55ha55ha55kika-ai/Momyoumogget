package my.btguard;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public abstract class FakeTile extends TileService {
    abstract String key();
    public static class Bluetooth extends FakeTile { String key() { return "bt"; } }
    public static class Wifi extends FakeTile { String key() { return "wifi"; } }

    @Override public void onStartListening() { draw(!Bt.get(this, "fake_" + key()) && Bt.isOn(this, key())); }

    @Override public void onClick() {
        String k = key();
        if (!Bt.isOn(this, k)) {          // реально выключен: включаем
            Bt.put(this, "fake_" + k, false);
            Bt.put(this, "allow_" + k, false);
            Bt.set(this, k, true);
            draw(true);
        } else {                          // только меняем вид плитки
            boolean off = Bt.get(this, "fake_" + k);
            Bt.put(this, "fake_" + k, !off);
            draw(off);
        }
    }

    private void draw(boolean on) {
        Tile t = getQsTile();
        if (t == null) return;
        t.setLabel(Bt.name(key()));
        t.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.updateTile();
    }
}
