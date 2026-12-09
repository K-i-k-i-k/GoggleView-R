package mod.goggleview;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.wifi.WifiManager;
import android.os.Build;
import java.util.Date;

/* loaded from: classes3.dex */
public final class WifiReport {
    public static String build(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append("==== GoggleView report ====\n");
        dev(sb);
        tune(sb);
        wifi(context, sb);
        nets(context, sb);
        stat(sb);
        sb.append("\n");
        return sb.toString();
    }

    private static void dev(StringBuilder sb) {
        try {
            kv(sb, "Time", new Date());
            kv(sb, "App", "GoggleView R v0.1.8 (build 37)");
            kv(sb, "Phone manufacturer", Build.MANUFACTURER);
            kv(sb, "Phone model", Build.MODEL);
            kv(sb, "Phone device", Build.DEVICE);
            kv(sb, "Android", Build.VERSION.RELEASE);
            kv(sb, "Android SDK", String.valueOf(Build.VERSION.SDK_INT));
            kv(sb, "Build fingerprint", Build.FINGERPRINT);
        } catch (Throwable th) {
            err(sb, th);
        }
    }

    private static void err(StringBuilder sb, Throwable th) {
        sb.append("  (section failed) ");
        sb.append(th);
        sb.append('\n');
    }

    private static void kv(StringBuilder sb, String str, Object obj) {
        sb.append(str);
        sb.append(": ");
        sb.append(obj);
        sb.append('\n');
    }

    private static void nets(Context context, StringBuilder sb) {
        try {
            sb.append("\n==== Android networks (is the goggles Wi-Fi validated / preferred?) ====\n");
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getApplicationContext().getSystemService("connectivity");
            kv(sb, "Default network", connectivityManager.getActiveNetwork());
            for (Network network : connectivityManager.getAllNetworks()) {
                kv(sb, "Network", network);
                kv(sb, "  capabilities", connectivityManager.getNetworkCapabilities(network));
                kv(sb, "  link", connectivityManager.getLinkProperties(network));
            }
        } catch (Throwable th) {
            err(sb, th);
        }
    }

    private static void stat(StringBuilder sb) {
        try {
            sb.append("\n==== Live Wi-Fi receive counters (since app launch) ====\n");
            kv(sb, "Summary", WifiRx.liveStat());
        } catch (Throwable th) {
            err(sb, th);
        }
    }

    private static void tune(StringBuilder sb) {
        try {
            StringBuilder sb2 = new StringBuilder();
            sb2.append("recvBufferMB=");
            sb2.append(WifiTune.get(0));
            sb2.append(" lossWaitMs=");
            sb2.append(WifiTune.get(1));
            sb2.append(" resendMs=");
            sb2.append(WifiTune.get(2));
            sb2.append(" perfMode=");
            sb2.append(WifiTune.get(3));
            sb2.append(" frameWaitMs=");
            sb2.append(WifiTune.get(4));
            kv(sb, "Wi-Fi Liveview settings", sb2);
        } catch (Throwable th) {
            err(sb, th);
        }
    }

    private static void wifi(Context context, StringBuilder sb) {
        try {
            sb.append("\n==== Phone Wi-Fi link (goggles access point) ====\n");
            WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService("wifi");
            kv(sb, "Wi-Fi enabled", Boolean.valueOf(wifiManager.isWifiEnabled()));
            kv(sb, "Connection (SSID, RSSI, link speed, frequency)", wifiManager.getConnectionInfo());
            kv(sb, "DHCP", wifiManager.getDhcpInfo());
        } catch (Throwable th) {
            err(sb, th);
        }
    }
}
