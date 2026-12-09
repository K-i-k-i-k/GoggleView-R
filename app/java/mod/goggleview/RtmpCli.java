package mod.goggleview;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.media.MediaCodec;
import android.media.MediaCrypto;
import android.media.MediaFormat;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Surface;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.UByte;

/* loaded from: classes6.dex */
public final class RtmpCli {
    private static final String APP = "view";
    private static final String KEY = "goggleview";
    private static final int OUT_CHUNK = 4096;
    public static volatile int P = 4321;
    private static final String PK_IP = "rtmpcli_ip";
    private static final String PK_KBPS = "rtmpcli_kbps";
    private static final String PK_ON = "rtmpcli_on";
    public static final int PORT = 4321;
    private static final String PREF = "goggleview_prefs";
    private static final String TAG = "GvRtmp";
    private static volatile Context app;
    private static volatile boolean busy;
    private static volatile Session cur;
    private static int fpsCnt;
    private static long fpsT0;
    static volatile int kbps;
    private static volatile long lastFeed;
    private static volatile long lastTry;
    private static volatile boolean loaded;
    private static volatile boolean on;
    private static volatile boolean panelOpen;
    private static volatile byte[] pps;
    private static volatile int scanTotal;
    private static volatile boolean scanning;
    private static volatile byte[] sps;
    private static volatile int spsGen;
    private static volatile byte[] srcPps;
    private static volatile byte[] srcSps;
    private static volatile long statBytes;
    private static volatile long statFrames;
    private static volatile String stone;
    private static volatile Tc tc;
    static volatile boolean tcFailed;
    private static volatile String status = "Off";
    private static final AtomicInteger scanDone = new AtomicInteger();
    private static volatile String scanNet = "";
    private static final CopyOnWriteArrayList<String> scanFound = new CopyOnWriteArrayList<>();
    private static volatile String statHost = "";
    private static final Object LOCK = new Object();

    public static void autoKick() {
        if (!on || busy || stone != null || System.currentTimeMillis() - lastTry < 5000) {
            return;
        }
        startConnect();
    }

    public static void resetLock() {
        setStone(null);
    }

    static /* synthetic */ long access$1714(long j) {
        long j2 = statBytes + j;
        statBytes = j2;
        return j2;
    }

    static /* synthetic */ long access$1808() {
        long j = statFrames;
        statFrames = 1 + j;
        return j;
    }

    private RtmpCli() {
    }

    public static void init(Context context) {
        if (context != null) {
            if (app == null) {
                app = context.getApplicationContext();
            }
            if (!loaded) {
                loaded = true;
                SharedPreferences prefs = prefs();
                on = prefs.getBoolean(PK_ON, true);
                String string = prefs.getString(PK_IP, null);
                if (string == null || string.length() == 0) {
                }
                stone = null;
                prefs.getInt(PK_KBPS, 0);
                kbps = 0;
                status = on ? "Waiting for video feed" : "Off";
                log("RTMP Scanner init, enabled=" + on + ", locked=" + stone + ", bitrate=" + (kbps == 0 ? "original" : kbps + " kbps"));
            }
        }
    }

    public static String label(Context context) {
        init(context);
        return context.getSharedPreferences("gvr_ui", 0).getBoolean("wrtc_mode", false) ? "off".equals(WebRtcGlue.status()) ? "WebRTC Scanner" : "WebRTC Scanner ☑" : on ? "RTMP Scanner ☑" : "RTMP Scanner";
    }

