package mod.goggleview;

import android.os.SystemClock;
import fi.iki.elonen.NanoHTTPD;

/* loaded from: classes6.dex */
final class RtmpAuto {
    static boolean active;
    static int cap;
    static int expected;
    static long lastChange;

    final class Set implements Runnable {
        final int k;

        Set(int i) {
            this.k = i;
        }

        @Override // java.lang.Runnable
        public void run() {
            int i = this.k;
            try {
                RtmpCli.log("auto bitrate adjust");
                RtmpCli.setKbps(i);
                RtmpAuto.expected = i;
            } catch (Throwable th) {
            }
        }
    }

    static void down() {
        int i;
        long uptimeMillis = SystemClock.uptimeMillis();
        if (uptimeMillis - lastChange < 3000 || RtmpCli.tcFailed) {
            return;
        }
        int i2 = RtmpCli.kbps;
        if (i2 <= 0) {
            cap = 7000;
            i = NanoHTTPD.SOCKET_READ_TIMEOUT;
        } else {
            if (!active) {
                cap = i2;
            }
            i = (i2 * 3) / 4;
            if (i < 950) {
                i = 950;
            }
            if (i == i2) {
                return;
            }
        }
        active = true;
        lastChange = uptimeMillis;
        post(i);
    }

    static void post(int i) {
        new Thread(new Set(i)).start();
    }

    static void tick() {
        if (active) {
            int i = RtmpCli.kbps;
            if (i != expected) {
                active = false;
                return;
            }
            long uptimeMillis = SystemClock.uptimeMillis();
            if (uptimeMillis - lastChange >= 45000) {
                int i2 = cap;
                if (i >= i2) {
                    active = false;
                    return;
                }
                int i3 = (i / 10) + i + 1;
                if (i3 > i2) {
                    i3 = i2;
                }
                lastChange = uptimeMillis;
                post(i3);
            }
        }
    }
}
