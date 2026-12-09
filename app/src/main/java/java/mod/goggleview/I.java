package mod.goggleview;

import android.content.Context;
import android.hardware.usb.UsbAccessory;
import android.hardware.usb.UsbManager;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import mod.goggleview.I;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* loaded from: classes3.dex */
public final class I implements AutoCloseable {

    /* renamed from: a, reason: collision with root package name */
    private final UsbManager f40a;
    private final a b;
    private volatile boolean c;
    private volatile int d;
    private UsbAccessory e;
    private ParcelFileDescriptor f;
    private FileInputStream g;
    private FileOutputStream h;
    private Thread i;

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    public interface a {
        void a(String str);

        void b(byte[] bArr, int i);

        void c(String str, Throwable th);
    }

    public I(Context context, a aVar) {
        this.f40a = (UsbManager) context.getSystemService("usb");
        this.b = aVar;
    }

    private static void b(AutoCloseable autoCloseable) {
        if (autoCloseable == null) {
            return;
        }
        try {
            a.A.a(autoCloseable);
        } catch (Exception unused) {
        }
    }

    private boolean d(int i, FileInputStream fileInputStream) {
        boolean z = false;
        if (!this.c || i != this.d) {
            return false;
        }
        synchronized (this) {
            try {
                if (this.c && i == this.d && this.g == fileInputStream) {
                    z = true;
                }
            } finally {
            }
        }
        return z;
    }

    private static void e(Thread thread) {
        if (thread == Thread.currentThread()) {
            return;
        }
        try {
            thread.join(1500L);
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean g(int i, FileInputStream fileInputStream) {
        if (i != this.d) {
            return false;
        }
        synchronized (this) {
            try {
                if (i == this.d && this.g == fileInputStream) {
                    this.c = false;
                    return true;
                }
                return false;
            } finally {
            }
        }
    }

    private void h(String str, Throwable th) {
        a aVar = this.b;
        if (aVar != null) {
            aVar.c(str, th);
        }
    }

    private void i(String str) {
        a aVar = this.b;
        if (aVar != null) {
            aVar.a(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: k, reason: merged with bridge method [inline-methods] */
    public void f(int i, FileInputStream fileInputStream) {
        byte[] bArr = new byte[65536];
        long elapsedRealtime = SystemClock.elapsedRealtime();
        long j = 0;
        while (this.c && i == this.d) {
            try {
                int read = fileInputStream.read(bArr);
                if (!d(i, fileInputStream)) {
                    return;
                }
                if (read > 0) {
                    j += read;
                    GvGogWifi.rx(bArr, read);
                    a aVar = this.b;
                    if (aVar != null) {
                        aVar.b(bArr, read);
                    }
                    if (!d(i, fileInputStream)) {
                        return;
                    }
                } else if (read < 0) {
                    if (g(i, fileInputStream)) {
                        h("USB accessory stream ended", null);
                        return;
                    }
                    return;
                }
                long elapsedRealtime2 = SystemClock.elapsedRealtime();
                if (elapsedRealtime2 - elapsedRealtime > 2000) {
                    if (!d(i, fileInputStream)) {
                        return;
                    }
                    i("USB accessory receiving " + j + " bytes");
                    elapsedRealtime = elapsedRealtime2;
                }
            } catch (IOException e) {
                if (g(i, fileInputStream)) {
                    h("USB accessory read failed", e);
                    return;
                }
                return;
            }
        }
    }

    public synchronized UsbAccessory c() {
        return this.e;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        Thread thread;
        FileInputStream fileInputStream;
        FileOutputStream fileOutputStream;
        ParcelFileDescriptor parcelFileDescriptor;
        synchronized (this) {
            this.c = false;
            this.d++;
            thread = this.i;
            fileInputStream = this.g;
            fileOutputStream = this.h;
            parcelFileDescriptor = this.f;
            this.i = null;
            this.g = null;
            this.h = null;
            this.f = null;
            this.e = null;
        }
        b(fileInputStream);
        b(fileOutputStream);
        b(parcelFileDescriptor);
        if (thread != null) {
            thread.interrupt();
            e(thread);
        }
    }

    public synchronized boolean isOpen() {
        boolean z;
        if (this.c) {
            z = this.h != null;
        }
        return z;
    }

    public synchronized void j(UsbAccessory usbAccessory) {
        close();
        this.e = usbAccessory;
        try {
            ParcelFileDescriptor openAccessory = this.f40a.openAccessory(usbAccessory);
            this.f = openAccessory;
            if (openAccessory == null) {
                this.e = null;
                h("Unable to open USB accessory. Permission may be missing.", null);
                return;
            }
            this.g = new FileInputStream(this.f.getFileDescriptor());
            this.h = new FileOutputStream(this.f.getFileDescriptor());
            this.c = true;
            final int i = this.d + 1;
            this.d = i;
            final FileInputStream fileInputStream = this.g;
            Thread thread = new Thread(new Runnable() { // from class: a.C
                @Override // java.lang.Runnable
                public final void run() {
                    I.this.f(i, fileInputStream);
                }
            }, "usb-accessory-video-source");
            this.i = thread;
            thread.start();
            i("USB accessory opened " + AbstractC0017k.e(usbAccessory));
        } catch (IllegalArgumentException | SecurityException e) {
            this.e = null;
            h("USB accessory is no longer available.", e);
        }
    }

    public boolean l(byte[] bArr, boolean z) {
        synchronized (this) {
            FileOutputStream fileOutputStream = this.h;
            if (this.c && bArr != null && bArr.length != 0 && fileOutputStream != null) {
                int i = this.d;
                boolean z2 = true;
                try {
                    fileOutputStream.write(bArr);
                    synchronized (this) {
                        try {
                            boolean z3 = this.c && this.d == i && this.h == fileOutputStream;
                            if (!z || !z3) {
                                return z3;
                            }
                            i("USB accessory wrote " + bArr.length + " bytes");
                            return z3;
                        } finally {
                        }
                    }
                } catch (IOException | RuntimeException e) {
                    synchronized (this) {
                        try {
                            if (this.d == i && fileOutputStream == this.h) {
                                this.c = false;
                            } else {
                                z2 = false;
                            }
                            if (z2) {
                                h("USB accessory write failed", e);
                            }
                            return false;
                        } finally {
                        }
                    }
                }
            }
            return false;
        }
    }
}
