package mod.goggleview;

import a.C0001a;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.hardware.usb.UsbAccessory;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import mod.goggleview.C0007a;
import mod.goggleview.C0009c;
import mod.goggleview.C0010d;
import mod.goggleview.C0013g;
import mod.goggleview.C0014h;
import mod.goggleview.C0016j;
import mod.goggleview.I;
import mod.goggleview.K;
import mod.goggleview.MainActivity;
import mod.goggleview.RtmpCli;
import mod.goggleview.m;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* loaded from: classes3.dex */
public final class MainActivity extends Activity {
    private TextView A;
    private TextView B;
    private TextView C;
    private TextView D;
    private TextView E;
    private TextView F;
    private TextView G;
    private TextView H;
    private TextView I;
    private LinearLayout J;
    private String K;
    private boolean N;
    private boolean O;
    private boolean P;
    private boolean Q;
    private int R;
    private int S;
    private double T;
    private long V;
    private volatile boolean W;

    /* renamed from: a, reason: collision with root package name */
    private UsbManager f43a;
    private K b;
    private long bk;
    private I c;
    private C0016j d;
    private m e;
    private m f;
    private C0013g g;
    private C0001a q;
    private FrameLayout r;
    private volatile long rtmpAt;
    private volatile Surface s;
    private volatile Surface t;
    private volatile Surface u;
    private volatile Surface v;
    private TextView w;
    private boolean wifiSrc;
    private TextView x;
    private TextView y;
    private TextView z;
    private final C0014h h = new C0014h();
    private final C0007a i = new C0007a();
    private final Handler j = new Handler(Looper.getMainLooper());
    private final Runnable k = new Runnable() { // from class: a.s
        @Override // java.lang.Runnable
        public final void run() {
            MainActivity.this.o0();
        }
    };
    private final Runnable l = new Runnable() { // from class: a.t
        @Override // java.lang.Runnable
        public final void run() {
            MainActivity.this.O1();
        }
    };
    private final C0009c m = new C0009c();
    private final C0009c n = new C0009c();
    private final J o = new J(30000);
    private final C0008b p = new C0008b();
    private String L = "FPS: --";
    private String M = "";
    private a.g U = a.g.b();
    private final C0014h.a X = new a();
    private final BroadcastReceiver Y = new b();

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    class a implements C0014h.a {
        a() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void j(String str) {
            if (MainActivity.this.c.isOpen()) {
                MainActivity mainActivity = MainActivity.this;
                mainActivity.F1(mainActivity.z0(str));
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void k(String str) {
            if (MainActivity.this.c.isOpen()) {
                MainActivity mainActivity = MainActivity.this;
                mainActivity.K = AbstractC0015i.e(mainActivity.K, str);
                MainActivity.this.R1();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void l(a.g gVar) {
            if (MainActivity.this.c.isOpen()) {
                MainActivity.this.U = gVar;
                MainActivity.this.R1();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void m(long j, double d) {
            if (MainActivity.this.c.isOpen()) {
                if (j < 1500) {
                    MainActivity.this.S1(d);
                } else {
                    MainActivity.this.E0("Waiting");
                }
            }
        }

        @Override // mod.goggleview.C0014h.a
        public void a(final String str) {
            GvMap.log(str);
            if (MainActivity.G1(str)) {
                MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.p
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.a.this.j(str);
                    }
                });
            }
        }

        @Override // mod.goggleview.C0014h.a
        public void b(final a.g gVar) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.r
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.a.this.l(gVar);
                }
            });
        }

