package mod.goggleview;

import a.C0005e;
import android.os.SystemClock;
import mod.goggleview.C0016j;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: mod.goggleview.j, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
public final class C0016j implements AutoCloseable {
    private static final byte[] j = new byte[0];
    private static final byte[] k = b("55cc49572d000000552d04f20228f3fe40009902020000d507000000000013000d0063616d6361705f636f6d6d6f6e00000000d093923a");
    private static final byte[] l = b("55cc49571b000000551b0475023cf4fe400088170000230041505000000000000258a63418");

    /* renamed from: a, reason: collision with root package name */
    private final I f74a;
    private final a b;
    private final C0005e c = new C0005e();
    private volatile boolean d;
    private volatile int e;
    private Thread f;
    private long g;
    private long h;
    private long i;

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.j$a */
    public interface a {
        void a(String str);
    }

    public C0016j(I i, a aVar) {
        this.f74a = i;
        this.b = aVar;
    }

    private static byte[] b(String str) {
        int length = str.length();
        if ((length & 1) != 0) {
            throw new IllegalArgumentException("Odd-length hex string");
        }
        byte[] bArr = new byte[length / 2];
        for (int i = 0; i < length; i += 2) {
            int digit = Character.digit(str.charAt(i), 16);
            int digit2 = Character.digit(str.charAt(i + 1), 16);
            if (digit < 0 || digit2 < 0) {
                throw new IllegalArgumentException("Invalid hex character");
            }
            bArr[i / 2] = (byte) ((digit << 4) | digit2);
        }
        return bArr;
    }

    private void d(String str) {
        a aVar = this.b;
        if (aVar != null) {
            aVar.a(str);
        }
    }

    private boolean e(int i) {
        return this.f74a.l(this.c.a(i, j), false);
    }

    private boolean f() {
        return e(25) || e(31) || e(41) || e(43);
    }

    private void g() {
        try {
            Thread.sleep(1000L);
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: j, reason: merged with bridge method [inline-methods] */
    public void c(int i) {
        long elapsedRealtime = SystemClock.elapsedRealtime();
        long j2 = 0;
        while (this.d && i == this.e) {
            boolean l2 = this.f74a.l(k, false);
            boolean l3 = this.f74a.l(l, false);
            if (l2 && l3) {
                this.g++;
            } else {
                this.h++;
                if (!this.f74a.isOpen()) {
                    this.d = false;
                    d("Liveview trigger stopped: USB accessory unavailable");
                    return;
                }
            }
            long elapsedRealtime2 = SystemClock.elapsedRealtime();
            if (elapsedRealtime2 - j2 >= 5000) {
                if (f()) {
                    this.i++;
                }
                j2 = elapsedRealtime2;
            }
            if (elapsedRealtime2 - elapsedRealtime >= 5000) {
                d("Liveview trigger sent=" + this.g + " failed=" + this.h + " settings=" + this.i);
                elapsedRealtime = elapsedRealtime2;
            }
            g();
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        i();
    }

    public synchronized void h() {
        if (this.d) {
            return;
        }
        this.g = 0L;
        this.h = 0L;
        this.i = 0L;
        this.d = true;
        final int i = this.e + 1;
        this.e = i;
        Thread thread = new Thread(new Runnable() { // from class: a.f
            @Override // java.lang.Runnable
            public final void run() {
                C0016j.this.c(i);
            }
        }, "dji-liveview-trigger");
        this.f = thread;
        thread.start();
        d("Liveview trigger started");
    }

    public void i() {
        Thread thread;
        synchronized (this) {
            try {
                this.d = false;
                this.e++;
                thread = this.f;
                this.f = null;
                if (thread != null) {
                    thread.interrupt();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        if (thread == null || thread == Thread.currentThread()) {
            return;
        }
        try {
            thread.join(300L);
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
        }
    }
}
