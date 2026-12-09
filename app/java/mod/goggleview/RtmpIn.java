package mod.goggleview;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.Toast;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.Charset;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.UByte;
import org.webrtc.VideoFrameBufferType;

/* loaded from: classes5.dex */
public final class RtmpIn {
    public static final int PORT = 4321;
    private static final String TAG = "GvRtmp";
    private static volatile MainActivity act;
    private static Conn active;
    private static boolean announced;
    private static volatile long lastVideoAt;
    private static volatile boolean running;
    private static ServerSocket server;
    private static final byte[] SC = {0, 0, 0, 1};
    private static final Object LOCK = new Object();

    public static String decStat() {
        MainActivity mainActivity = act;
        return mainActivity != null ? mainActivity.wifiDec() : "-";
    }

    private static void lgo(String str, Object obj) {
        try {
            Log.i(TAG, str + obj);
        } catch (Throwable unused) {
        }
    }

    private static void lgz(String str, boolean z) {
        try {
            Log.i(TAG, str + z);
        } catch (Throwable unused) {
        }
    }

    public static void offAll(Context context) {
        setEnabled(context, false);
        stop();
    }

    private RtmpIn() {
    }

    private static boolean enabled(Context context) {
        try {
            return context.getSharedPreferences("goggleview_prefs", 0).getBoolean("rtmp_on", false);
        } catch (Throwable th) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setEnabled(Context context, boolean z) {
        lgz("RTMP server switch set to: ", z);
        try {
            context.getSharedPreferences("goggleview_prefs", 0).edit().putBoolean("rtmp_on", z).apply();
        } catch (Throwable th) {
        }
    }

    public static String label() {
        return running ? "RTMP Server ☑" : "RTMP Server";
    }

    public static String url() {
        return "rtmp://" + localIp() + ":" + RtmpTune.port() + "/view";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String status() {
        if (!running) {
            return "Stopped";
        }
        if (System.currentTimeMillis() - lastVideoAt < 3000) {
            return "Receiving stream";
        }
        if (active != null) {
            return "Publisher connected (no video yet)";
        }
        return "Listening, waiting for stream";
    }

    public static void showPanel(Activity activity) {
        lgo("RTMP Server panel opened", "");
        WebView webView = new WebView(activity);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.addJavascriptInterface(new Panel(activity), "G");
        webView.setBackgroundColor(-16777216);
        webView.setMinimumHeight((int) (activity.getResources().getDisplayMetrics().density * 360.0f));
        webView.loadUrl("file:///android_asset/rtmp-panel.html");
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("RTMP Server");
        builder.setView(webView);
        builder.setPositiveButton("Close", (DialogInterface.OnClickListener) null);
        AlertDialog create = builder.create();
        create.show();
        Sb.dlg(activity, create);
        WebRtcPanel.liftTitle(create);
        WebRtcPanel.addHotspotBtn(create, activity);
        UiUtil.bold(create);
        create.getWindow().clearFlags(131080);
        Button button = create.getButton(-1);
        if (button != null) {
            button.setTextColor(-23552);
            button.setTypeface(Typeface.DEFAULT_BOLD);
        }
    }

    public static final class Panel {
        private final Activity ctx;

        @JavascriptInterface
        public void apply() {
            Activity activity = this.ctx;
            RtmpTune.save(activity);
            if (RtmpIn.running) {
                Log.i(RtmpIn.TAG, "settings applied, restarting RTMP server");
                RtmpIn.stop();
                try {
                    Thread.sleep(500L);
                } catch (Throwable unused) {
                }
                RtmpIn.setEnabled(activity, true);
                if (activity instanceof MainActivity) {
                    RtmpIn.start((MainActivity) activity);
                }
            }
        }

        @JavascriptInterface
        public int get(int i) {
            return RtmpTune.get(i);
        }

        @JavascriptInterface
        public void reset() {
            RtmpTune.defaults();
            RtmpTune.save(this.ctx);
            Log.i(RtmpIn.TAG, "settings reset to default");
            Activity activity = this.ctx;
            if (RtmpIn.running) {
                RtmpBoost.up(activity);
            }
        }

        @JavascriptInterface
        public void set(int i, int i2) {
            RtmpTune.put(i, i2);
            Activity activity = this.ctx;
            RtmpTune.save(activity);
            if (i == 3) {
                if (i2 == 0) {
                    RtmpBoost.down();
                } else if (RtmpIn.running) {
                    RtmpBoost.up(activity);
                }
            }
        }

        @JavascriptInterface
        public String stat() {
            return RtmpTune.stat();
        }

        Panel(Activity activity) {
            this.ctx = activity;
        }

        @JavascriptInterface
        public String state() {
            return (RtmpIn.running ? "1|" : "0|") + RtmpIn.status() + "|" + RtmpIn.url();
        }

        @JavascriptInterface
        public void toggle() {
            if (!RtmpIn.running) {
                RtmpIn.setEnabled(this.ctx, true);
                if (this.ctx instanceof MainActivity) {
                    RtmpIn.start((MainActivity) this.ctx);
                    return;
                }
                return;
            }
            RtmpIn.stop();
            RtmpIn.setEnabled(this.ctx, false);
        }
    }

    private static void toast0(Context context, String str) {
        try {
            Toast.makeText(context, str, 1).show();
        } catch (Throwable th) {
        }
    }

    public static void start(MainActivity mainActivity) {
        synchronized (LOCK) {
            act = mainActivity;
            RtmpTune.load(mainActivity);
            if (!running) {
                if (enabled(mainActivity)) {
                    RtmpTune.latch();
                    RtmpBoost.up(mainActivity);
                    running = true;
                    Thread thread = new Thread(new Runnable() { // from class: mod.goggleview.RtmpIn.1
                        @Override // java.lang.Runnable
                        public void run() {
                            RtmpIn.acceptLoop();
                        }
                    }, "gv-rtmp-accept");
                    thread.setDaemon(true);
                    thread.start();
                    return;
                }
                lgo("server start requested (enabled)", "");
            }
        }
    }

    public static void stop() {
        Conn conn;
        ServerSocket serverSocket;
        lgo("server stop", "");
        RtmpBoost.down();
        synchronized (LOCK) {
            running = false;
            act = null;
            announced = false;
            conn = active;
            active = null;
            serverSocket = server;
            server = null;
        }
        if (conn != null) {
            conn.close();
        }
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException e) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:20:0x002e, code lost:
    
        if (r1 == null) goto L89;
     */
    /* JADX WARN: Code restructure failed: missing block: B:22:0x0030, code lost:
    
        r1.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x0033, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:27:?, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:28:?, code lost:
    
        return;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static void acceptLoop() {
        ServerSocket serverSocket;
        while (running) {
            try {
                serverSocket = new ServerSocket();
                try {
                    try {
                        serverSocket.setReuseAddress(true);
                        int bufBytes = RtmpTune.bufBytes();
                        if (bufBytes > 0) {
                            serverSocket.setReceiveBufferSize(bufBytes);
                        }
                        serverSocket.bind(new InetSocketAddress(RtmpTune.port()));
                        synchronized (LOCK) {
                            if (running) {
                                server = serverSocket;
                            } else {
                                serverSocket.close();
                            }
                        }
                        Log.i(TAG, RtmpTune.summary());
                        toast("RTMP ready: rtmp://" + localIp() + ":" + RtmpTune.port() + "/view", true);
                        while (running) {
                            Socket accept = serverSocket.accept();
                            new Conn(accept).start();
                            lgo("connection accepted from ", accept.getRemoteSocketAddress());
                        }
                        if (serverSocket != null) {
                            try {
                                serverSocket.close();
                            } catch (IOException e) {
                            }
                        }
                    } catch (IOException e2) {
                        e = e2;
                        if (!running) {
                            if (serverSocket != null) {
                                try {
                                    serverSocket.close();
                                    return;
                                } catch (IOException e3) {
                                    return;
                                }
                            }
                            return;
                        }
                        Log.w(TAG, "accept: " + e);
                        if (serverSocket != null) {
                            try {
                                serverSocket.close();
                            } catch (IOException e4) {
                            }
                        }
                        Thread.sleep(2000L);
                    }
                } catch (Throwable th) {
                    th = th;
                    if (serverSocket != null) {
                        try {
                            serverSocket.close();
                        } catch (IOException e5) {
                        }
                    }
                    throw th;
                }
            } catch (IOException e6) {
                e = e6;
                serverSocket = null;
            } catch (Throwable th2) {
                th = th2;
                serverSocket = null;
            }
            try {
                Thread.sleep(2000L);
            } catch (InterruptedException e7) {
                return;
            }
        }
    }

    private static String localIp() {
        String str;
        char c;
        String str2 = null;
        char c2 = 65535;
        try {
            Iterator it = Collections.list(NetworkInterface.getNetworkInterfaces()).iterator();
            while (it.hasNext()) {
                NetworkInterface networkInterface = (NetworkInterface) it.next();
                if (networkInterface.isUp() && !networkInterface.isLoopback()) {
                    String name = networkInterface.getName();
                    char c3 = 1;
                    if (name.startsWith("wlan") || name.startsWith("swlan") || name.startsWith("ap") || name.startsWith("eth")) {
                        c3 = 3;
                    } else if (name.startsWith("rmnet") || name.startsWith("ccmni") || name.startsWith("dummy")) {
                        c3 = 0;
                    }
                    Iterator it2 = Collections.list(networkInterface.getInetAddresses()).iterator();
                    while (it2.hasNext()) {
                        InetAddress inetAddress = (InetAddress) it2.next();
                        if (!(inetAddress instanceof Inet4Address) || inetAddress.isLoopbackAddress() || c3 <= c2) {
                            c = c2;
                        } else {
                            String hostAddress = inetAddress.getHostAddress();
                            c = c3;
                            str2 = hostAddress;
                        }
                        c2 = c;
                    }
                }
            }
            str = str2;
        } catch (Exception e) {
            str = str2;
        }
        return str != null ? str : "PHONE_IP";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void toast(final String str, boolean z) {
        final MainActivity mainActivity;
        lgo("notice: ", str);
        if (RtmpTune.noteOn() && (mainActivity = act) != null) {
            if (z) {
                synchronized (LOCK) {
                    if (!announced) {
                        announced = true;
                    } else {
                        return;
                    }
                }
            }
            mainActivity.runOnUiThread(new Runnable() { // from class: mod.goggleview.RtmpIn.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Toast.makeText(mainActivity, str, 1).show();
                    } catch (Throwable th) {
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void bringToFront() {
        final MainActivity mainActivity = act;
        if (mainActivity != null) {
            mainActivity.runOnUiThread(new Runnable() { // from class: mod.goggleview.RtmpIn.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Intent intent = new Intent(MainActivity.this, (Class<?>) MainActivity.class);
                        intent.addFlags(805437440);
                        MainActivity.this.startActivity(intent);
                    } catch (Throwable th) {
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void push(byte[] bArr) {
        MainActivity mainActivity = act;
        if (mainActivity != null) {
            lastVideoAt = System.currentTimeMillis();
            mainActivity.rtmpNal(bArr);
        }
    }

    private static final class Amf {
        final byte[] d;
        int p;

        Amf(byte[] bArr, int i) {
            this.d = bArr;
            this.p = i;
        }

        boolean more() {
            return this.p < this.d.length;
        }

        int u8() {
            byte[] bArr = this.d;
            int i = this.p;
            this.p = i + 1;
            return bArr[i] & UByte.MAX_VALUE;
        }

        int u16() {
            int i = ((this.d[this.p] & UByte.MAX_VALUE) << 8) | (this.d[this.p + 1] & UByte.MAX_VALUE);
            this.p += 2;
            return i;
        }

        int u32() {
            int i = ((this.d[this.p] & UByte.MAX_VALUE) << 24) | ((this.d[this.p + 1] & UByte.MAX_VALUE) << 16) | ((this.d[this.p + 2] & UByte.MAX_VALUE) << 8) | (this.d[this.p + 3] & UByte.MAX_VALUE);
            this.p += 4;
            return i;
        }

        String str(int i) {
            String str = new String(this.d, this.p, i, Charset.forName("UTF-8"));
            this.p += i;
            return str;
        }

        Object read() {
            int u8 = u8();
            switch (u8) {
                case 0:
                    long j = 0;
                    for (int i = 0; i < 8; i++) {
                        j = (j << 8) | u8();
                    }
                    return Double.valueOf(Double.longBitsToDouble(j));
                case 1:
                    return Boolean.valueOf(u8() != 0);
                case 2:
                    return str(u16());
                case 3:
                    return readObject();
                case 4:
                case 7:
                case 9:
                default:
                    throw new IllegalStateException("amf type " + u8);
                case VideoFrameBufferType.I010 /* 5 */:
                case VideoFrameBufferType.I210 /* 6 */:
                case 13:
                    return null;
                case 8:
                    u32();
                    return readObject();
                case 10:
                    int u32 = u32();
                    ArrayList arrayList = new ArrayList();
                    for (int i2 = 0; i2 < u32; i2++) {
                        arrayList.add(read());
                    }
                    return arrayList;
                case 11:
                    this.p += 10;
                    return null;
                case 12:
                    return str(u32());
            }
        }

