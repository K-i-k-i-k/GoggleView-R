package mod.goggleview;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Process;

/* loaded from: classes3.dex */
public final class WifiBoost {
    private static WifiManager.WifiLock lock;

    private WifiBoost() {
    }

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
        try {
            Process.setThreadPriority(-16);
        } catch (Throwable unused) {
        }
        down();
        if (WifiTune.boostOn()) {
            try {
                WifiManager.WifiLock createWifiLock = ((WifiManager) context.getApplicationContext().getSystemService("wifi")).createWifiLock(Build.VERSION.SDK_INT >= 29 ? 4 : 3, "gv-wifi");
                createWifiLock.setReferenceCounted(false);
                createWifiLock.acquire();
                lock = createWifiLock;
            } catch (Throwable unused2) {
            }
        }
    }
}
