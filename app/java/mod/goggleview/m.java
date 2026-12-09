package mod.goggleview;

import android.media.MediaCodec;
import android.media.MediaCrypto;
import android.media.MediaFormat;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.Surface;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import mod.goggleview.C0010d;
import mod.goggleview.l;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* loaded from: classes3.dex */
public final class m implements AutoCloseable {
    public static volatile long rtmpMs;
    private volatile long A;
    private volatile long B;
    private final a b;
    private final C0010d c;
    private final LinkedBlockingQueue e;
    private final Thread g;
    private long gvB;
    private long gvGap;
    private int gvK;
    private long gvLast;
    private int gvN;
    private long gvT0;
    private Surface i;
    private MediaCodec j;
    private long p;
    private byte[] q;
    private byte[] r;
    private volatile byte[] s;
    private volatile byte[] t;
    private boolean u;
    private boolean v;
    private boolean x;
    private boolean y;
    private volatile long z;

    /* renamed from: a, reason: collision with root package name */
    private final Object f78a = new Object();
    private final C0007a d = new C0007a();
    private final MediaCodec.BufferInfo f = new MediaCodec.BufferInfo();
    private volatile boolean h = true;
    private final AtomicLong k = new AtomicLong();
    private final AtomicLong l = new AtomicLong();
    private final AtomicLong m = new AtomicLong();
    private final AtomicLong n = new AtomicLong();
    private final AtomicBoolean o = new AtomicBoolean();
    private boolean w = true;
    private volatile long C = -1;
    private final AtomicBoolean D = new AtomicBoolean(true);

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    public interface a {
        void a(long j);

        void b(String str);

        void c(String str, Throwable th);

        void d(long j);

        void e(int i, int i2);
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    private enum b {
        CONSUMED,
        RETRY,
        DISCONTINUITY
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    private static final class c {

        /* renamed from: a, reason: collision with root package name */
        private final byte[] f80a;
        private final int b;
        private final long c;
        private final long d;

        private c(byte[] bArr, int i, long j, long j2) {
            this.f80a = bArr;
            this.b = i;
            this.c = j;
            this.d = j2;
        }
    }

    public m(a aVar, String str, C0010d.a aVar2) {
        this.b = aVar;
        C0010d c0010d = new C0010d(aVar2);
        this.c = c0010d;
        this.e = new LinkedBlockingQueue(c0010d.b());
        Thread thread = new Thread(new Runnable() { // from class: a.j
            @Override // java.lang.Runnable
            public final void run() {
                mod.goggleview.m.this.f();
            }
        }, str);
        this.g = thread;
        if (SigGuard.ok()) {
            thread.start();
        }
    }

    private void A() {
        byte[] bArr;
        x();
        if (this.h) {
            Surface surface = this.i;
            if (surface == null || !surface.isValid()) {
                r("Waiting for video surface");
                return;
            }
            if (!this.u || !this.v || (bArr = this.q) == null || this.r == null) {
                r("Waiting for H.264 parameter sets");
                return;
            }
            try {
                try {
                    try {
                        l.b b2 = l.b(bArr);
                        int b3 = b2 == null ? 3840 : b2.b();
                        int a2 = b2 == null ? 2160 : b2.a();
                        MediaFormat createVideoFormat = MediaFormat.createVideoFormat("video/avc", b3, a2);
                        createVideoFormat.setInteger("max-input-size", 8388608);
                        byte[] bArr2 = this.q;
                        createVideoFormat.setByteBuffer("csd-0", ByteBuffer.wrap(Arrays.copyOf(bArr2, bArr2.length)));
                        byte[] bArr3 = this.r;
                        createVideoFormat.setByteBuffer("csd-1", ByteBuffer.wrap(Arrays.copyOf(bArr3, bArr3.length)));
                        int i = Build.VERSION.SDK_INT;
                        if (i >= 30 && !this.c.a()) {
                            createVideoFormat.setInteger("low-latency", 1);
                        }
                        if (!this.c.a()) {
                            createVideoFormat.setInteger("vendor.qti-ext-dec-low-latency.enable", 1);
                        }
                        createVideoFormat.setInteger("priority", 0);
                        createVideoFormat.setInteger("operating-rate", 120);
                        createVideoFormat.setInteger("frame-rate", 60);
                        MediaCodec createDecoderByType = MediaCodec.createDecoderByType("video/avc");
                        this.j = createDecoderByType;
                        try {
                            createDecoderByType.configure(createVideoFormat, this.i, (MediaCrypto) null, 0);
                        } catch (IllegalStateException e) {
                            if (i >= 30) {
                                createVideoFormat.removeKey("low-latency");
                                createVideoFormat.removeKey("operating-rate");
                            }
                            i = 0;
                            try {
                                createDecoderByType.release();
                            } catch (Throwable unused) {
                            }
                            MediaCodec createDecoderByType2 = MediaCodec.createDecoderByType("video/avc");
                            this.j = createDecoderByType2;
                            createDecoderByType2.configure(createVideoFormat, this.i, (MediaCrypto) null, 0);
                        }
                        this.j.start();
                        byte[] bArr4 = this.q;
                        this.s = Arrays.copyOf(bArr4, bArr4.length);
                        byte[] bArr5 = this.r;
                        this.t = Arrays.copyOf(bArr5, bArr5.length);
                        if (i >= 30 && !this.c.a()) {
                            Bundle bundle = new Bundle();
                            bundle.putInt("low-latency", 1);
                            try {
                                this.j.setParameters(bundle);
                            } catch (IllegalArgumentException | IllegalStateException unused2) {
                            }
                        }
                        r("Decoder ready " + b3 + "x" + a2);
                    } catch (IllegalArgumentException e2) {
                        e = e2;
                        o("Unable to start H.264 decoder", e);
                        x();
                    }
                } catch (IllegalStateException e3) {
                    e = e3;
                    o("Unable to start H.264 decoder", e);
                    x();
                }
            } catch (IOException e4) {
                e = e4;
                o("Unable to start H.264 decoder", e);
                x();
            }
        }
    }

    private void B() {
        this.C = -1L;
        this.D.set(true);
        q(this.z);
    }

    private void C() {
        this.k.set(0L);
        this.l.set(0L);
        this.m.set(0L);
        this.n.set(0L);
        this.A = 0L;
        this.B = 0L;
    }

    private synchronized void E() {
        this.u = false;
        this.v = false;
        this.w = true;
        this.q = null;
        this.r = null;
        this.p = 0L;
    }

    private synchronized void F() {
        try {
            boolean z = false;
            boolean z2 = this.q != null;
            this.u = z2;
            if (z2 && this.r != null) {
                z = true;
            }
            this.v = z;
            this.w = true;
            this.p = 0L;
        } catch (Throwable th) {
            throw th;
        }
    }

    private synchronized void G() {
        Surface surface = this.i;
        if (surface != null && surface.isValid() && this.u && this.v) {
            long elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos() / 1000;
            LinkedBlockingQueue linkedBlockingQueue = this.e;
            byte[] bArr = this.q;
            linkedBlockingQueue.offer(new c(Arrays.copyOf(bArr, bArr.length), 7, elapsedRealtimeNanos, this.z));
            LinkedBlockingQueue linkedBlockingQueue2 = this.e;
            byte[] bArr2 = this.r;
            linkedBlockingQueue2.offer(new c(Arrays.copyOf(bArr2, bArr2.length), 8, elapsedRealtimeNanos, this.z));
        }
    }

    private boolean I(byte[] bArr, int i) {
        if (i == 7) {
            byte[] bArr2 = this.q;
            if (bArr2 != null && Arrays.equals(bArr, bArr2)) {
                return true;
            }
            this.q = Arrays.copyOf(bArr, bArr.length);
            this.r = null;
            this.u = true;
            this.v = false;
            this.w = true;
            return true;
        }
        if (i == 8) {
            if (!this.u) {
                return false;
            }
            this.r = Arrays.copyOf(bArr, bArr.length);
            this.v = true;
            return true;
        }
        if (!this.u || !this.v) {
            return false;
        }
        if (i == 5) {
            this.w = false;
            return true;
        }
        if (this.w) {
            return false;
        }
        return i == 1 || i == 9;
    }

    private static int J(byte[] bArr) {
        if (bArr.length >= 4 && bArr[0] == 0 && bArr[1] == 0 && bArr[2] == 0 && bArr[3] == 1) {
            return 4;
        }
        return (bArr.length >= 3 && bArr[0] == 0 && bArr[1] == 0 && bArr[2] == 1) ? 3 : -1;
    }

    private void b() {
        if (this.o.getAndSet(false)) {
            synchronized (this.f78a) {
                A();
            }
        }
    }

    private synchronized void d(String str) {
        if (this.y) {
            return;
        }
        int size = this.e.size();
        this.e.clear();
        this.z++;
        this.m.addAndGet(size);
        B();
        this.n.incrementAndGet();
        this.w = true;
        this.x = true;
        this.y = true;
        this.A = 0L;
        this.B = 0L;
        AtomicBoolean atomicBoolean = this.o;
        if (!"queue full".equals(str)) {
            atomicBoolean.set(true);
        }
        r("Decoder waiting for IDR after " + str);
    }

    private void e(long j) {
        int size = this.e.size();
        if (!this.y) {
            this.e.clear();
            this.z++;
            this.m.addAndGet(size);
            B();
            this.n.incrementAndGet();
            AtomicBoolean atomicBoolean = this.o;
        }
        boolean z = this.q != null;
        this.u = z;
        this.v = z && this.r != null;
        this.w = false;
        this.x = false;
        this.y = false;
        this.A = 0L;
        this.B = 0L;
        G();
        y(size, j);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void f() {
        while (true) {
            c cVar = null;
            while (this.h) {
                try {
                    b();
                    if (cVar == null) {
                        cVar = (c) this.e.poll(SystemClock.elapsedRealtime() - rtmpMs < 1500 ? 2L : 50L, TimeUnit.MILLISECONDS);
                    }
                    if (cVar == null) {
                        h(false);
                    } else if (cVar.d != this.z) {
                        this.m.incrementAndGet();
                    } else {
                        b i = i(cVar);
                        if (i != b.CONSUMED) {
                            if (i == b.DISCONTINUITY) {
                                this.m.incrementAndGet();
                                try {
                                    d("decoder discontinuity");
                                    break;
                                } catch (InterruptedException unused) {
                                    cVar = null;
                                    if (this.h) {
                                        Thread.currentThread().interrupt();
                                    }
                                }
                            } else {
                                continue;
                            }
                        }
                    }
                } catch (InterruptedException unused2) {
                }
            }
            return;
        }
    }

    private long g() {
        long j = this.A;
        long j2 = this.B;
        if (j <= 0 || j2 <= 0) {
            return 0L;
        }
        return Math.max(0L, j - j2);
    }

    private void gvDiag(long j, byte[] bArr) {
        if (n(bArr) == 5) {
            this.gvK++;
        }
        int i = this.gvN + 1;
        this.gvN = i;
        this.gvB += bArr.length;
        long j2 = this.gvLast;
        if (j2 != 0) {
            long j3 = j - j2;
            if (j3 > this.gvGap) {
                this.gvGap = j3;
            }
        }
        this.gvLast = j;
        long j4 = this.gvT0;
        if (j4 == 0) {
            this.gvT0 = j;
            return;
        }
        long j5 = j - j4;
        if (j5 >= 1000000) {
            Log.i("GVdec", "diag win=" + (j5 / 1000) + "ms nal=" + i + " kbit=" + ((this.gvB * 8) / 1000) + " idr=" + this.gvK + " maxGapMs=" + (this.gvGap / 1000) + " q=" + this.e.size() + " qAgeMs=" + (u(j) / 1000) + " decLagMs=" + (g() / 1000) + " decIn=" + this.k.get() + " out=" + this.l.get() + " drop=" + this.m.get());
            this.gvN = 0;
            this.gvK = 0;
            this.gvB = 0L;
            this.gvGap = 0L;
            this.gvT0 = j;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:42:0x0053, code lost:
    
        return;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void h(boolean z) {
        synchronized (this.f78a) {
            MediaCodec mediaCodec = this.j;
            if (mediaCodec == null) {
                return;
            }
            while (true) {
                try {
                    int dequeueOutputBuffer = mediaCodec.dequeueOutputBuffer(this.f, 0L);
                    if (dequeueOutputBuffer >= 0) {
                        MediaCodec.BufferInfo bufferInfo = this.f;
                        boolean z2 = bufferInfo.size > 0 && (bufferInfo.flags & 2) == 0;
                        mediaCodec.releaseOutputBuffer(dequeueOutputBuffer, z2);
                        if (z2) {
                            this.l.incrementAndGet();
                            this.B = this.f.presentationTimeUs;
                            long j = this.z;
                            this.C = j;
                            if (this.D.compareAndSet(true, false)) {
                                p(j);
                            }
                        }
                        if ((this.f.flags & 4) != 0 || z) {
                            break;
                        }
                    } else {
                        if (dequeueOutputBuffer != -2) {
                            if (dequeueOutputBuffer == -1) {
                                return;
                            } else {
                                return;
                            }
                        }
                        MediaFormat outputFormat = mediaCodec.getOutputFormat();
                        s(outputFormat);
                        r("Decoder output " + outputFormat);
                    }
                } catch (IllegalStateException e) {
                    o("Decoder failed while draining output", e);
                    d("output failure");
                    return;
                }
            }
        }
    }

    private b i(c cVar) {
        synchronized (this.f78a) {
            try {
                if (cVar.d != this.z) {
                    return b.CONSUMED;
                }
                MediaCodec mediaCodec = this.j;
                if (mediaCodec == null) {
                    return b.CONSUMED;
                }
                try {
                    int dequeueInputBuffer = mediaCodec.dequeueInputBuffer(5000L);
                    int i = 0;
                    if (dequeueInputBuffer < 0) {
                        h(false);
                        return b.RETRY;
                    }
                    ByteBuffer inputBuffer = mediaCodec.getInputBuffer(dequeueInputBuffer);
                    long j = cVar.c;
                    if (inputBuffer != null && inputBuffer.capacity() >= cVar.f80a.length) {
                        inputBuffer.clear();
                        inputBuffer.put(cVar.f80a);
                        mediaCodec.queueInputBuffer(dequeueInputBuffer, 0, cVar.f80a.length, j, 0);
                        this.k.incrementAndGet();
                        if (cVar.b == 1 || cVar.b == 5) {
                            this.A = j;
                        }
                        h(false);
                        return b.CONSUMED;
                    }
                    mediaCodec.queueInputBuffer(dequeueInputBuffer, 0, 0, j, 0);
                    StringBuilder sb = new StringBuilder();
                    sb.append("Decoder input buffer too small nal=");
                    sb.append(cVar.f80a.length);
                    sb.append(" capacity=");
                    if (inputBuffer != null) {
                        i = inputBuffer.capacity();
                    }
                    sb.append(i);
                    r(sb.toString());
                    return b.DISCONTINUITY;
                } catch (IllegalStateException e) {
                    o("Decoder state changed while feeding H.264 data", e);
                    return b.DISCONTINUITY;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private static int j(MediaFormat mediaFormat, String str, int i) {
        if (mediaFormat != null && mediaFormat.containsKey(str)) {
            try {
                return mediaFormat.getInteger(str);
            } catch (ClassCastException | NullPointerException unused) {
            }
        }
        return i;
    }

    private void m() {
        if (this.g == Thread.currentThread()) {
            return;
        }
        try {
            this.g.join(500L);
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
        }
    }

    private static int n(byte[] bArr) {
        int J = J(bArr);
        if (J < 0 || J >= bArr.length) {
            return -1;
        }
        return bArr[J] & 31;
    }

    private void o(String str, Throwable th) {
        Log.e("GVdec", String.valueOf(str), th);
        a aVar = this.b;
        if (aVar != null) {
            aVar.c(str, th);
        }
    }

    private void p(long j) {
        a aVar = this.b;
        if (aVar != null) {
            aVar.d(j);
        }
    }

    private void q(long j) {
        a aVar = this.b;
        if (aVar != null) {
            aVar.a(j);
        }
    }

    private void r(String str) {
        Log.i("GVdec", String.valueOf(str));
        a aVar = this.b;
        if (aVar != null) {
            aVar.b(str);
        }
    }

    private void s(MediaFormat mediaFormat) {
        int j = j(mediaFormat, "width", 0);
        int j2 = j(mediaFormat, "height", 0);
        int j3 = j(mediaFormat, "crop-left", 0);
        int j4 = j(mediaFormat, "crop-right", -1);
        int j5 = j(mediaFormat, "crop-top", 0);
        int j6 = j(mediaFormat, "crop-bottom", -1);
        if (j4 >= j3 && j6 >= j5) {
            j = (j4 - j3) + 1;
            j2 = (j6 - j5) + 1;
        }
        int j7 = j(mediaFormat, "rotation-degrees", 0);
        if (j7 == 90 || j7 == 270) {
            int i = j2;
            j2 = j;
            j = i;
        }
        a aVar = this.b;
        if (aVar == null || j <= 0 || j2 <= 0) {
            return;
        }
        aVar.e(j, j2);
    }

    private synchronized void t(byte[] bArr) {
        if (bArr.length == 0) {
            return;
        }
        int n = n(bArr);
        if (n <= 0) {
            this.m.incrementAndGet();
            return;
        }
        if (!I(bArr, n)) {
            this.m.incrementAndGet();
            return;
        }
        if (n == 7 || n == 8) {
            z();
        }
        long elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos() / 1000;
        gvDiag(elapsedRealtimeNanos, bArr);
        boolean d = this.c.d(this.e.size(), u(elapsedRealtimeNanos), g());
        if (SystemClock.elapsedRealtime() - rtmpMs < 1500) {
        }
        if (d) {
            this.x = true;
        }
        if (this.c.c(this.x, n)) {
            e(elapsedRealtimeNanos);
        }
        if (this.e.offer(new c(bArr, n, elapsedRealtimeNanos, this.z))) {
            return;
        }
        d("queue full");
        if (n == 5 && this.u && this.v) {
            this.w = false;
            e(elapsedRealtimeNanos);
            this.e.offer(new c(bArr, n, elapsedRealtimeNanos, this.z));
        } else {
            this.m.incrementAndGet();
        }
    }

    private long u(long j) {
        c cVar = (c) this.e.peek();
        if (cVar == null) {
            return 0L;
        }
        return Math.max(0L, j - cVar.c);
    }

    private void x() {
        MediaCodec mediaCodec = this.j;
        this.j = null;
        this.s = null;
        this.t = null;
        if (mediaCodec == null) {
            return;
        }
        try {
            mediaCodec.stop();
        } catch (RuntimeException unused) {
        }
        try {
            mediaCodec.release();
        } catch (RuntimeException unused2) {
        }
    }

    private void y(int i, long j) {
        long j2 = j / 1000;
        if (j2 - this.p >= 2000) {
            this.p = j2;
            r("Decoder catch-up droppedQueued=" + i + " pending=" + this.e.size() + " flushes=" + this.n.get());
        }
    }

    private void z() {
        if (!this.u || !this.v || this.q == null || this.r == null) {
            return;
        }
        byte[] bArr = this.s;
        byte[] bArr2 = this.t;
        if (Arrays.equals(this.q, bArr) && Arrays.equals(this.r, bArr2)) {
            return;
        }
        this.o.set(true);
    }

    public void D() {
        synchronized (this.f78a) {
            try {
                if (this.h) {
                    this.d.f();
                    this.e.clear();
                    this.z++;
                    this.x = false;
                    B();
                    this.y = false;
                    this.o.set(false);
                    E();
                    C();
                    A();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void H(Surface surface) {
        synchronized (this.f78a) {
            try {
                if (this.h) {
                    this.i = surface;
                    this.d.f();
                    this.e.clear();
                    this.z++;
                    this.x = false;
                    B();
                    this.y = false;
                    this.o.set(false);
                    F();
                    C();
                    A();
                    G();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public C0011e K() {
        return new C0011e(this.k.get(), this.l.get(), this.m.get(), this.e.size(), this.n.get());
    }

    public void L() {
        synchronized (this.f78a) {
            this.d.f();
            this.e.clear();
            this.z++;
            this.x = false;
            B();
            this.y = false;
            this.o.set(false);
            E();
            C();
            x();
        }
    }

    public void c() {
        synchronized (this.f78a) {
            this.C = -1L;
            this.D.set(true);
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.h = false;
        this.g.interrupt();
        m();
        synchronized (this.f78a) {
            x();
            this.i = null;
        }
    }

    public boolean k(long j) {
        return l(j) && j == this.C;
    }

    public boolean l(long j) {
        return j == this.z;
    }

    public String stat() {
        return "Dec in=" + this.k.get() + " out=" + this.l.get() + " drop=" + this.m.get() + " flush=" + this.n.get() + " q=" + this.e.size();
    }

    public synchronized void v(byte[] bArr) {
        try {
            if (this.h && bArr != null && bArr.length != 0) {
                int n = n(bArr);
                if (n == 7) {
                    this.q = Arrays.copyOf(bArr, bArr.length);
                    this.r = null;
                    this.u = true;
                    this.v = false;
                    this.w = true;
                } else if (n == 8 && this.q != null) {
                    this.r = Arrays.copyOf(bArr, bArr.length);
                    this.u = true;
                    this.v = true;
                }
            }
        } finally {
        }
    }

    public void w(byte[] bArr) {
        if (!this.h || bArr == null || bArr.length == 0) {
            return;
        }
        t(bArr);
    }

    public synchronized void wifiForce() {
        if (this.u && this.v) {
            this.w = false;
        }
    }
}
