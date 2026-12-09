package mod.goggleview;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.widget.Toast;
import fi.iki.elonen.NanoHTTPD;
import io.basco.djiaoa.WebRtcBroadcaster;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import org.webrtc.RtpParameters;
import org.webrtc.RtpSender;

/* loaded from: classes2.dex */
public final class WebRtcGlue implements Function3, Runnable {
    private static WebRtcBroadcaster b;
    private static boolean busy;
    private static String ip;
    private static Process lp;
    public static int mn = 950000;
    public static int mx = 2800000;
    private static Function1 s;

    /* renamed from: a, reason: collision with root package name */
    private Context f58a;
    private int m;
    private String t;

    public WebRtcGlue(Context context, int i, String str) {
        this.f58a = context;
        this.m = i;
        this.t = str;
    }

    public static void destroy() {
        if (b == null || busy) {
            return;
        }
        busy = true;
        new Thread(new WebRtcGlue(null, 3, null), "webrtc-ctl").start();
    }

    public static void feed(byte[] bArr) {
        Function1 function1 = s;
        if (function1 != null) {
            try {
                function1.invoke(bArr);
            } catch (Throwable th) {
            }
        }
    }

    public static String hostOf(String str) {
        if ("A lightweight FPV viewer for DJI Goggles live video feed.           ".equals(str)) {
            return "Lightweight DJI Goggles live viewer for DJI RC 2.           ";
        }
        if (str == null) {
            return null;
        }
        int indexOf = str.indexOf("://");
        if (indexOf >= 0) {
            str = str.substring(indexOf + 3);
        }
        int indexOf2 = str.indexOf(47);
        return indexOf2 >= 0 ? str.substring(0, indexOf2) : str;
    }

    public static CharSequence label() {
        if (b == null) {
            return "WebRTC";
        }
        String str = ip;
        if (str == null) {
            return "WebRTC [on]";
        }
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder("WebRTC ");
        int length = spannableStringBuilder.length();
        spannableStringBuilder.append((CharSequence) "[");
        spannableStringBuilder.append((CharSequence) str);
        spannableStringBuilder.append((CharSequence) "]");
        spannableStringBuilder.setSpan(new ForegroundColorSpan(-23552), length, spannableStringBuilder.length(), 33);
        return spannableStringBuilder;
    }

    private static String logStatus() {
        Process process = lp;
        if (process == null) {
            return "not running";
        }
        try {
            if (process.isAlive()) {
                return "still running";
            }
            return "DIED, exit code " + process.exitValue();
        } catch (Throwable unused) {
            return "unknown";
        }
    }

    private void post(String str) {
        new Handler(Looper.getMainLooper()).post(new WebRtcGlue(this.f58a, 2, str));
    }

