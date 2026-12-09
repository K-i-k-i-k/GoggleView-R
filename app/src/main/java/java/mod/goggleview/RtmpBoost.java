package mod.goggleview;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.Build;

/* loaded from: classes5.dex */
public final class RtmpBoost {
    private static WifiManager.WifiLock lock;

    public static void down() {
        try {
            WifiManager.WifiLock wifiLock = lock;
            if (wifiLock != null) {
                if (wifiLock.isHeld()) {
                    wifiLock.release();
                }
                lock = null;
            }
        } catch (Throwable unused) {
        }
    }

    public static void up(Context context) {
        down();
        if (RtmpTune.boostOn()) {
            try {
                WifiManager.WifiLock createWifiLock = ((WifiManager) context.getApplicationContext().getSystemService("wifi")).createWifiLock(Build.VERSION.SDK_INT >= 29 ? 4 : 3, "gv-rtmp");
                createWifiLock.setReferenceCounted(false);
                createWifiLock.acquire();
                lock = createWifiLock;
            } catch (Throwable unused) {
            }
        }
    }
}
