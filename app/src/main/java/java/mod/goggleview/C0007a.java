package mod.goggleview;

import java.util.ArrayList;
import java.util.Arrays;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: mod.goggleview.a, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
public final class C0007a {

    /* renamed from: a, reason: collision with root package name */
    private byte[] f59a = new byte[65536];
    private int b;
    private int c;
    private long d;

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.a$a, reason: collision with other inner class name */
    public interface InterfaceC0000a {
        void a(byte[] bArr);
    }

    private void b(int i) {
        if (i <= 0) {
            return;
        }
        int i2 = this.b - i;
        if (i2 > 0) {
            byte[] bArr = this.f59a;
            System.arraycopy(bArr, i, bArr, 0, i2);
        }
        this.b = Math.max(0, i2);
    }

    private void c(int i) {
        byte[] bArr = this.f59a;
        if (i <= bArr.length) {
            return;
        }
        int length = bArr.length;
        while (length < i && length < 4194304) {
            length = Math.min(4194304, length * 2);
        }
        this.f59a = Arrays.copyOf(this.f59a, Math.max(i, length));
    }

    private static int d(byte[] bArr, int i, int i2) {
        byte b;
        for (int max = Math.max(0, i); max <= i2 - 3; max++) {
            if (bArr[max] == 0 && bArr[max + 1] == 0 && ((b = bArr[max + 2]) == 1 || (max <= i2 - 4 && b == 0 && bArr[max + 3] == 1))) {
                return max;
            }
        }
        return -1;
    }

    private void e() {
        int min = Math.min(this.b, 3);
        if (min > 0) {
            byte[] bArr = this.f59a;
            System.arraycopy(bArr, this.b - min, bArr, 0, min);
        }
        this.b = min;
        this.c = 0;
    }

    private static int g(byte[] bArr, int i, int i2) {
        return (i <= i2 - 4 && bArr[i] == 0 && bArr[i + 1] == 0 && bArr[i + 2] == 0 && bArr[i + 3] == 1) ? 4 : 3;
    }

    public void a(byte[] bArr, int i, int i2, InterfaceC0000a interfaceC0000a) {
        if (bArr == null || i2 <= 0 || interfaceC0000a == null) {
            return;
        }
        int i3 = 0;
        int max = Math.max(0, i);
        int min = Math.min(i2, bArr.length - max);
        if (min <= 0) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        synchronized (this) {
            try {
                long j = this.d;
                c(this.b + min);
                System.arraycopy(bArr, max, this.f59a, this.b, min);
                int i4 = this.b + min;
                this.b = i4;
                int d = d(this.f59a, 0, i4);
                if (d < 0) {
                    e();
                    return;
                }
                if (d > 0) {
                    b(d);
                    this.c = 0;
                }
                while (true) {
                    int i5 = this.b;
                    if (i5 <= 0) {
                        break;
                    }
                    int g = g(this.f59a, 0, i5);
                    int d2 = d(this.f59a, Math.max(g, this.c), this.b);
                    if (d2 < 0) {
                        this.c = Math.max(g, this.b - 3);
                        break;
                    } else {
                        arrayList.add(Arrays.copyOfRange(this.f59a, 0, d2));
                        b(d2);
                        this.c = 0;
                    }
                }
                if (this.b > 4194304) {
                    e();
                }
                int size = arrayList.size();
                while (i3 < size) {
                    Object obj = arrayList.get(i3);
                    i3++;
                    byte[] bArr2 = (byte[]) obj;
                    if (j != this.d) {
                        return;
                    } else {
                        interfaceC0000a.a(bArr2);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public synchronized void f() {
        this.d++;
        this.b = 0;
        this.c = 0;
    }
}