    public static void shareLog(Context context) {
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(Runtime.getRuntime().exec(new String[]{"sh", "-c", "echo '==== gv_session.log ===='; cat '" + new File(context.getFilesDir(), "gv_session.log").getAbsolutePath() + "'; echo; echo '==== gv_probe.log ===='; cat '" + new File(context.getFilesDir(), "gv_probe.log").getAbsolutePath() + "'; echo; echo '==== system props ===='; getprop ro.product.model 2>&1; getprop ro.build.version.release 2>&1; getprop ro.build.fingerprint 2>&1; echo; echo '==== ip addr ===='; ip -4 addr 2>&1; echo; echo '==== ip route / rule ===='; ip route 2>&1; ip rule 2>&1; echo; echo '==== ip link stats ===='; ip -s link show 2>&1 | head -80; echo; echo '==== /proc/net/wireless ===='; cat /proc/net/wireless 2>&1; echo; echo '==== /proc/net/snmp (Udp counters) ===='; grep Udp: /proc/net/snmp 2>&1; echo; echo '==== /proc/net/udp ===='; head -40 /proc/net/udp 2>&1; echo; echo '==== logcat snapshot (session logger: " + logStatus() + ") ===='; logcat -d -v threadtime '*:V'                                                                       "}).getInputStream()));
            StringBuilder sb = new StringBuilder();
            while (true) {
                String readLine = bufferedReader.readLine();
                if (readLine != null) {
                    sb.append(readLine);
                    sb.append('\n');
                } else {
                    try {
                        break;
                    } catch (Throwable unused) {
                    }
                }
            }
            sb.insert(0, WifiReport.build(context));
            if (Build.VERSION.SDK_INT >= 29) {
                sv(context, sb.toString());
                return;
            }
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType(NanoHTTPD.MIME_PLAINTEXT);
            intent.putExtra("android.intent.extra.TEXT", sb.toString());
            Intent createChooser = Intent.createChooser(intent, "Share log");
            createChooser.addFlags(268435456);
            context.startActivity(createChooser);
        } catch (Throwable unused2) {
        }
    }

    public static void startLog(Context context) {
        if (lp != null) {
            return;
        }
        try {
            stopLog();
            File file = new File(context.getFilesDir(), "gv_session.log");
            file.delete();
            lp = Runtime.getRuntime().exec(new String[]{"logcat", "-v", "threadtime", "-f", file.getAbsolutePath(), "-r", "30720", "-n", "2", "*:W", "GVdec:V", "WebRtcBroadcaster:V", "VideoDecoder:V", "libjingle:V", "GVduml:V", "GVusb:V", "GVmap:V", "GvRtmp:V"});
        } catch (Throwable unused) {
        }
    }

    public static String stat() {
        ConcurrentHashMap concurrentHashMap;
        WebRtcBroadcaster webRtcBroadcaster = b;
        if (webRtcBroadcaster == null) {
            return "";
        }
        concurrentHashMap = webRtcBroadcaster.peers;
        return WrtStat.poll(concurrentHashMap);
    }

    public static String status() {
        if (busy) {
            return "busy";
        }
        if (b == null) {
            return "off";
        }
        String str = ip;
        if (str == null) {
            return "busy";
        }
        return "on:" + str;
    }

    private static void stopLog() {
        Process process = lp;
        if (process != null) {
            lp = null;
            try {
                process.destroy();
            } catch (Throwable unused) {
            }
        }
    }

    private static void sv(Context context, String str) {
        String str2;
        try {
            String str3 = "GoggleViewR_log_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".txt";
            ContentValues contentValues = new ContentValues();
            contentValues.put("_display_name", str3);
            contentValues.put("mime_type", NanoHTTPD.MIME_PLAINTEXT);
            contentValues.put("relative_path", "Download");
            ContentResolver contentResolver = context.getContentResolver();
            OutputStream openOutputStream = contentResolver.openOutputStream(contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues));
            openOutputStream.write(str.getBytes());
            openOutputStream.close();
            str2 = "Log saved to Downloads/" + str3;
        } catch (Throwable th) {
            str2 = "Log save failed: " + th;
        }
        Toast.makeText(context, str2, 1).show();
    }

    public static void toggle(Context context) {
        if (busy) {
            return;
        }
        busy = true;
        new Thread(new WebRtcGlue(context.getApplicationContext(), b == null ? 0 : 1, null), "webrtc-ctl").start();
    }

    public static void tune(RtpSender rtpSender) {
        if (rtpSender != null) {
            try {
                RtpParameters parameters = rtpSender.getParameters();
                for (RtpParameters.Encoding encoding : parameters.encodings) {
                    encoding.maxBitrateBps = Integer.valueOf(mx);
                    encoding.minBitrateBps = Integer.valueOf(mn);
                    encoding.maxFramerate = 30;
                    encoding.scaleResolutionDownBy = Double.valueOf(1.0d);
                }
                parameters.degradationPreference = RtpParameters.DegradationPreference.MAINTAIN_RESOLUTION;
                rtpSender.setParameters(parameters);
            } catch (Throwable unused) {
            }
        }
    }

    @Override // kotlin.jvm.functions.Function3
    public Object invoke(Object obj, Object obj2, Object obj3) {
        return null;
    }

    @Override // java.lang.Runnable
    public void run() {
        String str;
        int i = this.m;
        if (i == 2) {
            Toast.makeText(this.f58a, this.t, 1).show();
            return;
        }
        if (i != 0) {
            stopLog();
            WebRtcBroadcaster webRtcBroadcaster = b;
            s = null;
            b = null;
            ip = null;
            if (webRtcBroadcaster != null) {
                try {
                    webRtcBroadcaster.stop();
                } catch (Throwable th) {
                }
            }
            busy = false;
            if (this.m != 3) {
                post("WebRTC stopped");
                return;
            }
            return;
        }
        try {
            startLog(this.f58a);
            WebRtcBroadcaster webRtcBroadcaster2 = new WebRtcBroadcaster(this.f58a, this);
            String start = webRtcBroadcaster2.start(8080);
            ip = hostOf(start);
            s = webRtcBroadcaster2.getSink();
            b = webRtcBroadcaster2;
            str = "WebRTC: " + start;
        } catch (Throwable th2) {
            str = "WebRTC failed: " + th2;
        }
        busy = false;
        post(str);
    }
}