        @Override // mod.goggleview.C0014h.a
        public void c(final String str) {
            GvMap.log(str);
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.s
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.a.this.k(str);
                }
            });
        }

        @Override // mod.goggleview.C0014h.a
        public void d(long j, final double d, final long j2) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.q
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.a.this.m(j2, d);
                }
            });
        }

        @Override // mod.goggleview.C0014h.a
        public void e(byte[] bArr, int i, int i2) {
            if (MainActivity.this.W || MainActivity.this.c == null || !MainActivity.this.c.isOpen()) {
                return;
            }
            MainActivity.this.q1(bArr, i, i2);
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    class b extends BroadcastReceiver {
        b() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (MainActivity.this.W || intent == null) {
                return;
            }
            String action = intent.getAction();
            if ("mod.goggleview.USB_PERMISSION".equals(action)) {
                MainActivity.this.D0(intent);
                return;
            }
            if ("android.hardware.usb.action.USB_DEVICE_ATTACHED".equals(action)) {
                UsbDevice s1 = MainActivity.this.s1(intent);
                if (AbstractC0017k.p(s1) && AbstractC0017k.j(s1)) {
                    MainActivity.this.V = 0L;
                    MainActivity.this.y1(s1);
                    return;
                }
                return;
            }
            if ("android.hardware.usb.action.USB_ACCESSORY_ATTACHED".equals(action)) {
                UsbAccessory r1 = MainActivity.this.r1(intent);
                if (AbstractC0017k.n(r1)) {
                    MainActivity.this.V = 0L;
                    MainActivity.this.x1(r1);
                    return;
                }
                return;
            }
            if ("android.hardware.usb.action.USB_DEVICE_DETACHED".equals(action)) {
                MainActivity mainActivity = MainActivity.this;
                mainActivity.B0(mainActivity.s1(intent));
            } else if ("android.hardware.usb.action.USB_ACCESSORY_DETACHED".equals(action)) {
                MainActivity mainActivity2 = MainActivity.this;
                mainActivity2.A0(mainActivity2.r1(intent));
            }
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    class c implements m.a {
        c() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void k() {
            if (MainActivity.this.F0()) {
                MainActivity.this.E0("Video Error");
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void l(String str) {
            if (MainActivity.this.F0()) {
                String y0 = MainActivity.this.y0(str);
                if ("Video Error".equals(y0)) {
                    MainActivity.this.E0(y0);
                } else if (MainActivity.this.P) {
                    MainActivity.this.F1("Receiving");
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void m(long j) {
            MainActivity.this.v1(j);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void n(long j) {
            if (MainActivity.this.e == null || !MainActivity.this.e.l(j)) {
                return;
            }
            MainActivity.this.j1();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void o(int i, int i2) {
            if (MainActivity.this.F0() || (i > 0 && i2 > 0)) {
                MainActivity.this.T1(i, i2);
            }
        }

        @Override // mod.goggleview.m.a
        public void a(final long j) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.v
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.c.this.n(j);
                }
            });
        }

        @Override // mod.goggleview.m.a
        public void b(final String str) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.u
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.c.this.l(str);
                }
            });
        }

        @Override // mod.goggleview.m.a
        public void c(String str, Throwable th) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.t
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.c.this.k();
                }
            });
        }

        @Override // mod.goggleview.m.a
        public void d(final long j) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.w
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.c.this.m(j);
                }
            });
        }

        @Override // mod.goggleview.m.a
        public void e(final int i, final int i2) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.x
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.c.this.o(i, i2);
                }
            });
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    class d implements m.a {
        d() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void i(long j) {
            MainActivity.this.u1(j);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void j(long j) {
            if (MainActivity.this.f == null || !MainActivity.this.f.l(j)) {
                return;
            }
            MainActivity.this.i1();
        }

        @Override // mod.goggleview.m.a
        public void a(final long j) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.z
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.d.this.j(j);
                }
            });
        }

        @Override // mod.goggleview.m.a
        public void b(String str) {
        }

        @Override // mod.goggleview.m.a
        public void c(String str, Throwable th) {
            final MainActivity mainActivity = MainActivity.this;
            mainActivity.B1(new Runnable() { // from class: mod.goggleview.y
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.i1();
                }
            });
        }

        @Override // mod.goggleview.m.a
        public void d(final long j) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.A
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.d.this.i(j);
                }
            });
        }

        @Override // mod.goggleview.m.a
        public void e(int i, int i2) {
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    class e implements K.a {
        e() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void h(String str) {
            if (MainActivity.this.c.isOpen()) {
                return;
            }
            MainActivity.this.b.close();
            MainActivity.this.N1();
            MainActivity mainActivity = MainActivity.this;
            mainActivity.E0(mainActivity.z0(str));
            MainActivity.this.D1(3000L);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void i(long j, double d) {
            if (!MainActivity.this.b.isOpen() || MainActivity.this.c.isOpen()) {
                return;
            }
            if (j < 1500) {
                MainActivity.this.S1(d);
            } else {
                MainActivity.this.E0("Waiting");
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void j(String str) {
            if (!MainActivity.this.b.isOpen() || MainActivity.this.c.isOpen()) {
                return;
            }
            MainActivity mainActivity = MainActivity.this;
            mainActivity.F1(mainActivity.z0(str));
        }

        @Override // mod.goggleview.K.a
        public void a(byte[] bArr, int i) {
            String feed = DumlProbe.feed(bArr, i);
            if (feed != null) {
                c(feed);
            }
            if (MainActivity.this.W || !MainActivity.this.b.isOpen() || MainActivity.this.c.isOpen()) {
                return;
            }
            MainActivity.this.q1(bArr, 0, i);
        }

        @Override // mod.goggleview.K.a
        public void b(final String str, Throwable th) {
            GvMap.log(str);
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.B
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.e.this.h(str);
                }
            });
        }

        @Override // mod.goggleview.K.a
        public void c(final String str) {
            GvMap.log(str);
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.C
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.e.this.j(str);
                }
            });
        }

        @Override // mod.goggleview.K.a
        public void d(final double d, final long j) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.D
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.e.this.i(j, d);
                }
            });
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    class f implements I.a {
        f() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void f(String str) {
            if (!MainActivity.this.b.isOpen() || MainActivity.this.N) {
                MainActivity.this.N = false;
                MainActivity.this.M1();
                MainActivity.this.h.o();
                MainActivity.this.N1();
                MainActivity.this.c.close();
                MainActivity.this.z1();
                MainActivity mainActivity = MainActivity.this;
                mainActivity.E0(mainActivity.z0(str));
                MainActivity.this.D1(3000L);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void g(String str) {
            if (MainActivity.this.c.isOpen()) {
                MainActivity mainActivity = MainActivity.this;
                mainActivity.F1(mainActivity.z0(str));
            }
        }

        @Override // mod.goggleview.I.a
        public void a(final String str) {
            GvMap.log(str);
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.E
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.f.this.g(str);
                }
            });
        }

        @Override // mod.goggleview.I.a
        public void b(byte[] bArr, int i) {
            if (MainActivity.this.W || !MainActivity.this.c.isOpen()) {
                return;
            }
            MainActivity.this.h.a(bArr, i, MainActivity.this.X);
        }

        @Override // mod.goggleview.I.a
        public void c(final String str, Throwable th) {
            GvMap.log(str);
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.F
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.f.this.f(str);
                }
            });
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    class g implements C0013g.c {
        g() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void e() {
            MainActivity.this.p.b(MainActivity.this.g.m(), MainActivity.this.t != null && MainActivity.this.t.isValid());
            MainActivity.this.P1();
            MainActivity.this.R1();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void f(Surface surface) {
            MainActivity.this.t = surface;
            MainActivity.this.p.b(MainActivity.this.g.m(), surface != null && surface.isValid());
            MainActivity.this.P1();
            MainActivity.this.R1();
        }

        @Override // mod.goggleview.C0013g.c
        public void a(String str) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.H
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.g.this.e();
                }
            });
        }

        @Override // mod.goggleview.C0013g.c
        public void b(final Surface surface, String str) {
            MainActivity.this.B1(new Runnable() { // from class: mod.goggleview.G
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.g.this.f(surface);
                }
            });
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    class h implements SurfaceHolder.Callback {

        /* renamed from: a, reason: collision with root package name */
        final /* synthetic */ C0001a f51a;

        h(C0001a c0001a) {
            this.f51a = c0001a;
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
            if (MainActivity.this.q != this.f51a) {
                return;
            }
            MainActivity.this.j1();
            MainActivity.this.s = surfaceHolder.getSurface();
            MainActivity.this.P1();
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceCreated(SurfaceHolder surfaceHolder) {
            if (MainActivity.this.q != this.f51a) {
                return;
            }
            MainActivity.this.j1();
            MainActivity.this.s = surfaceHolder.getSurface();
            MainActivity.this.P1();
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
            if (MainActivity.this.q != this.f51a) {
                return;
            }
            if (MainActivity.this.s == surfaceHolder.getSurface()) {
                MainActivity.this.j1();
                MainActivity.this.s = null;
            }
            MainActivity.this.P1();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    interface i {
        void a(PendingIntent pendingIntent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void A0(UsbAccessory usbAccessory) {
        if (usbAccessory == null) {
            return;
        }
        this.o.b(l0(usbAccessory));
        if (!L0(usbAccessory)) {
            if (F0()) {
                return;
            }
            D1(0L);
            return;
        }
        this.V = SystemClock.elapsedRealtime();
        this.N = false;
        this.K = null;
        M1();
        this.h.o();
        this.c.close();
        N1();
        z1();
        E0("Disconnected");
        D1(2500L);
    }

    private void A1() {
        h1();
        this.i.f();
        m mVar = this.e;
        if (mVar != null) {
            mVar.D();
        }
        m mVar2 = this.f;
        if (mVar2 != null) {
            mVar2.D();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void B0(UsbDevice usbDevice) {
        if (usbDevice == null) {
            return;
        }
        this.o.b(s0(usbDevice));
        if (!M0(usbDevice)) {
            if (F0()) {
                return;
            }
            D1(0L);
            return;
        }
        this.V = SystemClock.elapsedRealtime();
        this.K = null;
        this.b.close();
        N1();
        z1();
        E0("Disconnected");
        D1(2500L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void B1(final Runnable runnable) {
        if (runnable == null || this.W) {
            return;
        }
        Runnable runnable2 = new Runnable() { // from class: a.n
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.Y0(runnable);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable2.run();
        } else {
            this.j.post(runnable2);
        }
    }

    private boolean C0(Intent intent) {
        if (intent == null) {
            return false;
        }
        if ("android.hardware.usb.action.USB_DEVICE_ATTACHED".equals(intent.getAction())) {
            UsbDevice s1 = s1(intent);
            if (AbstractC0017k.p(s1) && AbstractC0017k.j(s1)) {
                this.V = 0L;
                y1(s1);
                return true;
            }
        } else if ("android.hardware.usb.action.USB_ACCESSORY_ATTACHED".equals(intent.getAction())) {
            UsbAccessory r1 = r1(intent);
            if (AbstractC0017k.n(r1)) {
                this.V = 0L;
                x1(r1);
                return true;
            }
        }
        return false;
    }

    private static String C1(String str) {
        return str == null ? "" : str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void D0(Intent intent) {
        UsbDevice s1 = s1(intent);
        UsbAccessory r1 = r1(intent);
        String s0 = s1 != null ? s0(s1) : l0(r1);
        boolean booleanExtra = intent.getBooleanExtra("permission", false);
        long elapsedRealtime = SystemClock.elapsedRealtime();
        if (s0 == null) {
            this.o.d();
            D1(0L);
            return;
        }
        if (this.o.c(s0, booleanExtra, elapsedRealtime)) {
            if (!booleanExtra) {
                F1("USB Access Needed");
                long e2 = this.o.e(s0, elapsedRealtime);
                if ((s1 == null || !K0(s1)) && (r1 == null || !J0(r1))) {
                    return;
                }
                D1(e2);
                return;
            }
            if (s1 != null && K0(s1) && AbstractC0017k.p(s1) && AbstractC0017k.j(s1)) {
                n1(s1);
            } else if (r1 != null && J0(r1) && AbstractC0017k.n(r1)) {
                m1(r1);
            } else {
                D1(0L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void D1(long j) {
        if (this.W) {
            return;
        }
        this.j.removeCallbacks(this.k);
        this.j.postDelayed(this.k, Math.max(0L, j));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void E0(String str) {
        this.P = false;
        this.T = 0.0d;
        h1();
        F1(str);
    }

    private void E1(TextView textView, String str) {
        if (textView == null || str == null || str.contentEquals(textView.getText())) {
            return;
        }
        textView.setText(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean F0() {
        I i2 = this.c;
        if (i2 != null && i2.isOpen()) {
            return true;
        }
        K k = this.b;
        return k != null && k.isOpen();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void F1(String str) {
        if (str == null) {
            return;
        }
        this.p.c(str);
        R1();
    }

    private String G0() {
        return this.p.a();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean G1(String str) {
        if (str == null || str.startsWith("Control ")) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        return lowerCase.contains("liveview frames") || lowerCase.contains("waiting") || lowerCase.contains("timeout") || lowerCase.contains("stream ended") || lowerCase.contains("detached") || lowerCase.contains("unavailable") || lowerCase.contains("failed") || lowerCase.contains("error");
    }

    private static String H0(UsbAccessory usbAccessory) {
        if (usbAccessory == null) {
            return null;
        }
        return AbstractC0015i.b((C1(usbAccessory.getManufacturer()) + " " + C1(usbAccessory.getModel()) + " " + C1(usbAccessory.getDescription()) + " " + C1(usbAccessory.getVersion())).toUpperCase(Locale.US));
    }

    private void H1() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(u0(24), u0(10), u0(24), u0(24));
        TextView b1 = b1(15, 0);
        b1.setText(WebRtcGlue.hostOf("A lightweight FPV viewer for DJI Goggles live video feed.           "));
        LinearLayout.LayoutParams t0 = t0();
        t0.setMargins(0, 0, 0, u0(18));
        linearLayout.addView(b1, t0);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        new a.y(this).onClick(linearLayout2);
        linearLayout.addView(linearLayout2);
        AboutBtn aboutBtn2 = new AboutBtn(this, 2);
        TextView b12 = b1(14, 1);
        b12.setText("CHECK UPDATES");
        b12.setTextColor(-4795061);
        b12.setGravity(21);
        int u0 = u0(8);
        int u02 = u0(12);
        b12.setPadding(u02, u0, u02, u0);
        b12.setClickable(true);
        b12.setOnClickListener(new UpdChk(this, 0));
        b12.setGravity(19);
        int u03 = u0(8);
        b12.setPadding(0, u03, 0, u03);
        linearLayout.addView(b12);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(5);
        TextView b14 = b1(14, 1);
        b14.setText("EXIT");
        b14.setGravity(21);
        int u05 = u0(8);
        int u06 = u0(12);
        b14.setPadding(u06, u05, u06, u05);
        b14.setClickable(true);
        b14.setOnClickListener(aboutBtn2);
        linearLayout3.addView(b14, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, u0(18), 0, 0);
        linearLayout.addView(linearLayout3, layoutParams);
        AlertDialog create = new AlertDialog.Builder(this).setTitle(getString(a.z.f26a)).setView(linearLayout).create();
        aboutBtn2.c = create;
        create.show();
        Sb.dlg(this, create);
    }

    private String I0() {
        if (this.c.isOpen()) {
            return "Source: " + w0(this.K, "DJI Goggles");
        }
        K k = this.b;
        if (k != null && k.isOpen()) {
            return "Source: USB Video";
        }
        long j = this.rtmpAt;
        return (j == 0 || SystemClock.elapsedRealtime() - j >= 3000) ? this.wifiSrc ? "Source: DJI Goggles 3 (Wi-Fi)" : "Source: None" : "Source: RTMP";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void I1(View view) {
        new a.y(this).onClick(view);
    }

    private boolean J0(UsbAccessory usbAccessory) {
        UsbAccessory[] accessoryList;
        if (usbAccessory == null || (accessoryList = this.f43a.getAccessoryList()) == null) {
            return false;
        }
        for (UsbAccessory usbAccessory2 : accessoryList) {
            if (AbstractC0017k.s(usbAccessory2, usbAccessory)) {
                return true;
            }
        }
        return false;
    }

    private void J1() {
        this.j.removeCallbacks(this.l);
        this.m.a();
        this.n.a();
        O1();
    }

    private boolean K0(UsbDevice usbDevice) {
        if (usbDevice == null) {
            return false;
        }
        Iterator<UsbDevice> it = this.f43a.getDeviceList().values().iterator();
        while (it.hasNext()) {
            if (O0(it.next(), usbDevice)) {
                return true;
            }
        }
        return false;
    }

    private void K1() {
        C0016j c0016j = this.d;
        if (c0016j != null) {
            c0016j.h();
        }
    }

    private boolean L0(UsbAccessory usbAccessory) {
        return usbAccessory != null && AbstractC0017k.s(this.c.c(), usbAccessory);
    }

    private void L1() {
        this.j.removeCallbacks(this.l);
    }

    private boolean M0(UsbDevice usbDevice) {
        return usbDevice != null && O0(this.b.b(), usbDevice);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void M1() {
        C0016j c0016j = this.d;
        if (c0016j != null) {
            c0016j.i();
        }
    }

    private boolean N0() {
        return getResources().getConfiguration().orientation == 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void N1() {
        h1();
        this.i.f();
        m mVar = this.e;
        if (mVar != null) {
            mVar.L();
        }
        m mVar2 = this.f;
        if (mVar2 != null) {
            mVar2.L();
        }
    }

    private static boolean O0(UsbDevice usbDevice, UsbDevice usbDevice2) {
        return usbDevice != null && usbDevice2 != null && usbDevice.getDeviceId() == usbDevice2.getDeviceId() && C1(usbDevice.getDeviceName()).equals(C1(usbDevice2.getDeviceName()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void O1() {
        if (this.W || this.e == null || this.f == null) {
            return;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        C0009c.a b2 = this.m.b(this.e.K(), elapsedRealtime);
        C0009c.a b3 = this.n.b(this.f.K(), elapsedRealtime);
        this.L = x0("FPS", b2, Q0(this.u));
        x0("HDMI", b3, Q0(this.v));
        this.M = "";
        E1(this.C, this.L);
        E1(this.D, this.M);
        this.j.postDelayed(this.l, 1000L);
    }

    private boolean P0() {
        return F0();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void P1() {
        Surface surface = null;
        Surface surface2 = (this.s == null || !this.s.isValid()) ? null : this.s;
        if (surface2 != this.u) {
            this.u = surface2;
            m mVar = this.e;
            if (mVar != null) {
                mVar.H(surface2);
            }
        }
        if (this.t != null && this.t.isValid()) {
            surface = this.t;
        }
        if (surface != this.v) {
            this.v = surface;
            m mVar2 = this.f;
            if (mVar2 != null) {
                mVar2.H(surface);
            }
        }
    }

    private static boolean Q0(Surface surface) {
        return surface != null && surface.isValid();
    }

    private void Q1() {
        FrameLayout frameLayout;
        ViewGroup.LayoutParams layoutParams;
        int p1;
        if (!N0() || (frameLayout = this.r) == null || (layoutParams = frameLayout.getLayoutParams()) == null || layoutParams.height == (p1 = p1())) {
            return;
        }
        layoutParams.height = p1;
        this.r.setLayoutParams(layoutParams);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void R0(String str) {
        if (this.c.isOpen()) {
            F1(z0(str));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void R1() {
        E1(this.x, "Status: " + this.p.d());
        E1(this.y, I0());
        E1(this.B, V1());
        E1(this.z, G0());
        E1(this.C, this.L);
        E1(this.D, this.M);
        E1(this.E, "CAMERA SETTINGS");
        E1(this.F, this.U.s());
        E1(this.G, this.U.m());
        E1(this.H, this.U.u());
        U1();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void S0(final String str) {
        B1(new Runnable() { // from class: a.x
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.R0(str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void S1(double d2) {
        if (d2 > 0.0d) {
            this.T = d2;
        }
        this.P = true;
        F1("Receiving");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void T0(byte[] bArr) {
        GvRec.feed(bArr);
        WebRtcGlue.feed(bArr);
        RtmpCli.feed(bArr);
        m mVar = this.e;
        if (mVar != null) {
            mVar.w(bArr);
        }
        if (this.f != null) {
            if (this.v == null || !this.v.isValid()) {
                this.f.v(bArr);
            } else {
                this.f.w(bArr);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void T1(int i2, int i3) {
        this.R = i2;
        this.S = i3;
        C0001a c0001a = this.q;
        if (c0001a != null) {
            c0001a.a(i2, i3);
        }
        Q1();
        this.g.u(i2, i3);
        R1();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void U0(long j) {
        m mVar;
        C0013g c0013g;
        if (this.W || (mVar = this.f) == null || !mVar.k(j) || this.v == null || !this.v.isValid() || (c0013g = this.g) == null) {
            return;
        }
        c0013g.n(true);
    }

    private void U1() {
        TextView textView = this.I;
        if (textView == null) {
            return;
        }
        String text = this.P ? "" : WaitFeed.text(textView);
        if (!text.contentEquals(textView.getText())) {
            this.I.setText(text);
        }
        TextView textView2 = this.I;
        int i2 = this.Q ? 8 : 0;
        textView2.setVisibility(i2);
        WaitFeed.sync(textView2, i2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void V0(long j) {
        m mVar;
        if (this.W || (mVar = this.e) == null || !mVar.k(j) || this.u == null || !this.u.isValid()) {
            return;
        }
        this.Q = true;
        this.P = true;
        F1("Receiving");
    }

    private String V1() {
        String str;
        if (this.R <= 0 || this.S <= 0) {
            str = "--";
        } else {
            str = this.R + "x" + this.S;
        }
        double d2 = this.T;
        String format = d2 > 0.0d ? String.format(Locale.US, "%.1f Mbps", Double.valueOf(d2)) : "--";
        N0();
        if (0 != 0) {
            return "Stream: " + str + " | " + format;
        }
        return "Stream: " + str + "\nBitrate: " + format;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void W0(UsbDevice usbDevice, PendingIntent pendingIntent) {
        this.f43a.requestPermission(usbDevice, pendingIntent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void X0(UsbAccessory usbAccessory, PendingIntent pendingIntent) {
        this.f43a.requestPermission(usbAccessory, pendingIntent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void Y0(Runnable runnable) {
        if (this.W) {
            return;
        }
        runnable.run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void Z0(View view) {
        l1();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean a1(MenuItem menuItem) {
        StringBuilder sb = new StringBuilder();
        sb.append(menuItem);
        String sb2 = sb.toString();
        if (sb2.startsWith("◂")) {
            a.y.back();
            return true;
        }
        if ("Features".contentEquals(sb2)) {
            FeatMenu.show(this);
            return true;
        }
        if (sb2.startsWith("RTMP Scanner")) {
            RtmpCli.showPanel(this);
            return true;
        }
        if (sb2.startsWith("Wi-Fi Liveview")) {
            WifiSet.show(this);
            return true;
        }
        if (sb2.startsWith("Replay Before Loss")) {
            GvRec.toggleRbl(this);
            return true;
        }
        if (sb2.startsWith("Map Overlay")) {
            GvMap.toggle(this);
            return true;
        }
        if (sb2.startsWith("Map transparency")) {
            GvMap.cycleAlpha(this);
            return true;
        }
        if ("About".contentEquals(sb2) || sb2.charAt(0) != 'S') {
            char charAt = sb2.charAt(0);
            if (charAt == 'W') {
                WebRtcPanel.show(this);
                return true;
            }
            if (charAt == 'L') {
                WebRtcGlue.shareLog(this);
                return true;
            }
            if (charAt == 'E') {
                RblDl.reset();
                RtmpCli.stop();
                RtmpIn.offAll(this);
                RepPop.exitCleanNow(this);
                finishAndRemoveTask();
                return true;
            }
            H1();
        } else {
            TextView textView = this.w;
            if (textView != null) {
                boolean contentEquals = "CONNECTION".contentEquals(textView.getText());
                LinearLayout linearLayout = this.J;
                if (contentEquals) {
                    textView.setText("LIVE VIDEO");
                    linearLayout.setVisibility(8);
                } else {
                    textView.setText("CONNECTION");
                    linearLayout.setVisibility(0);
                }
            }
        }
        saveDetailsState();
        return true;
    }

    private TextView b1(int i2, int i3) {
        TextView textView = new TextView(this);
        textView.setTextColor(-1);
        textView.setTextSize(i2);
        textView.setTypeface(Typeface.DEFAULT, i3);
        textView.setIncludeFontPadding(true);
        textView.setSingleLine(false);
        return textView;
    }

    private TextView c1() {
        TextView textView = new TextView(this);
        textView.setText("☰");
        textView.setTextColor(-1823);
        textView.setTextSize(24.0f);
        textView.setTypeface(Typeface.DEFAULT, 1);
        textView.setGravity(17);
        textView.setIncludeFontPadding(false);
        textView.setOnClickListener(new View.OnClickListener() { // from class: a.u
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.I1(view);
            }
        });
        textView.setContentDescription("Menu");
        return textView;
    }

    private TextView d1(String str) {
        TextView e1 = e1(13, 1);
        e1.setTextColor(-1);
        e1.setText(str);
        return e1;
    }

    private TextView e1(int i2, int i3) {
        TextView textView = new TextView(this);
        textView.setTextColor(-23552);
        textView.setTextSize(i2);
        textView.setTypeface(Typeface.DEFAULT, i3);
        textView.setIncludeFontPadding(true);
        textView.setSingleLine(true);
        return textView;
    }

    private TextView f1() {
        TextView textView = new TextView(this);
        textView.setTextColor(-1823);
        textView.setTextSize(20.0f);
        textView.setTypeface(Typeface.DEFAULT, 1);
        textView.setGravity(8388627);
        textView.setIncludeFontPadding(true);
        textView.setShadowLayer(8.0f, 0.0f, 0.0f, 2013254991);
        return textView;
    }

    private TextView g1() {
        TextView e1 = e1(28, 1);
        e1.setText("Waiting for Video Feed...");
        e1.postDelayed(new WaitDots(e1), 400L);
        e1.setGravity(17);
        e1.setSingleLine(false);
        e1.setMaxLines(2);
        e1.setShadowLayer(8.0f, 0.0f, 0.0f, -16777216);
        e1.setBackgroundColor(-16777216);
        e1.setPadding(u0(16), u0(16), u0(16), u0(16));
        return e1;
    }

    private void h1() {
        j1();
        i1();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void i1() {
        m mVar = this.f;
        if (mVar != null) {
            mVar.c();
        }
        C0013g c0013g = this.g;
        if (c0013g != null) {
            c0013g.n(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void j1() {
        this.Q = false;
        m mVar = this.e;
        if (mVar != null) {
            mVar.c();
        }
        U1();
    }

    private boolean k1() {
        Surface surface = null;
        Surface surface2 = (this.s == null || !this.s.isValid()) ? null : this.s;
        if (this.t != null && this.t.isValid()) {
            surface = this.t;
        }
        return (surface2 == this.u && surface == this.v) ? false : true;
    }

    private static String l0(UsbAccessory usbAccessory) {
        String c2 = AbstractC0017k.c(usbAccessory);
        if (c2 == null) {
            return null;
        }
        return "accessory:" + c2;
    }

    private void l1() {
    }

    private void m0() {
        this.J.addView(new View(this), new LinearLayout.LayoutParams(-1, u0(6)));
    }

    private void m1(UsbAccessory usbAccessory) {
        if (this.W || !J0(usbAccessory) || !this.f43a.hasPermission(usbAccessory) || !AbstractC0017k.n(usbAccessory)) {
            D1(3000L);
            return;
        }
        if (this.c.isOpen()) {
            return;
        }
        E0("Connecting");
        this.K = w0(AbstractC0015i.e(null, H0(usbAccessory)), "DJI Goggles");
        this.b.close();
        this.h.o();
        A1();
        z1();
        this.c.j(usbAccessory);
        if (!this.c.isOpen()) {
            this.N = false;
            this.K = null;
            D1(3000L);
        } else {
            this.N = true;
            R1();
            this.j.removeCallbacks(this.k);
            K1();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void n0() {
        P1();
    }

    private void n1(UsbDevice usbDevice) {
        if (this.W || !K0(usbDevice) || !this.f43a.hasPermission(usbDevice) || !AbstractC0017k.p(usbDevice) || !AbstractC0017k.j(usbDevice) || this.c.isOpen()) {
            D1(3000L);
            return;
        }
        if (this.b.isOpen()) {
            return;
        }
        this.N = false;
        this.K = null;
        E0("Connecting");
        M1();
        this.h.o();
        A1();
        z1();
        this.c.close();
        this.b.i(usbDevice, a.F.OSD);
        if (this.b.isOpen()) {
            this.j.removeCallbacks(this.k);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void o0() {
        this.j.removeCallbacks(this.k);
        if (this.W || F0()) {
            return;
        }
        long r0 = r0();
        if (r0 > 0) {
            D1(r0);
            return;
        }
        UsbAccessory h2 = AbstractC0017k.h(this.f43a);
        if (h2 != null) {
            x1(h2);
            return;
        }
        List i2 = AbstractC0017k.i(this.f43a);
        if (i2.isEmpty()) {
            F1("No Goggles");
        } else {
            y1((UsbDevice) i2.get(0));
        }
    }

    private LinearLayout.LayoutParams o1() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private View p0() {
        this.Q = false;
        boolean z = getResources().getConfiguration().orientation == 1;
        C0001a c0001a = new C0001a(this);
        this.q = c0001a;
        int i2 = this.R;
        if (i2 <= 0) {
            i2 = 16;
        }
        int i3 = this.S;
        if (i3 <= 0) {
            i3 = 9;
        }
        c0001a.a(i2, i3);
        this.q.getHolder().addCallback(new h(c0001a));
        this.I = g1();
        U1();
        this.r = q0();
        LinearLayout linearLayout = new LinearLayout(this);
        this.J = linearLayout;
        linearLayout.setOrientation(1);
        this.J.setPadding(u0(8), u0(6), u0(8), u0(6));
        this.w = d1("CONNECTION");
        this.x = e1(12, 0);
        TextView e1 = e1(12, 0);
        this.y = e1;
        GvGogWifi.hook(e1, this);
        TextView e12 = e1(12, 0);
        this.z = e12;
        e12.setVisibility(8);
        this.A = d1("LIVE VIDEO");
        TextView e13 = e1(12, 0);
        this.B = e13;
        e13.setSingleLine(false);
        this.B.setMaxLines(2);
        this.C = e1(12, 0);
        TextView e14 = e1(12, 0);
        this.D = e14;
        e14.setVisibility(8);
        this.E = d1("CAMERA SETTINGS");
        this.F = e1(12, 0);
        this.G = e1(12, 0);
        this.H = e1(12, 0);
        this.J.addView(this.w, o1());
        this.J.addView(this.x, o1());
        this.J.addView(this.y, o1());
        this.J.addView(this.z, o1());
        m0();
        this.J.addView(this.A, o1());
        this.J.addView(this.B, o1());
        this.J.addView(this.C, o1());
        this.J.addView(this.D, o1());
        m0();
        this.J.addView(this.E, o1());
        this.J.addView(this.F, o1());
        this.J.addView(this.G, o1());
        this.J.addView(this.H, o1());
        m0();
        TextView d1 = d1("LIVE LINK");
        LinearLayout linearLayout2 = this.J;
        linearLayout2.addView(d1, o1());
        TextView e15 = e1(12, 0);
        linearLayout2.addView(e15, o1());
        GvrHome.bindLive(e15);
        restoreDetailsState();
        R1();
        if (!z) {
            FrameLayout frameLayout = new FrameLayout(this);
            frameLayout.setBackgroundColor(-16777216);
            frameLayout.addView(this.r, new FrameLayout.LayoutParams(-1, -1, 17));
            TextView c1 = c1();
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(u0(40), u0(40), 8388659);
            layoutParams.setMargins(u0(10), u0(10), u0(10), u0(10));
            frameLayout.addView(c1, layoutParams);
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-2, -2, 8388659);
            layoutParams2.setMargins(u0(12), u0(54), u0(12), u0(12));
            frameLayout.addView(this.J, layoutParams2);
            return GvrHome.wrap(this, frameLayout, this.r);
        }
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setBackgroundColor(-16777216);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(16);
        linearLayout4.setPadding(u0(8), u0(6), u0(16), u0(2));
        linearLayout3.addView(linearLayout4, new LinearLayout.LayoutParams(-1, -2));
        linearLayout4.addView(c1(), new LinearLayout.LayoutParams(u0(40), u0(40)));
        TextView f1 = f1();
        f1.setText("RTMP Scanner");
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams3.setMargins(u0(8), 0, 0, 0);
        linearLayout4.addView(f1, layoutParams3);
        linearLayout3.addView(GvrHome.top(this));
        linearLayout3.addView(GvrHome.stage(this, this.r, p1()));
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.setMargins(u0(8), u0(4), u0(8), 0);
        linearLayout3.addView(this.J, layoutParams4);
        return GvrHome.wrap(this, linearLayout3, this.r);
    }

    private int p1() {
        int i2 = getResources().getDisplayMetrics().widthPixels;
        int i3 = this.R;
        if (i3 <= 0) {
            i3 = 16;
        }
        int i4 = this.S;
        if (i4 <= 0) {
            i4 = 9;
        }
        if (i2 <= 0 || i3 <= 0 || i4 <= 0) {
            return u0(220);
        }
        return Math.max(u0(180), (i2 * i4) / i3);
    }

    private FrameLayout q0() {
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundColor(-16777216);
        frameLayout.addView(this.q, new FrameLayout.LayoutParams(-1, -1, 17));
        frameLayout.addView(this.I, new FrameLayout.LayoutParams(-1, -1, 17));
        frameLayout.addView(GvMap.create(this), new FrameLayout.LayoutParams(-1, -1));
        GvMap.hook(frameLayout);
        return frameLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void q1(byte[] bArr, int i2, int i3) {
        v0();
        this.i.a(bArr, i2, i3, new C0007a.InterfaceC0000a() { // from class: a.o
            @Override // mod.goggleview.C0007a.InterfaceC0000a
            public final void a(byte[] bArr2) {
                MainActivity.this.T0(bArr2);
            }
        });
    }

    private long r0() {
        if (this.V == 0) {
            return 0L;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime() - this.V;
        if (elapsedRealtime >= 0 && elapsedRealtime < 2500) {
            return 2500 - elapsedRealtime;
        }
        this.V = 0L;
        return 0L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public UsbAccessory r1(Intent intent) {
        Object parcelableExtra;
        if (Build.VERSION.SDK_INT < 33) {
            return (UsbAccessory) intent.getParcelableExtra("accessory");
        }
        parcelableExtra = intent.getParcelableExtra("accessory", UsbAccessory.class);
        return (UsbAccessory) parcelableExtra;
    }

    private void restoreDetailsState() {
        TextView textView = this.w;
        if (textView == null || getSharedPreferences("goggleview_prefs", 0).getBoolean("show_details", true)) {
            return;
        }
        textView.setText("LIVE VIDEO");
        LinearLayout linearLayout = this.J;
        if (linearLayout != null) {
            linearLayout.setVisibility(8);
        }
    }

    private static String s0(UsbDevice usbDevice) {
        if (usbDevice == null) {
            return null;
        }
        return "device:" + usbDevice.getDeviceId() + ':' + C1(usbDevice.getDeviceName());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public UsbDevice s1(Intent intent) {
        Object parcelableExtra;
        if (Build.VERSION.SDK_INT < 33) {
            return (UsbDevice) intent.getParcelableExtra("device");
        }
        parcelableExtra = intent.getParcelableExtra("device", UsbDevice.class);
        return (UsbDevice) parcelableExtra;
    }

    private void saveDetailsState() {
        TextView textView = this.w;
        if (textView != null) {
            boolean contentEquals = "CONNECTION".contentEquals(textView.getText());
            SharedPreferences.Editor edit = getSharedPreferences("goggleview_prefs", 0).edit();
            edit.putBoolean("show_details", contentEquals);
            edit.apply();
        }
    }

    private LinearLayout.LayoutParams t0() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, 0, 0, u0(10));
        return layoutParams;
    }

    private void t1() {
        IntentFilter intentFilter = new IntentFilter("mod.goggleview.USB_PERMISSION");
        intentFilter.addAction("android.hardware.usb.action.USB_DEVICE_ATTACHED");
        intentFilter.addAction("android.hardware.usb.action.USB_DEVICE_DETACHED");
        intentFilter.addAction("android.hardware.usb.action.USB_ACCESSORY_ATTACHED");
        intentFilter.addAction("android.hardware.usb.action.USB_ACCESSORY_DETACHED");
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(this.Y, intentFilter, 4);
        } else {
            registerReceiver(this.Y, intentFilter);
        }
        this.O = true;
    }

    private int u0(int i2) {
        return Math.round(i2 * getResources().getDisplayMetrics().density);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void u1(final long j) {
        this.j.postDelayed(new Runnable() { // from class: a.q
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.U0(j);
            }
        }, 80L);
    }

    private void v0() {
        if (k1()) {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                n0();
            } else {
                B1(new Runnable() { // from class: a.p
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.n0();
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void v1(final long j) {
        this.j.postDelayed(new Runnable() { // from class: a.r
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.V0(j);
            }
        }, 80L);
    }

    private static String w0(String str, String str2) {
        return (str == null || str.isEmpty()) ? str2 : str;
    }

    private void w1(String str, i iVar) {
        long r0 = r0();
        if (r0 > 0) {
            D1(r0);
            return;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        long e2 = this.o.e(str, elapsedRealtime);
        if (e2 > 0) {
            D1(e2);
            return;
        }
        if (this.o.a(str, elapsedRealtime)) {
            try {
                iVar.a(PendingIntent.getBroadcast(this, str.hashCode(), new Intent("mod.goggleview.USB_PERMISSION").setPackage(getPackageName()), Build.VERSION.SDK_INT >= 31 ? 167772160 : 134217728));
                F1("Allow USB");
            } catch (IllegalArgumentException | SecurityException unused) {
                this.o.b(str);
                F1("Connection Error");
                D1(3000L);
            }
        }
    }

    private String x0(String str, C0009c.a aVar, boolean z) {
        if (!z) {
            return str + ": --";
        }
        return str + ": " + ((!this.P || aVar.b() < 0.0d) ? "--" : String.format(Locale.US, "%.1f fps", Double.valueOf(aVar.b())));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void x1(final UsbAccessory usbAccessory) {
        if (!this.W && AbstractC0017k.n(usbAccessory) && J0(usbAccessory)) {
            if (!this.c.isOpen()) {
                if (this.f43a.hasPermission(usbAccessory)) {
                    m1(usbAccessory);
                    return;
                } else {
                    w1(l0(usbAccessory), new i() { // from class: mod.goggleview.n
                        @Override // mod.goggleview.MainActivity.i
                        public final void a(PendingIntent pendingIntent) {
                            MainActivity.this.X0(usbAccessory, pendingIntent);
                        }
                    });
                    return;
                }
            }
            if (AbstractC0017k.s(this.c.c(), usbAccessory)) {
                this.N = true;
                this.j.removeCallbacks(this.k);
                K1();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String y0(String str) {
        if (str == null) {
            return "Screen Ready";
        }
        String lowerCase = str.toLowerCase(Locale.US);
        if (lowerCase.contains("ready") || lowerCase.contains("output")) {
            return this.P ? "Receiving" : "Screen Ready";
        }
        if (lowerCase.contains("waiting")) {
            return this.P ? "Receiving" : "Screen Ready";
        }
        if (lowerCase.contains("catch-up")) {
            return "Receiving";
        }
        if (!lowerCase.contains("failed") && !lowerCase.contains("unable") && !lowerCase.contains("error")) {
            return "Screen Ready";
        }
        this.P = false;
        return "Video Error";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void y1(final UsbDevice usbDevice) {
        if (!this.W && AbstractC0017k.p(usbDevice) && AbstractC0017k.j(usbDevice) && K0(usbDevice) && !this.c.isOpen()) {
            if (this.b.isOpen()) {
                if (O0(this.b.b(), usbDevice)) {
                    this.j.removeCallbacks(this.k);
                }
            } else if (this.f43a.hasPermission(usbDevice)) {
                n1(usbDevice);
            } else {
                w1(s0(usbDevice), new i() { // from class: mod.goggleview.o
                    @Override // mod.goggleview.MainActivity.i
                    public final void a(PendingIntent pendingIntent) {
                        MainActivity.this.W0(usbDevice, pendingIntent);
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String z0(String str) {
        if (str == null) {
            return "Connection Error";
        }
        String lowerCase = str.toLowerCase(Locale.US);
        if (lowerCase.contains("opened")) {
            this.P = false;
            return "Connected";
        }
        if (lowerCase.contains("liveview frames") || lowerCase.startsWith("usb receiving")) {
            this.P = true;
            return "Receiving";
        }
        if (lowerCase.contains("usb accessory receiving")) {
            return this.P ? "Receiving" : "Waiting";
        }
        if (lowerCase.contains("waiting for liveview")) {
            this.P = false;
            return "Waiting";
        }
        if (lowerCase.contains("waiting") || lowerCase.contains("timeout") || lowerCase.contains("trigger started") || lowerCase.contains("trigger sent")) {
            if (this.P) {
                return "Receiving";
            }
            this.P = false;
            return "Waiting";
        }
        if (lowerCase.contains("stream ended") || lowerCase.contains("detached") || lowerCase.contains("unavailable")) {
            this.P = false;
            return "Disconnected";
        }
        if (lowerCase.contains("permission")) {
            this.P = false;
            return "USB Access Needed";
        }
        if (!lowerCase.contains("failed") && !lowerCase.contains("unable") && !lowerCase.contains("error")) {
            return this.P ? "Receiving" : "Ready";
        }
        this.P = false;
        return "Connection Error";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void z1() {
        this.U = a.g.b();
        R1();
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        try {
            GvrDbl.feed(this, motionEvent);
        } catch (Throwable th) {
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    public boolean gvrLive() {
        boolean z = this.Q;
        return !z ? this.P : z;
    }

    public String gvrText(int i2) {
        TextView textView;
        TextView textView2;
        TextView textView3;
        if (i2 == 0) {
            textView = this.B;
            textView2 = this.C;
            textView3 = this.D;
        } else {
            textView = this.F;
            textView2 = this.G;
            textView3 = this.H;
        }
        return GvrHome.join(textView, textView2, textView3);
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (GvMap.back() || GvrAbout.back() || GvrDbl.back(this)) {
            return;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        if (elapsedRealtime - this.bk >= 2000) {
            this.bk = elapsedRealtime;
            Toast.makeText(this, "Press back again to exit", 0).show();
        } else {
            RblDl.reset();
            finish();
        }
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (GvMap.fsOn) {
            GvMap.log("MainActivity: config change ignored while fullscreen map is open");
            return;
        }
        j1();
        this.s = null;
        P1();
        setContentView(p0());
        P1();
        R1();
        GvrDbl.apply(this);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        SigGuard.init(this);
        GvrBat.start(this);
        new Handler(Looper.getMainLooper());
        WifiTune.load(this);
        RamClean.run(this);
        getWindow().addFlags(128);
        this.f43a = (UsbManager) getSystemService("usb");
        this.e = new m(new c(), "phone-h264-decoder", C0010d.a.PHONE_LOW_LATENCY);
        this.f = new m(new d(), "hdmi-h264-decoder", C0010d.a.HDMI_SMOOTH);
        this.b = new K(this, new e());
        this.c = new I(this, new f());
        this.d = new C0016j(this.c, new C0016j.a() { // from class: a.v
            @Override // mod.goggleview.C0016j.a
            public final void a(String str) {
                MainActivity.this.S0(str);
            }
        });
        this.g = new C0013g(this, new g());
        setContentView(p0());
        t1();
        this.g.s(true);
        this.g.v();
        R1();
        new WifiRx(this).start();
        RtmpCli.init(this);
        RtmpCli.resetLock();
        if (!C0(getIntent())) {
            o0();
        }
        new Handler(Looper.getMainLooper()).postDelayed(new UpdChk(this, 8), 1500L);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        RepPop.exitClean(this);
        WebRtcGlue.destroy();
        WifiRx.shutdown();
        if (isFinishing()) {
            RtmpCli.kbps = 0;
            RtmpCli.Bridge.wInit = false;
            RtmpIn.offAll(this);
        }
        RtmpIn.stop();
        RtmpCli.stop();
        RtmpCli.resetLock();
        this.W = true;
        this.j.removeCallbacksAndMessages(null);
        this.o.d();
        if (this.O) {
            unregisterReceiver(this.Y);
            this.O = false;
        }
        M1();
        this.b.close();
        this.c.close();
        this.g.close();
        this.e.close();
        this.f.close();
        super.onDestroy();
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (C0(intent)) {
            return;
        }
        D1(500L);
    }

    @Override // android.app.Activity
    protected void onPause() {
        boolean unused = RtmpCli.panelOpen = false;
        L1();
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        GvrBat.start(this);
        boolean unused = RtmpCli.panelOpen = true;
        WaitFeed.resume();
        j1();
        J1();
        if (P0()) {
            return;
        }
        D1(500L);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z) {
            GvrDbl.focus(this);
        }
    }

    public void rtmpNal(byte[] bArr) {
        long elapsedRealtime = SystemClock.elapsedRealtime();
        this.rtmpAt = elapsedRealtime;
        m.rtmpMs = elapsedRealtime;
        if (this.W) {
            return;
        }
        v0();
        T0(bArr);
    }

    public String srcText() {
        return I0();
    }

    public void wfRefresh() {
        U1();
    }

    public String wifiDec() {
        m mVar = this.e;
        return mVar != null ? mVar.stat() : "Dec: none";
    }

    public void wifiFeed(byte[] bArr, int i2) {
        RblDl.wifiNow();
        this.wifiSrc = true;
        if (this.W) {
            return;
        }
        q1(bArr, 0, i2);
    }

    public void wifiForce() {
        m mVar = this.e;
        if (mVar != null) {
            mVar.wifiForce();
        }
        m mVar2 = this.f;
        if (mVar2 != null) {
            mVar2.wifiForce();
        }
    }

    public boolean wifiLive() {
        return I0().equals("Source: DJI Goggles 3 (Wi-Fi)");
    }

    public void wifiPost(Runnable runnable) {
        B1(runnable);
    }

    public void wifiUi(int i2) {
        this.wifiSrc = true;
        if (i2 == 1) {
            S1(0.0d);
        } else {
            this.wifiSrc = false;
            E0("Waiting");
        }
    }
}