        Map<String, Object> readObject() {
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            while (true) {
                int u16 = u16();
                if (u16 == 0) {
                    break;
                }
                linkedHashMap.put(str(u16), read());
            }
            if (u8() == 9) {
                return linkedHashMap;
            }
            throw new IllegalStateException("bad amf object");
        }
    }

    private static final class AmfOut {
        final ByteArrayOutputStream o;

        private AmfOut() {
            this.o = new ByteArrayOutputStream();
        }

        AmfOut str(String str) {
            byte[] bytes = str.getBytes(Charset.forName("UTF-8"));
            this.o.write(2);
            this.o.write(bytes.length >> 8);
            this.o.write(bytes.length);
            this.o.write(bytes, 0, bytes.length);
            return this;
        }

        AmfOut num(double d) {
            this.o.write(0);
            long doubleToLongBits = Double.doubleToLongBits(d);
            for (int i = 56; i >= 0; i -= 8) {
                this.o.write((int) (doubleToLongBits >> i));
            }
            return this;
        }

        AmfOut nul() {
            this.o.write(5);
            return this;
        }

        AmfOut obj(Object... objArr) {
            this.o.write(3);
            for (int i = 0; i < objArr.length; i += 2) {
                byte[] bytes = ((String) objArr[i]).getBytes(Charset.forName("UTF-8"));
                this.o.write(bytes.length >> 8);
                this.o.write(bytes.length);
                this.o.write(bytes, 0, bytes.length);
                Object obj = objArr[i + 1];
                if (obj instanceof String) {
                    str((String) obj);
                } else {
                    num(((Number) obj).doubleValue());
                }
            }
            this.o.write(0);
            this.o.write(0);
            this.o.write(9);
            return this;
        }

        byte[] bytes() {
            return this.o.toByteArray();
        }
    }

    private static final class Chunk {
        byte[] buf;
        boolean ext;
        int got;
        int len;
        int sid;
        int type;

        private Chunk() {
        }
    }

    private static final class Conn extends Thread {
        final HashMap<Integer, Chunk> chunks;
        volatile boolean closed;
        boolean gotKey;
        InputStream in;
        int inChunk;
        long lastAck;
        int nalLen;
        OutputStream out;
        long peerWindow;
        byte[] pps;
        boolean publishing;
        long rx;
        final Socket sock;
        byte[] sps;
        boolean warned;

        Conn(Socket socket) {
            super("gv-rtmp-conn");
            this.inChunk = 128;
            this.chunks = new HashMap<>();
            this.nalLen = 4;
            this.sock = socket;
            setDaemon(true);
        }

        void close() {
            this.closed = true;
            try {
                this.sock.close();
            } catch (IOException e) {
            }
        }

        int rd() throws IOException {
            int read = this.in.read();
            if (read < 0) {
                throw new EOFException();
            }
            this.rx++;
            return read;
        }

        void rdFully(byte[] bArr, int i, int i2) throws IOException {
            while (i2 > 0) {
                int read = this.in.read(bArr, i, i2);
                if (read < 0) {
                    throw new EOFException();
                }
                i += read;
                i2 -= read;
                this.rx = read + this.rx;
            }
        }

        int rd24() throws IOException {
            return (rd() << 16) | (rd() << 8) | rd();
        }

        int rd32() throws IOException {
            return (rd() << 24) | (rd() << 16) | (rd() << 8) | rd();
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            try {
                try {
                    try {
                        RtmpTune.prio();
                        this.sock.setTcpNoDelay(true);
                        this.sock.setSoTimeout(RtmpTune.tmoMs());
                        this.in = new BufferedInputStream(this.sock.getInputStream(), RtmpTune.rcvBuf());
                        this.out = this.sock.getOutputStream();
                        handshake();
                        readLoop();
                        close();
                        synchronized (RtmpIn.LOCK) {
                            if (RtmpIn.active == this) {
                                Conn unused = RtmpIn.active = null;
                            }
                        }
                    } catch (Throwable th) {
                        if (!this.closed) {
                            Log.i(RtmpIn.TAG, "closed: " + th);
                        }
                        close();
                        synchronized (RtmpIn.LOCK) {
                            if (RtmpIn.active == this) {
                                Conn unused2 = RtmpIn.active = null;
                            }
                        }
                    }
                } catch (SocketTimeoutException e) {
                    Log.i(RtmpIn.TAG, "timeout");
                    close();
                    synchronized (RtmpIn.LOCK) {
                        if (RtmpIn.active == this) {
                            Conn unused3 = RtmpIn.active = null;
                        }
                    }
                }
            } catch (Throwable th2) {
                close();
                synchronized (RtmpIn.LOCK) {
                    if (RtmpIn.active == this) {
                        Conn unused4 = RtmpIn.active = null;
                    }
                    throw th2;
                }
            }
        }

        void handshake() throws IOException {
            int rd = rd();
            if (rd != 3) {
                throw new IOException("bad C0 " + rd);
            }
            byte[] bArr = new byte[1536];
            rdFully(bArr, 0, 1536);
            byte[] bArr2 = new byte[1536];
            byte[] bArr3 = new byte[1528];
            new SecureRandom().nextBytes(bArr3);
            System.arraycopy(bArr3, 0, bArr2, 8, 1528);
            synchronized (this.out) {
                this.out.write(3);
                this.out.write(bArr2);
                this.out.write(bArr);
                this.out.flush();
            }
            rdFully(new byte[1536], 0, 1536);
        }

        void readLoop() throws IOException {
            int rd;
            Chunk chunk;
            while (!this.closed) {
                int rd2 = rd();
                int i = rd2 >> 6;
                int i2 = rd2 & 63;
                if (i2 == 0) {
                    rd = rd() + 64;
                } else {
                    rd = i2 == 1 ? rd() + (rd() << 8) + 64 : i2;
                }
                Chunk chunk2 = this.chunks.get(Integer.valueOf(rd));
                if (chunk2 == null) {
                    Chunk chunk3 = new Chunk();
                    this.chunks.put(Integer.valueOf(rd), chunk3);
                    chunk = chunk3;
                } else {
                    chunk = chunk2;
                }
                if (i == 0) {
                    int rd24 = rd24();
                    chunk.len = rd24();
                    chunk.type = rd();
                    chunk.sid = Integer.reverseBytes(rd32());
                    chunk.ext = rd24 == 16777215;
                    if (chunk.ext) {
                        rd32();
                    }
                    chunk.got = 0;
                    chunk.buf = null;
                } else if (i == 1) {
                    int rd242 = rd24();
                    chunk.len = rd24();
                    chunk.type = rd();
                    chunk.ext = rd242 == 16777215;
                    if (chunk.ext) {
                        rd32();
                    }
                    chunk.got = 0;
                    chunk.buf = null;
                } else if (i == 2) {
                    chunk.ext = rd24() == 16777215;
                    if (chunk.ext) {
                        rd32();
                    }
                    chunk.got = 0;
                    chunk.buf = null;
                } else if (chunk.ext) {
                    rd32();
                }
                if (chunk.len < 0 || chunk.len > 16777216) {
                    throw new IOException("bad message length " + chunk.len);
                }
                if (chunk.buf == null) {
                    chunk.buf = new byte[chunk.len];
                    chunk.got = 0;
                }
                int min = Math.min(this.inChunk, chunk.len - chunk.got);
                if (min > 0) {
                    rdFully(chunk.buf, chunk.got, min);
                    chunk.got = min + chunk.got;
                }
                if (chunk.got >= chunk.len) {
                    byte[] bArr = chunk.buf;
                    chunk.buf = null;
                    chunk.got = 0;
                    dispatch(chunk.type, chunk.sid, bArr);
                }
                if (this.peerWindow > 0 && this.rx - this.lastAck >= this.peerWindow) {
                    this.lastAck = this.rx;
                    byte[] bArr2 = new byte[4];
                    RtmpIn.putBe32(bArr2, 0, (int) this.rx);
                    send(2, 3, 0, bArr2);
                }
            }
        }

        void dispatch(int i, int i2, byte[] bArr) throws IOException {
            switch (i) {
                case 1:
                    if (bArr.length >= 4) {
                        this.inChunk = (((bArr[0] & UByte.MAX_VALUE) << 24) | ((bArr[1] & UByte.MAX_VALUE) << 16) | ((bArr[2] & UByte.MAX_VALUE) << 8) | (bArr[3] & UByte.MAX_VALUE)) & Integer.MAX_VALUE;
                        if (this.inChunk < 1) {
                            this.inChunk = 128;
                            break;
                        }
                    }
                    break;
                case VideoFrameBufferType.I010 /* 5 */:
                    if (bArr.length >= 4) {
                        this.peerWindow = (((bArr[0] & UByte.MAX_VALUE) << 24) | ((bArr[1] & UByte.MAX_VALUE) << 16) | ((bArr[2] & UByte.MAX_VALUE) << 8) | (bArr[3] & UByte.MAX_VALUE)) & 4294967295L;
                        break;
                    }
                    break;
                case 9:
                    video(bArr);
                    break;
                case 17:
                    if (bArr.length > 1) {
                        command(bArr, 1);
                        break;
                    }
                    break;
                case 20:
                    command(bArr, 0);
                    break;
            }
        }

        void send(int i, int i2, int i3, byte[] bArr) throws IOException {
            int i4 = 0;
            synchronized (this.out) {
                int length = bArr.length;
                this.out.write(new byte[]{(byte) i, 0, 0, 0, (byte) (length >> 16), (byte) (length >> 8), (byte) length, (byte) i2, (byte) i3, (byte) (i3 >> 8), (byte) (i3 >> 16), (byte) (i3 >> 24)});
                while (true) {
                    int min = Math.min(128, length - i4);
                    this.out.write(bArr, i4, min);
                    i4 += min;
                    if (i4 < length) {
                        this.out.write(i | 192);
                    } else {
                        this.out.flush();
                    }
                }
            }
        }

        void userControl(int i, int i2) throws IOException {
            byte[] bArr = new byte[6];
            bArr[0] = (byte) (i >> 8);
            bArr[1] = (byte) i;
            RtmpIn.putBe32(bArr, 2, i2);
            send(2, 4, 0, bArr);
        }

        void command(byte[] bArr, int i) throws IOException {
            Amf amf = new Amf(bArr, i);
            ArrayList arrayList = new ArrayList();
            while (amf.more()) {
                try {
                    arrayList.add(amf.read());
                } catch (RuntimeException e) {
                }
            }
            if (arrayList.size() >= 2 && (arrayList.get(0) instanceof String)) {
                String str = (String) arrayList.get(0);
                double doubleValue = arrayList.get(1) instanceof Double ? ((Double) arrayList.get(1)).doubleValue() : 0.0d;
                if ("connect".equals(str)) {
                    byte[] bArr2 = new byte[4];
                    RtmpIn.putBe32(bArr2, 0, RtmpTune.winBytes());
                    send(2, 5, 0, bArr2);
                    byte[] bArr3 = new byte[5];
                    RtmpIn.putBe32(bArr3, 0, RtmpTune.winBytes());
                    bArr3[4] = 2;
                    send(2, 6, 0, bArr3);
                    userControl(0, 0);
                    send(3, 20, 0, new AmfOut().str("_result").num(doubleValue).obj("fmsVer", "FMS/3,0,1,123", "capabilities", 31).obj("level", "status", "code", "NetConnection.Connect.Success", "description", "Connection succeeded.", "objectEncoding", 0).bytes());
                    return;
                }
                if ("createStream".equals(str)) {
                    send(3, 20, 0, new AmfOut().str("_result").num(doubleValue).nul().num(1.0d).bytes());
                    return;
                }
                if ("publish".equals(str)) {
                    startPublish((arrayList.size() <= 3 || !(arrayList.get(3) instanceof String)) ? "" : (String) arrayList.get(3));
                    return;
                }
                if ("FCUnpublish".equals(str) || "deleteStream".equals(str) || "closeStream".equals(str)) {
                    this.publishing = false;
                } else if (doubleValue > 0.0d) {
                    send(3, 20, 0, new AmfOut().str("_result").num(doubleValue).nul().nul().bytes());
                }
            }
        }

        void startPublish(String str) throws IOException {
            Conn conn;
            synchronized (RtmpIn.LOCK) {
                conn = RtmpIn.active;
                Conn unused = RtmpIn.active = this;
            }
            if (conn != null && conn != this && conn.publishing && !RtmpTune.replOn()) {
                Conn unused2 = RtmpIn.active = conn;
                Log.i(RtmpIn.TAG, "new publisher ignored (Replace current stream is off)");
                close();
                return;
            }
            if (conn != null && conn != this) {
                conn.close();
            }
            this.publishing = true;
            this.gotKey = false;
            userControl(0, 1);
            send(5, 20, 1, new AmfOut().str("onStatus").num(0.0d).nul().obj("level", "status", "code", "NetStream.Publish.Start", "description", "Publishing " + str + ".").bytes());
            Log.i(RtmpIn.TAG, "publish start: " + str);
            RtmpIn.toast("RTMP stream connected", false);
            RtmpTune.setPeer(this.sock);
            if (RtmpTune.openOn()) {
                RtmpIn.bringToFront();
            }
        }

        void video(byte[] bArr) {
            if (this.publishing && bArr.length >= 5) {
                int i = bArr[0] & UByte.MAX_VALUE;
                if ((i & 128) != 0 || (i & 15) != 7) {
                    if (!this.warned) {
                        this.warned = true;
                        Log.w(RtmpIn.TAG, "unsupported video codec (only H.264/AVC)");
                        RtmpIn.toast("RTMP: only H.264 video is supported", false);
                        return;
                    }
                    return;
                }
                int i2 = (i >> 4) & 15;
                int i3 = bArr[1] & UByte.MAX_VALUE;
                if (i3 == 0) {
                    avcc(bArr, 5);
                } else if (i3 == 1) {
                    RtmpTune.frame(bArr.length);
                    nalus(bArr, 5, i2 == 1);
                }
            }
        }

        void avcc(byte[] bArr, int i) {
            byte[] bArr2 = null;
            try {
                this.nalLen = (bArr[i + 4] & 3) + 1;
                int i2 = bArr[i + 5] & 31;
                int i3 = i + 6;
                byte[] bArr3 = null;
                for (int i4 = 0; i4 < i2; i4++) {
                    int i5 = ((bArr[i3] & 255) << 8) | (bArr[i3 + 1] & 255);
                    int i6 = i3 + 2;
                    if (bArr3 == null) {
                        bArr3 = annexB(bArr, i6, i5);
                    }
                    i3 = i6 + i5;
                }
                int i7 = i3 + 1;
                int i8 = bArr[i3] & UByte.MAX_VALUE;
                for (int i9 = 0; i9 < i8; i9++) {
                    int i10 = ((bArr[i7] & 255) << 8) | (bArr[i7 + 1] & 255);
                    int i11 = i7 + 2;
                    if (bArr2 == null) {
                        bArr2 = annexB(bArr, i11, i10);
                    }
                    i7 = i11 + i10;
                }
                if (bArr3 != null && bArr2 != null) {
                    this.sps = bArr3;
                    this.pps = bArr2;
                    RtmpIn.push(this.sps);
                    RtmpIn.push(this.pps);
                }
            } catch (RuntimeException e) {
                Log.w(RtmpIn.TAG, "bad avcC: " + e);
            }
        }

        void nalus(byte[] bArr, int i, boolean z) {
            int[] iArr = new int[64];
            int[] iArr2 = new int[64];
            boolean z2 = false;
            int i2 = 0;
            while (this.nalLen + i <= bArr.length && i2 < 64) {
                int i3 = 0;
                for (int i4 = 0; i4 < this.nalLen; i4++) {
                    i3 = (i3 << 8) | (bArr[i + i4] & 255);
                }
                int i5 = this.nalLen + i;
                if (i3 <= 0 || i5 + i3 > bArr.length) {
                    break;
                }
                int i6 = bArr[i5] & 31;
                if (i6 == 7) {
                    z2 = true;
                }
                if (i6 != 9 && i6 != 12) {
                    iArr[i2] = i5;
                    iArr2[i2] = i3;
                    i2++;
                }
                i = i5 + i3;
            }
            if (z) {
                if (!z2 && this.sps != null && this.pps != null) {
                    RtmpIn.push(this.sps);
                    RtmpIn.push(this.pps);
                }
                this.gotKey = true;
            }
            if (this.gotKey) {
                for (int i7 = 0; i7 < i2; i7++) {
                    RtmpIn.push(annexB(bArr, iArr[i7], iArr2[i7]));
                }
            }
        }

        byte[] annexB(byte[] bArr, int i, int i2) {
            byte[] bArr2 = new byte[i2 + 4];
            System.arraycopy(RtmpIn.SC, 0, bArr2, 0, 4);
            System.arraycopy(bArr, i, bArr2, 4, i2);
            return bArr2;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void putBe32(byte[] bArr, int i, int i2) {
        bArr[i] = (byte) (i2 >> 24);
        bArr[i + 1] = (byte) (i2 >> 16);
        bArr[i + 2] = (byte) (i2 >> 8);
        bArr[i + 3] = (byte) i2;
    }
}
