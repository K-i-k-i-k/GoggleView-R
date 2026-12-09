package mod.goggleview;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.os.SystemClock;
import mod.goggleview.AbstractC0017k;
import mod.goggleview.K;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* loaded from: classes3.dex */
public final class K implements AutoCloseable {

    /* renamed from: a, reason: collision with root package name */
    private final UsbManager f42a;
    private final a b;
    private volatile boolean c;
    private volatile int d;
    private UsbDevice e;
    private a.F f = a.F.OSD;
    private UsbDeviceConnection g;
    private AbstractC0017k.a h;
    private Thread i;

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    public interface a {
        void a(byte[] bArr, int i);

        void b(String str, Throwable th);

        void c(String str);

        void d(double d, long j);
    }

    public K(Context context, a aVar) {
        this.f42a = (UsbManager) context.getSystemService("usb");
        this.b = aVar;
    }

    private boolean c(int i, UsbDeviceConnection usbDeviceConnection) {
        boolean z = false;
        if (!this.c || i != this.d) {
            return false;
        }
        synchronized (this) {
            try {
                if (this.c && i == this.d && this.g == usbDeviceConnection) {
                    z = true;
                }
            } finally {
            }
        }
        return z;
    }

    private static void d(Thread thread) {
        if (thread == Thread.currentThread()) {
            return;
        }
        try {
            thread.join(1500L);
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean f(int i, UsbDeviceConnection usbDeviceConnection) {
        if (i != this.d) {
            return false;
        }
        synchronized (this) {
            try {
                if (i == this.d && this.g == usbDeviceConnection) {
                    this.c = false;
                    return true;
                }
                return false;
            } finally {
            }
        }
    }

    private void g(String str, Throwable th) {
        a aVar = this.b;
        if (aVar != null) {
            aVar.b(str, th);
        }
    }

    private void h(String str) {
        a aVar = this.b;
        if (aVar != null) {
            aVar.c(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: j, reason: merged with bridge method [inline-methods] */
    public void e(int i, UsbDeviceConnection usbDeviceConnection, AbstractC0017k.a aVar) {
        K k;
        String str;
        K k2 = this;
        int i2 = 65536;
        byte[] bArr = new byte[65536];
        long elapsedRealtime = SystemClock.elapsedRealtime();
        long j = elapsedRealtime;
        long j2 = 0;
        long j3 = 0;
        long j4 = 0;
        while (c(i, usbDeviceConnection)) {
            try {
                long j5 = elapsedRealtime;
                try {
                    int bulkTransfer = usbDeviceConnection.bulkTransfer(aVar.b, bArr, i2, 1000);
                    if (!c(i, usbDeviceConnection)) {
                        break;
                    }
                    long elapsedRealtime2 = SystemClock.elapsedRealtime();
                    if (bulkTransfer > 0) {
                        j2 += bulkTransfer;
                        a aVar2 = k2.b;
                        if (aVar2 != null) {
                            aVar2.a(bArr, bulkTransfer);
                        }
                        if (!c(i, usbDeviceConnection)) {
                            break;
                        } else {
                            j4 = elapsedRealtime2;
                        }
                    }
                    if (elapsedRealtime2 - j >= 2000) {
                        double max = ((Math.max(0L, j2 - j3) * 8.0d) / Math.max(1L, r0)) / 1000.0d;
                        long max2 = Math.max(0L, elapsedRealtime2 - (j4 > 0 ? j4 : j5));
                        k = this;
                        a aVar3 = k.b;
                        if (aVar3 != null) {
                            aVar3.d(max, max2);
                        }
                        if (!c(i, usbDeviceConnection)) {
                            return;
                        }
                        if (max2 < 1500) {
                            str = "USB receiving " + j2 + " bytes";
                        } else {
                            str = "USB waiting for video";
                        }
                        k.h(str);
                        j = elapsedRealtime2;
                        j3 = j2;
                    } else {
                        k = this;
                    }
                    k2 = k;
                    elapsedRealtime = j5;
                    i2 = 65536;
                } catch (RuntimeException e) {
                    e = e;
                    K k3 = k2;
                    if (f(i, usbDeviceConnection)) {
                        k3.g("USB read failed", e);
                        return;
                    }
                    return;
                }
            } catch (RuntimeException e2) {
                e = e2;
            }
        }
    }

    public synchronized UsbDevice b() {
        return this.e;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        Thread thread;
        UsbDeviceConnection usbDeviceConnection;
        AbstractC0017k.a aVar;
        synchronized (this) {
            this.c = false;
            this.d++;
            thread = this.i;
            usbDeviceConnection = this.g;
            aVar = this.h;
            this.i = null;
            this.g = null;
            this.h = null;
            this.e = null;
        }
        if (usbDeviceConnection != null) {
            if (aVar != null) {
                try {
                    usbDeviceConnection.releaseInterface(aVar.f75a);
                } catch (RuntimeException unused) {
                }
            }
            try {
                usbDeviceConnection.close();
            } catch (RuntimeException unused2) {
            }
        }
        if (thread != null) {
            thread.interrupt();
            d(thread);
        }
    }

    public synchronized void i(UsbDevice usbDevice, a.F f) {
        close();
        this.e = usbDevice;
        this.f = f;
        AbstractC0017k.a u = AbstractC0017k.u(usbDevice, f);
        this.h = u;
        if (u == null) {
            this.e = null;
            g("USB device has no bulk-in endpoint: " + AbstractC0017k.f(usbDevice), null);
            return;
        }
        UsbDeviceConnection openDevice = this.f42a.openDevice(usbDevice);
        this.g = openDevice;
        if (openDevice == null) {
            this.e = null;
            this.h = null;
            g("Unable to open USB device. Permission may be missing.", null);
            return;
        }
        if (!openDevice.claimInterface(this.h.f75a, true)) {
            g("Unable to claim USB interface " + this.h.f75a.getId(), null);
            close();
            return;
        }
        this.c = true;
        final int i = this.d + 1;
        this.d = i;
        final UsbDeviceConnection usbDeviceConnection = this.g;
        final AbstractC0017k.a aVar = this.h;
        Thread thread = new Thread(new Runnable() { // from class: a.E
            @Override // java.lang.Runnable
            public final void run() {
                K.this.e(i, usbDeviceConnection, aVar);
            }
        }, "usb-video-source");
        this.i = thread;
        thread.start();
        h("USB opened " + AbstractC0017k.f(usbDevice) + " " + this.f.c() + " " + AbstractC0017k.g(this.h));
    }

    public synchronized boolean isOpen() {
        boolean z;
        if (this.c) {
            z = this.g != null;
        }
        return z;
    }
}