    public static void stop() {
        Session session = cur;
        cur = null;
        if (session != null) {
            session.close("stopped");
        }
        stopTc();
        busy = false;
        scanning = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setOn(boolean z) {
        on = z;
        try {
            prefs().edit().putBoolean(PK_ON, z).apply();
        } catch (Throwable th) {
        }
        log("RTMP Scanner " + (z ? "ON" : "OFF"));
        if (z) {
            lastTry = 0L;
            status = "Waiting for video feed";
            return;
        }
        stop();
        setStone(null);
        scanFound.clear();
        scanDone.set(0);
        status = "Off";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setStone(String str) {
        stone = str;
        try {
            SharedPreferences.Editor edit = prefs().edit();
            if (str == null) {
                edit.remove(PK_IP);
            } else {
                edit.putString(PK_IP, str);
            }
            edit.apply();
        } catch (Throwable th) {
        }
        log(str == null ? "locked IP cleared" : "locked IP set: " + str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void setKbps(int i) {
        if (i != kbps) {
            kbps = i;
            tcFailed = false;
            try {
                prefs().edit().putInt(PK_KBPS, i).apply();
            } catch (Throwable th) {
            }
            log("bitrate set to " + (i == 0 ? "original" : i + " kbps"));
            stopTc();
            fpsCnt = 0;
            if (i == 0) {
                byte[] bArr = srcSps;
                byte[] bArr2 = srcPps;
                if (bArr != null && bArr2 != null) {
                    sps = bArr;
                    pps = bArr2;
                    spsGen++;
                }
            } else {
                sps = null;
                pps = null;
                spsGen++;
            }
            Session session = cur;
            if (session != null) {
                session.needKey = true;
            }
        }
    }

    private static boolean useTc() {
        return !tcFailed;
    }

    /* JADX WARN: Removed duplicated region for block: B:62:0x00e3 A[Catch: Throwable -> 0x00ec, TRY_ENTER, TryCatch #0 {Throwable -> 0x00ec, blocks: (B:8:0x0012, B:10:0x0018, B:12:0x0021, B:14:0x0027, B:16:0x0030, B:18:0x0034, B:20:0x0038, B:21:0x003a, B:22:0x0040, B:24:0x0044, B:26:0x0048, B:28:0x004e, B:30:0x0058, B:32:0x007a, B:34:0x0086, B:51:0x0108, B:54:0x0133, B:55:0x013d, B:57:0x0141, B:62:0x00e3, B:63:0x00e6, B:66:0x0146, B:68:0x014f, B:70:0x0159, B:72:0x015d, B:75:0x0153), top: B:7:0x0012 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static void feed(byte[] bArr) {
        Tc tc2;
        if (on && bArr != null && bArr.length >= 5) {
            long currentTimeMillis = System.currentTimeMillis();
            lastFeed = currentTimeMillis;
            try {
                if (useTc()) {
                    Au process = process(bArr, false);
                    Tc tc3 = tc;
                    if (tc3 != null && tc3.restartNeeded()) {
                        stopTc();
                        tc3 = null;
                        fpsCnt = 0;
                    }
                    if (tc3 == null) {
                        if (process.video) {
                            if (fpsCnt == 0) {
                                fpsT0 = currentTimeMillis;
                            }
                            fpsCnt++;
                        }
                        if (srcSps != null && srcPps != null && fpsCnt >= 24 && currentTimeMillis - fpsT0 > 150) {
                            double d = (fpsCnt * 1000.0d) / (currentTimeMillis - fpsT0);
                            int[] iArr = {24, 25, 30, 48, 50, 60, 90, 120};
                            int i = 30;
                            double d2 = 1.0E9d;
                            int length = iArr.length;
                            int i2 = 0;
                            while (i2 < length) {
                                int i3 = iArr[i2];
                                if (Math.abs(i3 - d) < d2) {
                                    d2 = Math.abs(i3 - d);
                                } else {
                                    i3 = i;
                                }
                                i2++;
                                i = i3;
                            }
                            try {
                                byte[] bArr2 = srcSps;
                                byte[] bArr3 = srcPps;
                                int i4 = kbps;
                                if (i4 <= 0) {
                                    i4 = 7000;
                                }
                                tc2 = Tc.start(bArr2, bArr3, i4, i);
                            } catch (Throwable th) {
                                th = th;
                                tc2 = tc3;
                            }
                            try {
                                tc = tc2;
                                log("re-encoder started " + tc2.w + "x" + tc2.h + " @" + i + "fps " + kbps + " kbps");
                                tc3 = tc2;
                            } catch (Throwable th2) {
                                th = th2;
                                tcFailed = true;
                                log("re-encoder failed (" + th + "), sending original video");
                                toast("Bitrate re-encode not supported on this device, sending original video");
                                byte[] bArr4 = srcSps;
                                byte[] bArr5 = srcPps;
                                if (bArr4 != null && bArr5 != null) {
                                    sps = bArr4;
                                    pps = bArr5;
                                    spsGen++;
                                }
                                Session session = cur;
                                if (session != null) {
                                    session.needKey = true;
                                }
                                tc3 = tc2;
                                if (tc3 != null) {
                                }
                                maybeStart(currentTimeMillis, true);
                                return;
                            }
                        }
                    }
                    if (tc3 != null) {
                        tc3.input(bArr);
                    }
                    maybeStart(currentTimeMillis, true);
                    return;
                }
                Au process2 = process(bArr, true);
                Session session2 = cur;
                if (session2 == null || session2.dead) {
                    maybeStart(currentTimeMillis, true);
                } else if (process2.video) {
                    session2.offer(process2.avcc, process2.key, currentTimeMillis);
                }
            } catch (Throwable th3) {
                log("feed error: " + th3);
            }
        }
    }

    private static final class Au {
        byte[] avcc;
        boolean key;
        boolean video;

        private Au() {
        }
    }

    private static Au process(byte[] bArr, boolean z) {
        Au au = new Au();
        int length = bArr.length;
        int i = -1;
        ArrayList arrayList = new ArrayList(4);
        int i2 = 0;
        while (i2 + 2 < length) {
            if (bArr[i2] == 0 && bArr[i2 + 1] == 0 && bArr[i2 + 2] == 1) {
                if (i >= 0) {
                    arrayList.add(new int[]{i, i2});
                }
                i = i2 + 3;
                i2 += 3;
            } else {
                i2++;
            }
        }
        if (i >= 0) {
            arrayList.add(new int[]{i, length});
        } else {
            arrayList.add(new int[]{0, length});
        }
        ArrayList arrayList2 = new ArrayList(4);
        Iterator it = arrayList.iterator();
        int i3 = 0;
        while (it.hasNext()) {
            int[] iArr = (int[]) it.next();
            int i4 = iArr[1];
            while (i4 > iArr[0] && bArr[i4 - 1] == 0) {
                i4--;
            }
            int i5 = i4 - iArr[0];
            if (i5 >= 1) {
                int i6 = bArr[iArr[0]] & 31;
                if (i6 == 7 || i6 == 8) {
                    byte[] bArr2 = new byte[i5];
                    System.arraycopy(bArr, iArr[0], bArr2, 0, i5);
                    if (z) {
                        if (i6 == 7) {
                            if (!Arrays.equals(bArr2, sps)) {
                                sps = bArr2;
                                spsGen++;
                            }
                        } else if (!Arrays.equals(bArr2, pps)) {
                            pps = bArr2;
                            spsGen++;
                        }
                    } else if (i6 == 7) {
                        srcSps = bArr2;
                    } else {
                        srcPps = bArr2;
                    }
                } else if (i6 == 1 || i6 == 5) {
                    au.video = true;
                    if (i6 == 5) {
                        au.key = true;
                    }
                    arrayList2.add(new int[]{iArr[0], i5});
                    i3 += i5 + 4;
                }
                i3 = i3;
            }
        }
        if (z && au.video) {
            byte[] bArr3 = new byte[i3];
            Iterator it2 = arrayList2.iterator();
            int i7 = 0;
            while (it2.hasNext()) {
                int[] iArr2 = (int[]) it2.next();
                int i8 = i7 + 1;
                bArr3[i7] = (byte) (iArr2[1] >>> 24);
                int i9 = i8 + 1;
                bArr3[i8] = (byte) (iArr2[1] >>> 16);
                int i10 = i9 + 1;
                bArr3[i9] = (byte) (iArr2[1] >>> 8);
                int i11 = i10 + 1;
                bArr3[i10] = (byte) iArr2[1];
                System.arraycopy(bArr, iArr2[0], bArr3, i11, iArr2[1]);
                i7 = iArr2[1] + i11;
            }
            au.avcc = bArr3;
        }
        return au;
    }

    static void emit(byte[] bArr) {
        if (on) {
            Au process = process(bArr, true);
            Session session = cur;
            if (!process.video || session == null || session.dead) {
                return;
            }
            session.offer(process.avcc, process.key, System.currentTimeMillis());
        }
    }

    private static void stopTc() {
        Tc tc2 = tc;
        tc = null;
        if (tc2 != null) {
            tc2.stop();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void maybeStart(long j, boolean z) {
        if (on && !busy) {
            Session session = cur;
            if ((session == null || session.dead) && j - lastTry >= 4000) {
                if (z) {
                    if (sps != null && pps != null) {
                        startConnect();
                        return;
                    }
                    return;
                }
                if (panelOpen && stone == null) {
                    startConnect();
                }
            }
        }
    }

    private static void startConnect() {
        synchronized (LOCK) {
            if (!busy) {
                busy = true;
                lastTry = System.currentTimeMillis();
                Thread thread = new Thread(new Runnable() { // from class: mod.goggleview.RtmpCli.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            RtmpCli.connectNow();
                        } catch (Throwable th) {
                            RtmpCli.log("connect error: " + th);
                        } finally {
                            boolean unused = RtmpCli.busy = false;
                            boolean unused2 = RtmpCli.scanning = false;
                            long unused3 = RtmpCli.lastTry = System.currentTimeMillis();
                        }
                    }
                }, "GvRtmpCli-scan");
                thread.setDaemon(true);
                thread.start();
            }
        }
    }

    private static boolean feedLive() {
        return (System.currentTimeMillis() - lastFeed >= 3000 || sps == null || pps == null) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void connectNow() {
        String str = stone;
        if (str != null) {
            if (feedLive()) {
                publishTo(str);
                return;
            } else {
                status = "Locked " + str + ", waiting for video feed";
                return;
            }
        }
        status = "Scanning network";
        List<String> scan = scan();
        if (scan.isEmpty()) {
            log("scan: no RTMP server found on the selected port");
            status = "No server found, retrying";
            return;
        }
        for (String str2 : scan) {
            if (on && stone == null) {
                if (feedLive()) {
                    if (publishTo(str2)) {
                        return;
                    }
                } else {
                    Session session = new Session(str2);
                    try {
                        session.probe();
                        setStone(str2);
                        status = "Locked " + str2 + ", waiting for video feed";
                        return;
                    } catch (Throwable th) {
                        log("probe " + str2 + " failed: " + th);
                    } finally {
                        session.close("probe done");
                    }
                }
            } else {
                return;
            }
        }
        status = "No RTMP server answered, retrying";
    }

    private static boolean publishTo(String str) {
        status = "Connecting to " + str;
        Session session = new Session(str);
        try {
            session.open();
            if (!on) {
                session.close("disabled");
                return true;
            }
            if (stone == null || !stone.equals(str)) {
                setStone(str);
            }
            cur = session;
            statHost = str;
            status = "Publishing to " + str;
            log("publishing to rtmp://" + str + ":" + P + "/" + APP + "");
            String str2 = "RTMP Scanner connected to " + str;
            Tc tc2 = tc;
            if (tc2 != null) {
                tc2.requestSync();
            }
            session.runSender();
            if (!on) {
                return true;
            }
            status = "Locked " + str + ", reconnecting";
            return true;
        } catch (Throwable th) {
            log("connect " + str + " failed: " + th);
            session.close("failed");
            if (on) {
                status = "Locked " + str + ", server not reachable";
            }
            return false;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:62:0x0148  */
    /* JADX WARN: Removed duplicated region for block: B:65:0x0154  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private static List<String> scan() {
        Throwable th;
        final CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();
        scanFound.clear();
        scanDone.set(0);
        final ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        String str = "";
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            String str2 = "";
            while (networkInterfaces != null) {
                try {
                    if (!networkInterfaces.hasMoreElements()) {
                        break;
                    }
                    NetworkInterface nextElement = networkInterfaces.nextElement();
                    if (nextElement.isUp() && !nextElement.isLoopback()) {
                        for (InterfaceAddress interfaceAddress : nextElement.getInterfaceAddresses()) {
                            InetAddress address = interfaceAddress.getAddress();
                            if ((address instanceof Inet4Address) && !address.isLoopbackAddress() && !address.isLinkLocalAddress()) {
                                byte[] address2 = address.getAddress();
                                arrayList2.add(address.getHostAddress());
                                short networkPrefixLength = interfaceAddress.getNetworkPrefixLength();
                                if (networkPrefixLength < 24) {
                                    networkPrefixLength = 24;
                                }
                                if (networkPrefixLength > 30) {
                                    networkPrefixLength = 30;
                                }
                                int i = ((address2[0] & UByte.MAX_VALUE) << 24) | ((address2[1] & UByte.MAX_VALUE) << 16) | ((address2[2] & UByte.MAX_VALUE) << 8) | (address2[3] & UByte.MAX_VALUE);
                                int i2 = ((-1) << (32 - networkPrefixLength)) & i;
                                int i3 = 1 << (32 - networkPrefixLength);
                                str = str2.length() == 0 ? ((i2 >>> 24) & 255) + "." + ((i2 >>> 16) & 255) + "." + ((i2 >>> 8) & 255) + ".0/" + ((int) networkPrefixLength) : str2;
                                for (int i4 = 1; i4 < i3 - 1; i4++) {
                                    int i5 = i2 + i4;
                                    if (i5 != i) {
                                        arrayList.add(((i5 >>> 24) & 255) + "." + ((i5 >>> 16) & 255) + "." + ((i5 >>> 8) & 255) + "." + (i5 & 255));
                                    }
                                }
                                str2 = str;
                            }
                        }
                    }
                } catch (Throwable th2) {
                    th = th2;
                    str = str2;
                    log("scan interfaces error: " + th);
                    if (!arrayList.isEmpty()) {
                    }
                }
            }
            str = str2;
        } catch (Throwable th3) {
            th = th3;
        }
        if (!arrayList.isEmpty()) {
            log("scan: no local network address");
            return copyOnWriteArrayList;
        }
        final int size = arrayList.size();
        scanTotal = size;
        scanNet = str;
        scanning = true;
        log("scan: probing " + size + " addresses on port " + P + " (own " + arrayList2 + ")");
        final AtomicInteger atomicInteger = new AtomicInteger();
        int min = Math.min(48, size);
        Thread[] threadArr = new Thread[min];
        for (int i6 = 0; i6 < min; i6++) {
            threadArr[i6] = new Thread(new Runnable() { // from class: mod.goggleview.RtmpCli.2
                @Override // java.lang.Runnable
                public void run() {
                    int andIncrement;
                    while (RtmpCli.on && (andIncrement = atomicInteger.getAndIncrement()) < size) {
                        String str3 = (String) arrayList.get(andIncrement);
                        Socket socket = new Socket();
                        try {
                            socket.connect(new InetSocketAddress(str3, RtmpCli.P), 350);
                            copyOnWriteArrayList.add(str3);
                            RtmpCli.scanFound.add(str3);
                            RtmpCli.scanDone.incrementAndGet();
                            try {
                                socket.close();
                            } catch (Throwable th4) {
                            }
                        } catch (Throwable th5) {
                            RtmpCli.scanDone.incrementAndGet();
                            try {
                                socket.close();
                            } catch (Throwable th6) {
                            }
                        }
                    }
                }
            }, "GvRtmpCli-probe");
            threadArr[i6].setDaemon(true);
            threadArr[i6].start();
        }
        for (Thread thread : threadArr) {
            try {
                thread.join();
            } catch (InterruptedException e) {
            }
        }
        scanning = false;
        log("scan: " + copyOnWriteArrayList.size() + " host(s) with port " + P + " open " + copyOnWriteArrayList);
        return new ArrayList(copyOnWriteArrayList);
    }

    public static void showPanel(Activity activity) {
        init(activity);
        log("RTMP Scanner panel opened");
        try {
            WebView webView = new WebView(activity);
            webView.getSettings().setJavaScriptEnabled(true);
            webView.addJavascriptInterface(new Bridge(), "G");
            webView.setBackgroundColor(-16777216);
            webView.setMinimumHeight((int) (activity.getResources().getDisplayMetrics().density * 360.0f));
            webView.loadUrl("file:///android_asset/rtmpc-panel.html");
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            builder.setTitle("RTMP Scanner");
            builder.setView(webView);
            builder.setPositiveButton("Close", (DialogInterface.OnClickListener) null);
            AlertDialog create = builder.create();
            create.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: mod.goggleview.RtmpCli.3
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialogInterface) {
                    boolean unused = RtmpCli.panelOpen = false;
                }
            });
            panelOpen = true;
            create.show();
            try {
                Class.forName("mod.goggleview.Sb").getMethod("dlg", Activity.class, Dialog.class).invoke(null, activity, create);
            } catch (Throwable th) {
            }
            try {
                Class<?> cls = Class.forName("mod.goggleview.WebRtcPanel");
                cls.getMethod("liftTitle", AlertDialog.class).invoke(null, create);
                cls.getMethod("addHotspotBtn", AlertDialog.class, Activity.class).invoke(null, create, activity);
            } catch (Throwable th2) {
            }
            try {
                Class.forName("mod.goggleview.UiUtil").getMethod("bold", AlertDialog.class).invoke(null, create);
            } catch (Throwable th3) {
            }
            try {
                create.getWindow().clearFlags(131080);
            } catch (Throwable th4) {
            }
            try {
                Button button = create.getButton(-1);
                button.setTextColor(-23552);
                button.setTypeface(Typeface.DEFAULT_BOLD);
            } catch (Throwable th5) {
            }
        } catch (Throwable th6) {
            panelOpen = false;
            log("panel error: " + th6);
        }
    }

    public static final class Bridge {
        public static Activity pa;
        static boolean wInit;

        @JavascriptInterface
        public String cam() {
            return GvrHome.camText();
        }

        @JavascriptInterface
        public void checkUpd() {
            Activity activity = GvrHome.act;
            if (activity != null) {
                activity.runOnUiThread(new GvrUpd());
            }
        }

        @JavascriptInterface
        public void full(int i) {
            GvrAbout.set(i);
            Activity activity = GvrHome.act;
            if (activity != null) {
                activity.runOnUiThread(new GvrFull(i));
            }
        }

        @JavascriptInterface
        public int getPort() {
            Activity activity = GvrHome.act;
            if (activity == null) {
                return RtmpCli.P;
            }
            int i = activity.getSharedPreferences("gvr_ui", 0).getInt("rport", 4321);
            if (i < 1000 || i > 9999) {
                i = 4321;
            }
            RtmpCli.P = i;
            return i;
        }

        @JavascriptInterface
        public void logActivated() {
            Activity activity = GvrHome.act;
            if (activity != null) {
                activity.runOnUiThread(new GvrLogFlag());
            }
        }

        @JavascriptInterface
        public boolean logOn() {
            Activity activity = GvrHome.act;
            if (activity == null) {
                return false;
            }
            return activity.getSharedPreferences("gvr_ui", 0).getBoolean("log", false);
        }

        @JavascriptInterface
        public void mapOpen() {
            GvMap.openFs();
        }

        @JavascriptInterface
        public int mapSlot() {
            if (GvrStack.on) {
                return GvrStack.slot;
            }
            return 0;
        }

        @JavascriptInterface
        public boolean mapSplit() {
            Context context = GvMap.c;
            if (context == null) {
                return false;
            }
            return GvMap.splitOn(context);
        }

        @JavascriptInterface
        public void mapToggle() {
            GvMap.toggleSplit();
        }

        @JavascriptInterface
        public boolean portBtn() {
            Activity activity = GvrHome.act;
            return activity != null && activity == pa;
        }

        @JavascriptInterface
        public String report() {
            try {
                return WifiReport.build(GvrHome.act);
            } catch (Throwable th) {
                return "Log unavailable";
            }
        }

        @JavascriptInterface
        public void saveLog() {
            Activity activity = GvrHome.act;
            if (activity != null) {
                activity.runOnUiThread(new GvrLogRun());
            }
        }

        @JavascriptInterface
        public void setPort(int i) {
            if (i < 1000 || i > 9999) {
                return;
            }
            RtmpCli.P = i;
            Activity activity = GvrHome.act;
            if (activity != null) {
                activity.getSharedPreferences("gvr_ui", 0).edit().putInt("rport", i).apply();
            }
        }

        @JavascriptInterface
        public void setPortBtn() {
            pa = GvrHome.act;
        }

        @JavascriptInterface
        public void setWmode(boolean z) {
            Activity activity = GvrHome.act;
            if (activity == null || RtmpCli.on || !"off".equals(WebRtcGlue.status())) {
                return;
            }
            activity.getSharedPreferences("gvr_ui", 0).edit().putBoolean("wrtc_mode", z).apply();
        }

        @JavascriptInterface
        public String source() {
            Activity activity = GvrHome.act;
            return activity instanceof MainActivity ? ((MainActivity) activity).srcText() : "";
        }

        @JavascriptInterface
        public String video() {
            return GvrHome.videoText();
        }

        @JavascriptInterface
        public int wbr() {
            Activity activity = GvrHome.act;
            if (activity == null) {
                return 0;
            }
            if (!wInit) {
                wInit = true;
                wsetbr(0);
            }
            SharedPreferences sharedPreferences = activity.getSharedPreferences("gv_webrtc", 0);
            WebRtcGlue.mn = sharedPreferences.getInt("mn", 950000);
            int i = sharedPreferences.getInt("mx", 2800000);
            WebRtcGlue.mx = i;
            if (i == 2800000) {
                return 0;
            }
            return i / 1000;
        }

        @JavascriptInterface
        public boolean wmode() {
            Activity activity = GvrHome.act;
            if (activity == null) {
                return false;
            }
            return activity.getSharedPreferences("gvr_ui", 0).getBoolean("wrtc_mode", false);
        }

        @JavascriptInterface
        public void wsetbr(int i) {
            int i2 = 950000;
            int i3 = 2800000;
            if (i > 0 && 950000 > (i3 = i * 1000)) {
                i2 = i3;
            }
            WebRtcGlue.mn = i2;
            WebRtcGlue.mx = i3;
            Activity activity = GvrHome.act;
            if (activity != null) {
                activity.getSharedPreferences("gv_webrtc", 0).edit().putInt("mn", i2).putInt("mx", i3).apply();
            }
        }

        @JavascriptInterface
        public String wstat() {
            return WebRtcGlue.stat();
        }

        @JavascriptInterface
        public String wstate() {
            return WebRtcGlue.status();
        }

        @JavascriptInterface
        public void wtoggle() {
            Activity activity = GvrHome.act;
            if (activity != null) {
                WebRtcGlue.toggle(activity);
            }
        }

        @JavascriptInterface
        public String info() {
            long currentTimeMillis = System.currentTimeMillis();
            if (RtmpCli.on) {
                RtmpCli.maybeStart(currentTimeMillis, currentTimeMillis - RtmpCli.lastFeed < 3000);
                if (RtmpCli.cur == null && !RtmpCli.busy && RtmpCli.stone != null && currentTimeMillis - RtmpCli.lastFeed >= 3000) {
                    String unused = RtmpCli.status = "Locked " + RtmpCli.stone + ", waiting for video feed";
                }
            }
            String str = RtmpCli.stone == null ? "" : RtmpCli.stone;
            StringBuilder sb = new StringBuilder();
            Iterator it = RtmpCli.scanFound.iterator();
            while (it.hasNext()) {
                String str2 = (String) it.next();
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(str2);
            }
            return (RtmpCli.on ? "1" : "0") + "|" + (RtmpCli.on ? RtmpCli.status : "Off") + "|" + str + "|" + (RtmpCli.scanning ? "1" : "0") + "|" + RtmpCli.scanDone.get() + "|" + RtmpCli.scanTotal + "|" + ((Object) sb) + "|" + RtmpCli.kbps + "|" + RtmpCli.scanNet + "|" + RtmpCli.statBytes + "|" + RtmpCli.statFrames + "|" + RtmpCli.statHost;
        }

        @JavascriptInterface
        public void toggle() {
            RtmpCli.setOn(!RtmpCli.on);
        }

        @JavascriptInterface
        public void setBitrate(int i) {
            RtmpCli.setKbps(i);
        }

        @JavascriptInterface
        public void rescan() {
            Session session = RtmpCli.cur;
            Session unused = RtmpCli.cur = null;
            if (session != null) {
                session.close("rescan");
            }
            RtmpCli.setStone(null);
            RtmpCli.scanFound.clear();
            RtmpCli.scanDone.set(0);
            long unused2 = RtmpCli.lastTry = 0L;
            if (RtmpCli.on) {
                String unused3 = RtmpCli.status = "Scanning network";
            }
        }
    }

    private static final class Session {
        long ackedAt;
        long camAt;
        volatile boolean connectOk;
        volatile boolean createdOk;
        volatile boolean dead;
        long frames;
        long gpsAt;
        String gpsLast;
        final String host;
        DataInputStream in;
        OutputStream out;
        volatile boolean publishErr;
        volatile boolean publishOk;
        long recv;
        long sent;
        Socket sock;
        volatile int streamId;
        int winAck;
        final Object wlock = new Object();
        final ArrayBlockingQueue<Object[]> q = new ArrayBlockingQueue<>(30);
        volatile boolean needKey = true;
        long t0 = -1;
        int hdrGen = -1;
        int inChunk = 128;
        int outChunk = 128;

        void sendCam() {
            try {
                long currentTimeMillis = System.currentTimeMillis();
                if ((-(this.camAt - currentTimeMillis)) >= 1000) {
                    this.camAt = currentTimeMillis;
                    String camText = GvrHome.camText();
                    if (camText == null || camText.length() == 0) {
                        return;
                    }
                    sendMsg(5, 18, this.streamId, 0L, new Amf().str("onGvCam").str(camText).bytes());
                }
            } catch (Throwable th) {
            }
        }

        void sendGps() {
            try {
                long currentTimeMillis = System.currentTimeMillis();
                if ((-(this.gpsAt - currentTimeMillis)) >= 250) {
                    this.gpsAt = currentTimeMillis;
                    String snapshot = DumlProbe.snapshot();
                    if (snapshot == null || snapshot.length() == 0 || snapshot.equals(this.gpsLast)) {
                        return;
                    }
                    this.gpsLast = snapshot;
                    sendMsg(5, 18, this.streamId, 0L, new Amf().str("onGvGps").str(snapshot).bytes());
                }
            } catch (Throwable th) {
            }
        }

        Session(String str) {
            this.host = str;
        }

        void connectSock() throws Exception {
            this.sock = new Socket();
            this.sock.setTcpNoDelay(true);
            this.sock.connect(new InetSocketAddress(this.host, RtmpCli.P), 2500);
            this.sock.setSoTimeout(0);
            this.out = this.sock.getOutputStream();
            this.in = new DataInputStream(this.sock.getInputStream());
            handshake();
        }

        void probe() throws Exception {
            connectSock();
        }

        void open() throws Exception {
            connectSock();
            Thread thread = new Thread(new Runnable() { // from class: mod.goggleview.RtmpCli.Session.1
                @Override // java.lang.Runnable
                public void run() {
                    Session.this.readLoop();
                }
            }, "GvRtmpCli-read");
            thread.setDaemon(true);
            thread.start();
            byte[] bArr = new byte[4];
            RtmpCli.put32(bArr, 0, RtmpCli.OUT_CHUNK);
            sendMsg(2, 1, 0, 0L, bArr);
            this.outChunk = RtmpCli.OUT_CHUNK;
            Amf amf = new Amf();
            amf.str("connect").num(1.0d).objStart();
            amf.prop("app", RtmpCli.APP).prop("type", "nonprivate").prop("flashVer", "FMLE/3.0 (compatible; GoggleView)").prop("tcUrl", "rtmp://" + this.host + ":" + RtmpCli.P + "/" + RtmpCli.APP).objEnd();
            sendMsg(3, 20, 0, 0L, amf.bytes());
            waitFor(0, 4000L, "connect");
            if (!this.connectOk) {
                throw new IOException("connect rejected or no reply");
            }
            byte[] bArr2 = new byte[4];
            RtmpCli.put32(bArr2, 0, 2500000);
            sendMsg(2, 5, 0, 0L, bArr2);
            Amf amf2 = new Amf();
            amf2.str("releaseStream").num(2.0d).nul().str("");
            sendMsg(3, 20, 0, 0L, amf2.bytes());
            Amf amf3 = new Amf();
            amf3.str("FCPublish").num(3.0d).nul().str("");
            sendMsg(3, 20, 0, 0L, amf3.bytes());
            Amf amf4 = new Amf();
            amf4.str("createStream").num(4.0d).nul();
            sendMsg(3, 20, 0, 0L, amf4.bytes());
            waitFor(1, 4000L, "createStream");
            if (!this.createdOk) {
                throw new IOException("createStream failed");
            }
            Amf amf5 = new Amf();
            amf5.str("publish").num(5.0d).nul().str("").str("live");
            sendMsg(4, 20, this.streamId, 0L, amf5.bytes());
            waitFor(2, 4000L, "publish");
            if (this.publishErr) {
                throw new IOException("publish rejected");
            }
            Amf amf6 = new Amf();
            amf6.str("@setDataFrame").str("onMetaData").ecmaStart(2).prop("videocodecid", 7.0d).prop("stereo", false);
            amf6.ecmaEnd();
            sendMsg(5, 18, this.streamId, 0L, amf6.bytes());
        }

        void waitFor(int i, long j, String str) throws Exception {
            long currentTimeMillis = System.currentTimeMillis() + j;
            while (System.currentTimeMillis() < currentTimeMillis && !this.dead) {
                if (i != 0 || !this.connectOk) {
                    if (i != 1 || !this.createdOk) {
                        if (i != 2 || (!this.publishOk && !this.publishErr)) {
                            try {
                                Thread.sleep(20L);
                            } catch (InterruptedException e) {
                            }
                        } else {
                            return;
                        }
                    } else {
                        return;
                    }
                } else {
                    return;
                }
            }
            if (i != 2 || this.publishErr) {
                if (this.dead) {
                    throw new IOException("closed during " + str);
                }
            } else {
                RtmpCli.log("no explicit publish status; continuing");
            }
        }

        void handshake() throws Exception {
            byte[] bArr = new byte[1537];
            new Random().nextBytes(bArr);
            bArr[0] = 3;
            for (int i = 1; i <= 8; i++) {
                bArr[i] = 0;
            }
            this.out.write(bArr);
            this.out.flush();
            this.sock.setSoTimeout(3000);
            int read = this.in.read();
            if (read != 3) {
                throw new IOException("not RTMP (S0=" + read + ")");
            }
            byte[] bArr2 = new byte[1536];
            this.in.readFully(bArr2);
            this.out.write(bArr2);
            this.out.flush();
            this.in.readFully(new byte[1536]);
            this.sock.setSoTimeout(0);
        }

        void sendMsg(int i, int i2, int i3, long j, byte[] bArr) throws IOException {
            sendMsg(i, i2, i3, j, bArr, 0, bArr.length);
        }

        void sendMsg(int i, int i2, int i3, long j, byte[] bArr, int i4, int i5) throws IOException {
            byte[] bArr2;
            synchronized (this.wlock) {
                if (this.dead) {
                    throw new IOException("closed");
                }
                boolean z = j >= 16777215;
                byte[] bArr3 = new byte[16];
                bArr3[0] = (byte) i;
                long j2 = z ? 16777215L : j;
                bArr3[1] = (byte) (j2 >>> 16);
                bArr3[2] = (byte) (j2 >>> 8);
                bArr3[3] = (byte) j2;
                bArr3[4] = (byte) (i5 >>> 16);
                bArr3[5] = (byte) (i5 >>> 8);
                bArr3[6] = (byte) i5;
                bArr3[7] = (byte) i2;
                bArr3[8] = (byte) i3;
                bArr3[9] = (byte) (i3 >>> 8);
                bArr3[10] = (byte) (i3 >>> 16);
                bArr3[11] = (byte) (i3 >>> 24);
                if (!z) {
                    this.out.write(bArr3, 0, 12);
                    bArr2 = null;
                } else {
                    byte[] bArr4 = new byte[4];
                    RtmpCli.put32(bArr4, 0, (int) j);
                    this.out.write(bArr3, 0, 12);
                    this.out.write(bArr4);
                    bArr2 = bArr4;
                }
                int i6 = this.outChunk;
                int i7 = 0;
                while (i7 < i5) {
                    int min = Math.min(i6, i5 - i7);
                    this.out.write(bArr, i4 + i7, min);
                    i7 += min;
                    if (i7 < i5) {
                        this.out.write(i | 192);
                        if (z) {
                            this.out.write(bArr2);
                        }
                    }
                }
                this.out.flush();
            }
        }

        void readLoop() {
            long[] jArr = new long[64];
            int[] iArr = new int[64];
            int[] iArr2 = new int[64];
            byte[][] bArr = new byte[64][];
            int[] iArr3 = new int[64];
            while (!this.dead) {
                try {
                    int readUnsignedByte = this.in.readUnsignedByte();
                    this.recv++;
                    int i = readUnsignedByte >> 6;
                    int i2 = readUnsignedByte & 63;
                    if (i2 == 0) {
                        i2 = this.in.readUnsignedByte() + 64;
                        this.recv++;
                    } else if (i2 == 1) {
                        i2 = this.in.readUnsignedByte() + 64 + (this.in.readUnsignedByte() << 8);
                        this.recv += 2;
                    }
                    int i3 = i2 & 63;
                    if (i <= 2) {
                        long readUnsignedByte2 = (this.in.readUnsignedByte() << 16) | (this.in.readUnsignedByte() << 8) | this.in.readUnsignedByte();
                        this.recv += 3;
                        if (i <= 1) {
                            iArr[i3] = (this.in.readUnsignedByte() << 16) | (this.in.readUnsignedByte() << 8) | this.in.readUnsignedByte();
                            iArr2[i3] = this.in.readUnsignedByte();
                            this.recv += 4;
                        }
                        if (i == 0) {
                            this.in.readUnsignedByte();
                            this.in.readUnsignedByte();
                            this.in.readUnsignedByte();
                            this.in.readUnsignedByte();
                            this.recv += 4;
                        }
                        if (readUnsignedByte2 == 16777215) {
                            this.in.readInt();
                            this.recv += 4;
                        }
                        jArr[i3] = readUnsignedByte2;
                    } else if (jArr[i3] == 16777215) {
                        this.in.readInt();
                        this.recv += 4;
                    }
                    if (bArr[i3] == null) {
                        bArr[i3] = new byte[Math.max(iArr[i3], 1)];
                        iArr3[i3] = 0;
                    }
                    int min = Math.min(iArr[i3] - iArr3[i3], this.inChunk);
                    if (iArr[i3] > bArr[i3].length) {
                        bArr[i3] = Arrays.copyOf(bArr[i3], iArr[i3]);
                    }
                    this.in.readFully(bArr[i3], iArr3[i3], min);
                    this.recv += min;
                    iArr3[i3] = min + iArr3[i3];
                    if (iArr3[i3] >= iArr[i3]) {
                        byte[] bArr2 = bArr[i3];
                        int i4 = iArr[i3];
                        bArr[i3] = null;
                        iArr3[i3] = 0;
                        handle(iArr2[i3], bArr2, i4);
                    }
                    if (this.winAck > 0 && this.recv - this.ackedAt >= this.winAck) {
                        this.ackedAt = this.recv;
                        byte[] bArr3 = new byte[4];
                        RtmpCli.put32(bArr3, 0, (int) this.recv);
                        sendMsg(2, 3, 0, 0L, bArr3);
                    }
                } catch (Throwable th) {
                    if (!this.dead) {
                        RtmpCli.log("read ended: " + th);
                    }
                    close("read ended");
                    return;
                }
            }
        }

        void handle(int i, byte[] bArr, int i2) throws IOException {
            if (i == 1 && i2 >= 4) {
                this.inChunk = RtmpCli.get32(bArr, 0) & Integer.MAX_VALUE;
                if (this.inChunk < 1) {
                    this.inChunk = 128;
                    return;
                }
                return;
            }
            if (i == 5 && i2 >= 4) {
                this.winAck = RtmpCli.get32(bArr, 0);
                return;
            }
            if (i == 4 && i2 >= 6) {
                if ((((bArr[0] & UByte.MAX_VALUE) << 8) | (bArr[1] & UByte.MAX_VALUE)) == 6) {
                    byte[] bArr2 = new byte[6];
                    bArr2[1] = 7;
                    System.arraycopy(bArr, 2, bArr2, 2, 4);
                    sendMsg(2, 4, 0, 0L, bArr2);
                    return;
                }
                return;
            }
            if (i == 20) {
                String str = new String(bArr, 0, i2, "ISO-8859-1");
                if (str.contains("_error")) {
                    RtmpCli.log("server error reply: " + RtmpCli.printable(str));
                }
                if (str.startsWith("\u0002\u0000\u0007_result") && 19 <= i2 && bArr[10] == 0) {
                    int longBitsToDouble = (int) Double.longBitsToDouble(RtmpCli.getLong(bArr, 11));
                    if (longBitsToDouble == 1) {
                        this.connectOk = true;
                    } else if (longBitsToDouble == 4) {
                        int i3 = 19;
                        while (i3 < i2 && bArr[i3] != 0) {
                            i3++;
                        }
                        if (i3 + 9 <= i2) {
                            this.streamId = (int) Double.longBitsToDouble(RtmpCli.getLong(bArr, i3 + 1));
                            this.createdOk = true;
                        }
                    }
                }
                if (!str.contains("NetStream.Publish.Start")) {
                    if (str.contains("NetStream.Publish.BadName") || str.contains("NetStream.Publish.Denied") || str.contains("NetStream.Publish.Rejected")) {
                        this.publishErr = true;
                        RtmpCli.log("publish refused: " + RtmpCli.printable(str));
                        return;
                    }
                    return;
                }
                this.publishOk = true;
            }
        }

        void offer(byte[] bArr, boolean z, long j) {
            RtmpAuto.tick();
            if (!this.dead && !this.q.offer(new Object[]{bArr, Boolean.valueOf(z), Long.valueOf(j)})) {
                this.q.clear();
                this.needKey = true;
                RtmpCli.log("send queue full - dropping to next keyframe");
                RtmpAuto.down();
            }
        }

        /* JADX WARN: Code restructure failed: missing block: B:51:0x0036, code lost:
        
            close("video feed stopped");
         */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
        */
        void runSender() {
            long j;
            long currentTimeMillis = System.currentTimeMillis();
            while (true) {
                try {
                    if (this.dead || !RtmpCli.on) {
                        break;
                    }
                    Object[] poll = this.q.poll(1000L, TimeUnit.MILLISECONDS);
                    long currentTimeMillis2 = System.currentTimeMillis();
                    sendCam();
                    sendGps();
                    if (currentTimeMillis2 - RtmpCli.lastFeed > 10000) {
                        break;
                    }
                    if (poll != null) {
                        byte[] bArr = (byte[]) poll[0];
                        boolean booleanValue = ((Boolean) poll[1]).booleanValue();
                        long longValue = ((Long) poll[2]).longValue();
                        if (this.needKey) {
                            if (booleanValue) {
                                this.needKey = false;
                            }
                        }
                        if (this.t0 < 0) {
                            this.t0 = longValue;
                        }
                        long max = Math.max(0L, longValue - this.t0);
                        if (this.hdrGen != RtmpCli.spsGen) {
                            byte[] bArr2 = RtmpCli.sps;
                            byte[] bArr3 = RtmpCli.pps;
                            if (bArr2 != null && bArr3 != null && bArr2.length >= 4) {
                                byte[] bArr4 = new byte[bArr2.length + 13 + 3 + bArr3.length];
                                bArr4[0] = 23;
                                bArr4[1] = 0;
                                bArr4[2] = 0;
                                bArr4[3] = 0;
                                bArr4[4] = 0;
                                bArr4[5] = 1;
                                bArr4[6] = bArr2[1];
                                bArr4[7] = bArr2[2];
                                bArr4[8] = bArr2[3];
                                bArr4[9] = -1;
                                bArr4[10] = -31;
                                bArr4[11] = (byte) (bArr2.length >> 8);
                                bArr4[12] = (byte) bArr2.length;
                                System.arraycopy(bArr2, 0, bArr4, 13, bArr2.length);
                                int length = bArr2.length + 13;
                                int i = length + 1;
                                bArr4[length] = 1;
                                int i2 = i + 1;
                                bArr4[i] = (byte) (bArr3.length >> 8);
                                bArr4[i2] = (byte) bArr3.length;
                                System.arraycopy(bArr3, 0, bArr4, i2 + 1, bArr3.length);
                                sendMsg(6, 9, this.streamId, max, bArr4);
                                this.hdrGen = RtmpCli.spsGen;
                                RtmpCli.log("sent AVC sequence header (SPS " + bArr2.length + " B, PPS " + bArr3.length + " B)");
                            }
                        }
                        byte[] bArr5 = new byte[bArr.length + 5];
                        bArr5[0] = (byte) (booleanValue ? 23 : 39);
                        bArr5[1] = 1;
                        System.arraycopy(bArr, 0, bArr5, 5, bArr.length);
                        sendMsg(6, 9, this.streamId, max, bArr5);
                        this.sent += bArr5.length;
                        this.frames++;
                        RtmpCli.access$1714(bArr5.length);
                        RtmpCli.access$1808();
                        if (currentTimeMillis2 - currentTimeMillis > 10000) {
                            RtmpCli.log("client stats: " + this.frames + " frames, " + (this.sent / 1024) + " KiB sent to " + this.host);
                            j = currentTimeMillis2;
                        } else {
                            j = currentTimeMillis;
                        }
                        currentTimeMillis = j;
                    }
                } catch (Throwable th) {
                    RtmpCli.log("send ended: " + th);
                    close("send error");
                }
            }
            close("sender done");
        }

        void close(String str) {
            if (!this.dead) {
                this.dead = true;
                if (this.frames > 0 || this.streamId != 0) {
                    RtmpCli.log("client closed (" + str + ") host=" + this.host + " frames=" + this.frames);
                }
                try {
                    if (this.sock != null) {
                        this.sock.close();
                    }
                } catch (Throwable th) {
                }
                if (RtmpCli.cur == this) {
                    Session unused = RtmpCli.cur = null;
                }
            }
        }
    }

    private static final class Tc {
        MediaCodec dec;
        MediaCodec enc;
        boolean gotKey;
        int h;
        final byte[] sps0;
        Surface surf;
        int w;
        volatile boolean run = true;
        final ArrayBlockingQueue<byte[]> q = new ArrayBlockingQueue<>(40);

        Tc(byte[] bArr) {
            this.sps0 = bArr;
        }

        static Tc start(byte[] bArr, byte[] bArr2, int i, int i2) throws Exception {
            int[] spsSize = RtmpCli.spsSize(bArr);
            if (spsSize == null || spsSize[0] < 16 || spsSize[1] < 16) {
                throw new IOException("cannot read video size");
            }
            Tc tc = new Tc(bArr);
            tc.w = spsSize[0];
            tc.h = spsSize[1];
            try {
                MediaFormat createVideoFormat = MediaFormat.createVideoFormat("video/avc", tc.w, tc.h);
                createVideoFormat.setInteger("color-format", 2130708361);
                createVideoFormat.setInteger("bitrate", i * 1000);
                createVideoFormat.setInteger("frame-rate", i2);
                createVideoFormat.setInteger("i-frame-interval", 1);
                try {
                    createVideoFormat.setInteger("bitrate-mode", 2);
                } catch (Throwable th) {
                }
                try {
                    createVideoFormat.setInteger("max-b-frames", 0);
                } catch (Throwable th2) {
                }
                try {
                    createVideoFormat.setInteger("latency", 1);
                } catch (Throwable th3) {
                }
                try {
                    createVideoFormat.setInteger("priority", 0);
                } catch (Throwable th4) {
                }
                tc.enc = MediaCodec.createEncoderByType("video/avc");
                tc.enc.configure(createVideoFormat, (Surface) null, (MediaCrypto) null, 1);
                tc.surf = tc.enc.createInputSurface();
                tc.enc.start();
                MediaFormat createVideoFormat2 = MediaFormat.createVideoFormat("video/avc", tc.w, tc.h);
                createVideoFormat2.setByteBuffer("csd-0", ByteBuffer.wrap(withStart(bArr)));
                createVideoFormat2.setByteBuffer("csd-1", ByteBuffer.wrap(withStart(bArr2)));
                try {
                    createVideoFormat2.setInteger("priority", 1);
                } catch (Throwable th5) {
                }
                try {
                    createVideoFormat2.setInteger("priority", 0);
                } catch (Throwable th6) {
                }
                tc.dec = MediaCodec.createDecoderByType("video/avc");
                tc.dec.configure(createVideoFormat2, tc.surf, (MediaCrypto) null, 0);
                tc.dec.start();
                tc.spawn();
                return tc;
            } catch (Throwable th7) {
                tc.stop();
                throw new IOException(th7.toString());
            }
        }

        private static byte[] withStart(byte[] bArr) {
            byte[] bArr2 = new byte[bArr.length + 4];
            bArr2[3] = 1;
            System.arraycopy(bArr, 0, bArr2, 4, bArr.length);
            return bArr2;
        }

        void spawn() {
            Thread thread = new Thread(new Runnable() { // from class: mod.goggleview.RtmpCli.Tc.1
                @Override // java.lang.Runnable
                public void run() {
                    Tc.this.feedLoop();
                }
            }, "GvRtmpCli-dec-in");
            Thread thread2 = new Thread(new Runnable() { // from class: mod.goggleview.RtmpCli.Tc.2
                @Override // java.lang.Runnable
                public void run() {
                    Tc.this.decOutLoop();
                }
            }, "GvRtmpCli-dec-out");
            Thread thread3 = new Thread(new Runnable() { // from class: mod.goggleview.RtmpCli.Tc.3
                @Override // java.lang.Runnable
                public void run() {
                    Tc.this.encLoop();
                }
            }, "GvRtmpCli-enc-out");
            thread.setDaemon(true);
            thread2.setDaemon(true);
            thread3.setDaemon(true);
            thread.start();
            thread2.start();
            thread3.start();
        }

        boolean restartNeeded() {
            byte[] bArr = RtmpCli.srcSps;
            if (bArr == null || Arrays.equals(bArr, this.sps0)) {
                return false;
            }
            int[] spsSize = RtmpCli.spsSize(bArr);
            return (spsSize == null || (spsSize[0] == this.w && spsSize[1] == this.h)) ? false : true;
        }

        void input(byte[] bArr) {
            boolean z;
            if (this.run) {
                if (!this.gotKey) {
                    int i = 0;
                    while (true) {
                        if (i + 3 >= bArr.length) {
                            z = false;
                            break;
                        } else {
                            if (bArr[i] == 0 && bArr[i + 1] == 0 && bArr[i + 2] == 1 && (bArr[i + 3] & 31) == 5) {
                                z = true;
                                break;
                            }
                            i++;
                        }
                    }
                    if (z) {
                        this.gotKey = true;
                    } else {
                        return;
                    }
                }
                if (!this.q.offer(bArr)) {
                    this.q.clear();
                    this.gotKey = false;
                }
            }
        }

        void requestSync() {
            try {
                Bundle bundle = new Bundle();
                bundle.putInt("request-sync", 0);
                this.enc.setParameters(bundle);
            } catch (Throwable th) {
            }
        }

        void feedLoop() {
            while (this.run) {
                try {
                    byte[] poll = this.q.poll(500L, TimeUnit.MILLISECONDS);
                    if (poll != null) {
                        int dequeueInputBuffer = this.dec.dequeueInputBuffer(20000L);
                        if (dequeueInputBuffer < 0) {
                            this.gotKey = false;
                            this.q.clear();
                        } else {
                            ByteBuffer inputBuffer = this.dec.getInputBuffer(dequeueInputBuffer);
                            inputBuffer.clear();
                            inputBuffer.put(poll, 0, Math.min(poll.length, inputBuffer.capacity()));
                            this.dec.queueInputBuffer(dequeueInputBuffer, 0, Math.min(poll.length, inputBuffer.capacity()), System.nanoTime() / 1000, 0);
                        }
                    }
                } catch (Throwable th) {
                    if (this.run) {
                        RtmpCli.log("re-encoder input ended: " + th);
                        return;
                    }
                    return;
                }
            }
        }

        void decOutLoop() {
            MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
            while (this.run) {
                try {
                    int dequeueOutputBuffer = this.dec.dequeueOutputBuffer(bufferInfo, 20000L);
                    if (dequeueOutputBuffer >= 0) {
                        this.dec.releaseOutputBuffer(dequeueOutputBuffer, true);
                    }
                } catch (Throwable th) {
                    if (this.run) {
                        RtmpCli.log("re-encoder decoder ended: " + th);
                        return;
                    }
                    return;
                }
            }
        }

        void encLoop() {
            MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
            while (this.run) {
                try {
                    int dequeueOutputBuffer = this.enc.dequeueOutputBuffer(bufferInfo, 20000L);
                    if (dequeueOutputBuffer >= 0) {
                        if (bufferInfo.size > 0) {
                            ByteBuffer outputBuffer = this.enc.getOutputBuffer(dequeueOutputBuffer);
                            byte[] bArr = new byte[bufferInfo.size];
                            outputBuffer.position(bufferInfo.offset);
                            outputBuffer.limit(bufferInfo.offset + bufferInfo.size);
                            outputBuffer.get(bArr);
                            RtmpCli.emit(bArr);
                        }
                        this.enc.releaseOutputBuffer(dequeueOutputBuffer, false);
                    }
                } catch (Throwable th) {
                    if (this.run) {
                        RtmpCli.log("re-encoder encoder ended: " + th);
                        return;
                    }
                    return;
                }
            }
        }

        void stop() {
            this.run = false;
            try {
                if (this.dec != null) {
                    this.dec.stop();
                }
            } catch (Throwable th) {
            }
            try {
                if (this.dec != null) {
                    this.dec.release();
                }
            } catch (Throwable th2) {
            }
            try {
                if (this.enc != null) {
                    this.enc.stop();
                }
            } catch (Throwable th3) {
            }
            try {
                if (this.enc != null) {
                    this.enc.release();
                }
            } catch (Throwable th4) {
            }
            try {
                if (this.surf != null) {
                    this.surf.release();
                }
            } catch (Throwable th5) {
            }
        }
    }

    private static final class Bits {
        final byte[] b;
        int p;

        Bits(byte[] bArr) {
            this.b = bArr;
        }

        int u(int i) {
            int i2 = 0;
            for (int i3 = 0; i3 < i; i3++) {
                int i4 = this.p >> 3;
                i2 = (i2 << 1) | (i4 < this.b.length ? (this.b[i4] >> (7 - (this.p & 7))) & 1 : 0);
                this.p++;
            }
            return i2;
        }

        int ue() {
            int i = 0;
            while (u(1) == 0 && i < 32) {
                i++;
            }
            if (i == 0) {
                return 0;
            }
            return ((1 << i) - 1) + u(i);
        }

        int se() {
            int ue = ue();
            return (ue & 1) == 1 ? (ue + 1) / 2 : -(ue / 2);
        }
    }

    static int[] spsSize(byte[] bArr) {
        int ue;
        int i;
        int i2;
        int i3;
        int i4;
        try {
            byte[] bArr2 = new byte[bArr.length];
            int i5 = 0;
            int i6 = 0;
            for (int i7 = 1; i7 < bArr.length; i7++) {
                if (i5 < 2 || bArr[i7] != 3) {
                    i5 = bArr[i7] == 0 ? i5 + 1 : 0;
                    bArr2[i6] = bArr[i7];
                    i6++;
                } else {
                    i5 = 0;
                }
            }
            Bits bits = new Bits(Arrays.copyOf(bArr2, i6));
            int u = bits.u(8);
            bits.u(8);
            bits.u(8);
            bits.ue();
            if (u == 100 || u == 110 || u == 122 || u == 244 || u == 44 || u == 83 || u == 86 || u == 118 || u == 128 || u == 138 || u == 139 || u == 134 || u == 135) {
                ue = bits.ue();
                if (ue == 3) {
                    bits.u(1);
                }
                bits.ue();
                bits.ue();
                bits.u(1);
                if (bits.u(1) == 1) {
                    int i8 = ue != 3 ? 8 : 12;
                    int i9 = 0;
                    while (i9 < i8) {
                        if (bits.u(1) == 1) {
                            int i10 = i9 < 6 ? 16 : 64;
                            int i11 = 8;
                            int i12 = 8;
                            for (int i13 = 0; i13 < i10; i13++) {
                                if (i11 != 0) {
                                    i11 = ((bits.se() + i12) + 256) % 256;
                                }
                                if (i11 != 0) {
                                    i12 = i11;
                                }
                            }
                        }
                        i9++;
                    }
                }
            } else {
                ue = 1;
            }
            bits.ue();
            int ue2 = bits.ue();
            if (ue2 == 0) {
                bits.ue();
            } else if (ue2 == 1) {
                bits.u(1);
                bits.se();
                bits.se();
                int ue3 = bits.ue();
                for (int i14 = 0; i14 < ue3; i14++) {
                    bits.se();
                }
            }
            bits.ue();
            bits.u(1);
            int ue4 = bits.ue() + 1;
            int ue5 = bits.ue() + 1;
            int u2 = bits.u(1);
            if (u2 == 0) {
                bits.u(1);
            }
            bits.u(1);
            if (bits.u(1) == 1) {
                i4 = bits.ue();
                i3 = bits.ue();
                int ue6 = bits.ue();
                i = bits.ue();
                i2 = ue6;
            } else {
                i = 0;
                i2 = 0;
                i3 = 0;
                i4 = 0;
            }
            return new int[]{(ue4 * 16) - (((ue == 0 || ue == 3) ? 1 : 2) * (i3 + i4)), (((2 - u2) * ue5) * 16) - ((i + i2) * ((2 - u2) * ((ue == 0 || ue == 3) ? 1 : 2)))};
        } catch (Throwable th) {
            return null;
        }
    }

    private static final class Amf {
        private final ByteArrayOutputStream b;

        private Amf() {
            this.b = new ByteArrayOutputStream();
        }

        Amf str(String str) {
            byte[] utf = utf(str);
            this.b.write(2);
            this.b.write(utf.length >> 8);
            this.b.write(utf.length);
            this.b.write(utf, 0, utf.length);
            return this;
        }

        Amf num(double d) {
            this.b.write(0);
            long doubleToLongBits = Double.doubleToLongBits(d);
            for (int i = 7; i >= 0; i--) {
                this.b.write((int) (doubleToLongBits >>> (i * 8)));
            }
            return this;
        }

        Amf nul() {
            this.b.write(5);
            return this;
        }

        Amf objStart() {
            this.b.write(3);
            return this;
        }

        Amf objEnd() {
            this.b.write(0);
            this.b.write(0);
            this.b.write(9);
            return this;
        }

        Amf ecmaStart(int i) {
            this.b.write(8);
            this.b.write(0);
            this.b.write(0);
            this.b.write(0);
            this.b.write(i);
            return this;
        }

        Amf ecmaEnd() {
            return objEnd();
        }

        private void key(String str) {
            byte[] utf = utf(str);
            this.b.write(utf.length >> 8);
            this.b.write(utf.length);
            this.b.write(utf, 0, utf.length);
        }

        Amf prop(String str, String str2) {
            key(str);
            return str(str2);
        }

        Amf prop(String str, double d) {
            key(str);
            return num(d);
        }

        Amf prop(String str, boolean z) {
            key(str);
            this.b.write(1);
            this.b.write(z ? 1 : 0);
            return this;
        }

        byte[] bytes() {
            return this.b.toByteArray();
        }

        private static byte[] utf(String str) {
            try {
                return str.getBytes("UTF-8");
            } catch (Exception e) {
                return new byte[0];
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void put32(byte[] bArr, int i, int i2) {
        bArr[i] = (byte) (i2 >>> 24);
        bArr[i + 1] = (byte) (i2 >>> 16);
        bArr[i + 2] = (byte) (i2 >>> 8);
        bArr[i + 3] = (byte) i2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int get32(byte[] bArr, int i) {
        return ((bArr[i] & UByte.MAX_VALUE) << 24) | ((bArr[i + 1] & UByte.MAX_VALUE) << 16) | ((bArr[i + 2] & UByte.MAX_VALUE) << 8) | (bArr[i + 3] & UByte.MAX_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static long getLong(byte[] bArr, int i) {
        long j = 0;
        for (int i2 = 0; i2 < 8; i2++) {
            j = (j << 8) | (bArr[i + i2] & UByte.MAX_VALUE);
        }
        return j;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String printable(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length() && sb.length() < 160; i++) {
            char charAt = str.charAt(i);
            if (charAt >= ' ' && charAt < 127) {
                sb.append(charAt);
            }
        }
        return sb.toString();
    }

    private static SharedPreferences prefs() {
        return app.getSharedPreferences(PREF, 0);
    }

    static void log(String str) {
        try {
            Log.i(TAG, "client: " + str);
        } catch (Throwable th) {
        }
    }

    private static void toast(final String str) {
        final Context context = app;
        if (context != null) {
            try {
                new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: mod.goggleview.RtmpCli.4
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Toast.makeText(context, str, 0).show();
                        } catch (Throwable th) {
                        }
                    }
                });
            } catch (Throwable th) {
            }
        }
    }
}
