package mod.goggleview;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Process;
import android.util.Log;
import fi.iki.elonen.NanoHTTPD;
import java.net.Socket;
import org.webrtc.VideoFrameBufferType;

/* loaded from: classes5.dex */
public final class RtmpTune {
    static int boost;
    static int buf;
    static int delay;
    static int lBuf;
    static int lPort;
    static int lTmo;
    static int lWin;
    static int note;
    static int open;
    static volatile String peer;
    static int port;
    static int repl;
    static int tmo;
    static volatile long vBytes;
    static volatile long vFrames;
    static int win;

    static {
        defaults();
        latch();
        peer = "-";
    }

    public static boolean boostOn() {
        return boost != 0;
    }

    public static int bufBytes() {
        return lBuf * NanoHTTPD.HTTPSession.MAX_HEADER_SIZE;
    }

    static void defaults() {
        buf = 0;
        tmo = 20;
        win = 2500;
        boost = 1;
        port = 4321;
        delay = 250;
        repl = 1;
        open = 1;
        note = 1;
    }

    public static int delayMs() {
        return delay;
    }

    public static void frame(int i) {
        vBytes += i;
        vFrames++;
    }

    static int get(int i) {
        switch (i) {
            case 0:
                return buf;
            case 1:
                return tmo;
            case 2:
                return win;
            case 3:
                return boost;
            case 4:
                return port;
            case VideoFrameBufferType.I010 /* 5 */:
                return delay;
            case VideoFrameBufferType.I210 /* 6 */:
                return repl;
            case 7:
                return open;
            case 8:
                return note;
            default:
                return -1;
        }
    }

    static void latch() {
        lBuf = buf;
        lTmo = tmo;
        lWin = win;
        lPort = 4321;
    }

    public static void load(Context context) {
        try {
            SharedPreferences sharedPreferences = context.getSharedPreferences("goggleview_prefs", 0);
            buf = sharedPreferences.getInt("rt_buf", buf);
            tmo = sharedPreferences.getInt("rt_tmo", tmo);
            win = sharedPreferences.getInt("rt_win", win);
            boost = sharedPreferences.getInt("rt_boost", boost);
            port = sharedPreferences.getInt("rt_port", port);
            delay = sharedPreferences.getInt("rt_delay", delay);
            repl = sharedPreferences.getInt("rt_repl", repl);
            open = sharedPreferences.getInt("rt_open", open);
            note = sharedPreferences.getInt("rt_note", note);
        } catch (Throwable unused) {
        }
    }

    public static boolean noteOn() {
        return true;
    }

    public static boolean openOn() {
        return false;
    }

    public static int port() {
        return lPort;
    }

    public static void prio() {
        if (boostOn()) {
            try {
                Process.setThreadPriority(-16);
            } catch (Throwable unused) {
            }
        }
    }

    static void put(int i, int i2) {
        switch (i) {
            case 0:
                buf = i2;
                break;
            case 1:
                tmo = i2;
                break;
            case 2:
                win = i2;
                break;
            case 3:
                boost = i2;
                break;
            case 4:
                port = i2;
                break;
            case VideoFrameBufferType.I010 /* 5 */:
                delay = i2;
                break;
            case VideoFrameBufferType.I210 /* 6 */:
                repl = i2;
                break;
            case 7:
                open = i2;
                break;
            case 8:
                note = i2;
                break;
        }
        try {
            Log.i("GvRtmp", "setting " + i + " = " + i2);
        } catch (Throwable unused) {
        }
    }

    public static int rcvBuf() {
        int i = lBuf;
        if (i <= 0) {
            return 65536;
        }
        return i * NanoHTTPD.HTTPSession.MAX_HEADER_SIZE;
    }

    public static boolean replOn() {
        return false;
    }

    public static void save(Context context) {
        try {
            context.getSharedPreferences("goggleview_prefs", 0).edit().putInt("rt_buf", buf).putInt("rt_tmo", tmo).putInt("rt_win", win).putInt("rt_boost", boost).putInt("rt_port", port).putInt("rt_delay", delay).putInt("rt_repl", repl).putInt("rt_open", open).putInt("rt_note", note).commit();
        } catch (Throwable unused) {
        }
    }

    public static void setPeer(Socket socket) {
        try {
            peer = socket.getInetAddress().getHostAddress();
        } catch (Throwable unused) {
        }
    }

    public static String stat() {
        return vBytes + "|" + vFrames + "|" + peer + "|" + RtmpIn.decStat();
    }

    public static String summary() {
        return "listening on " + lPort + " (buffer KB " + lBuf + ", timeout s " + lTmo + ", window kB " + lWin + ", catch-up ms " + delay + ", wifi perf " + boost + ", replace " + repl + ", auto-open " + open + ", notices " + note + ")";
    }

    public static int tmoMs() {
        return lTmo * 1000;
    }

    public static int winBytes() {
        return lWin * 1000;
    }
}
