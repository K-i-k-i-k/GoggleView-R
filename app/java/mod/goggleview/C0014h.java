package mod.goggleview;

import java.util.Arrays;
import java.util.Locale;
import kotlin.UByte;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: mod.goggleview.h, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
public final class C0014h {

    /* renamed from: a, reason: collision with root package name */
    private byte[] f72a = new byte[0];
    private a.g b = a.g.b();
    private String c;
    private long d;
    private long e;
    private long f;
    private long g;
    private long h;
    private long i;
    private long j;
    private long k;
    private long l;
    private long m;
    private double n;

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.h$a */
    public interface a {
        void a(String str);

        void b(a.g gVar);

        void c(String str);

        void d(long j, double d, long j2);

        void e(byte[] bArr, int i, int i2);
    }

    private static int b(byte[] bArr, int i, int i2) {
        int i3 = 13970;
        for (int i4 = 0; i4 < i2; i4++) {
            i3 ^= bArr[i + i4] & UByte.MAX_VALUE;
            for (int i5 = 0; i5 < 8; i5++) {
                int i6 = i3 & 1;
                i3 >>>= 1;
                if (i6 != 0) {
                    i3 ^= 33800;
                }
            }
        }
        return 65535 & i3;
    }

    private static int c(byte[] bArr, int i, int i2) {
        int i3 = 119;
        for (int i4 = 0; i4 < i2; i4++) {
            i3 ^= bArr[i + i4] & UByte.MAX_VALUE;
            for (int i5 = 0; i5 < 8; i5++) {
                int i6 = i3 & 1;
                i3 >>>= 1;
                if (i6 != 0) {
                    i3 ^= 140;
                }
            }
        }
        return i3 & 255;
    }

    private static int d(byte[] bArr, int i, int i2) {
        int m;
        for (int max = Math.max(0, i); max <= i2 - 13; max++) {
            if ((bArr[max] & UByte.MAX_VALUE) == 85 && (m = m(bArr, max, i2)) >= 13 && max + m <= i2 && f(bArr, max, m)) {
                return max;
            }
        }
        return -1;
    }

    private static int e(byte[] bArr, int i, int i2) {
        for (int max = Math.max(0, i); max <= i2 - 4; max++) {
            if ((bArr[max] & UByte.MAX_VALUE) == 85 && (bArr[max + 1] & UByte.MAX_VALUE) == 204 && (bArr[max + 3] & UByte.MAX_VALUE) == 87) {
                return max;
            }
        }
        return -1;
    }

    private static boolean f(byte[] bArr, int i, int i2) {
        if ((bArr[i + 3] & UByte.MAX_VALUE) != c(bArr, i, 3)) {
            return false;
        }
        int i3 = i + i2;
        return (((bArr[i3 - 1] & UByte.MAX_VALUE) << 8) | (bArr[i3 + (-2)] & UByte.MAX_VALUE)) == b(bArr, i, i2 + (-2));
    }

    private void g(byte[] bArr, int i, int i2) {
        this.f72a = Arrays.copyOfRange(bArr, Math.max(i, i2 - 7), i2);
    }

    private void h(a aVar, long j) {
        if (j - this.k < 2000) {
            return;
        }
        this.k = j;
        long j2 = j(j);
        r(aVar, j, j2);
        aVar.a(p(j2));
    }

    private static long i() {
        return System.nanoTime() / 1000000;
    }

    private long j(long j) {
        long j2 = this.j;
        return j2 == 0 ? Math.max(0L, j - this.i) : Math.max(0L, j - j2);
    }

    private void k(byte[] bArr, int i, int i2, a aVar) {
        int d;
        q(AbstractC0015i.a(bArr, i, i2), aVar);
        int i3 = i2 + i;
        while (i <= i3 - 13 && (d = d(bArr, i, i3)) >= 0) {
            int m = m(bArr, d, i3);
            if (m < 13) {
                i = d + 1;
            } else {
                int i4 = d + m;
                if (i4 > i3) {
                    return;
                }
                l(bArr, d, m, aVar);
                i = i4;
            }
        }
    }

    private void l(byte[] bArr, int i, int i2, a aVar) {
        DumlProbe.feed(Arrays.copyOfRange(bArr, i, i + i2), i2);
        int i3 = bArr[i + 9] & UByte.MAX_VALUE;
        int i4 = bArr[i + 10] & UByte.MAX_VALUE;
        if (i3 != 2) {
            return;
        }
        int i5 = i + 11;
        int i6 = i2 - 13;
        q(AbstractC0015i.a(bArr, i5, i6), aVar);
        a.g gVar = this.b;
        if (i4 == 25) {
            gVar = gVar.A(bArr, i5, i6);
        } else if (i4 == 31) {
            gVar = gVar.x(bArr, i5, i6);
        } else if (i4 == 41) {
            gVar = gVar.z(bArr, i5, i6);
        } else if (i4 == 43) {
            gVar = gVar.y(bArr, i5, i6);
        } else if (i4 == 128) {
            gVar = gVar.w(bArr, i5, i6);
        } else if (i4 == 129) {
            gVar = gVar.v(bArr, i5, i6);
        }
        if (gVar != this.b) {
            this.b = gVar;
            aVar.b(gVar);
        }
    }

    private static int m(byte[] bArr, int i, int i2) {
        int i3;
        if (i < 0 || (i3 = i + 2) >= i2) {
            return -1;
        }
        return ((bArr[i3] & 3) << 8) | (bArr[i + 1] & UByte.MAX_VALUE);
    }

    private static int n(byte[] bArr, int i) {
        return ((bArr[i + 3] & UByte.MAX_VALUE) << 24) | (bArr[i] & UByte.MAX_VALUE) | ((bArr[i + 1] & UByte.MAX_VALUE) << 8) | ((bArr[i + 2] & UByte.MAX_VALUE) << 16);
    }

    private String p(long j) {
        if (this.e == 0 || j >= 1500) {
            return "Waiting for liveview 0x4A frames control=" + this.d + " frames=" + this.e + " noVideoMs=" + j;
        }
        return "Liveview frames=" + this.e + " videoBytes=" + this.f + " bitrateMbps=" + String.format(Locale.US, "%.1f", Double.valueOf(this.n)) + " control=" + this.d + " malformed=" + this.g + " skipped=" + this.h + " noVideoMs=" + j;
    }

    private void q(String str, a aVar) {
        if (str == null || str.equals(this.c)) {
            return;
        }
        this.c = str;
        aVar.c(str);
    }

    private void r(a aVar, long j, long j2) {
        if (this.e == 0) {
            return;
        }
        if (this.l > 0) {
            this.n = ((Math.max(0L, this.f - this.m) * 8.0d) / Math.max(1L, j - r2)) / 1000.0d;
        }
        this.l = j;
        long j3 = this.f;
        this.m = j3;
        aVar.d(j3, this.n, j2);
    }

    public synchronized void a(byte[] bArr, int i, a aVar) {
        if (bArr == null || i <= 0 || aVar == null) {
            return;
        }
        try {
            int min = Math.min(i, bArr.length);
            if (min <= 0) {
                return;
            }
            long i2 = i();
            if (this.i == 0) {
                this.i = i2;
                this.k = i2;
            }
            byte[] bArr2 = this.f72a;
            if (bArr2.length > 0) {
                int length = bArr2.length + min;
                byte[] bArr3 = new byte[length];
                System.arraycopy(bArr2, 0, bArr3, 0, bArr2.length);
                System.arraycopy(bArr, 0, bArr3, this.f72a.length, min);
                min = length;
                bArr = bArr3;
            }
            int i3 = 0;
            while (i3 < min) {
                int e = e(bArr, i3, min);
                if (e < 0) {
                    g(bArr, i3, min);
                    this.h += Math.max(0, (min - i3) - this.f72a.length);
                    h(aVar, i2);
                    return;
                }
                if (e > i3) {
                    this.h += e - i3;
                }
                int i4 = e + 8;
                if (i4 > min) {
                    this.f72a = Arrays.copyOfRange(bArr, e, min);
                    h(aVar, i2);
                    return;
                }
                int n = n(bArr, e + 4);
                if (n >= 0 && n <= 8388608) {
                    int i5 = i4 + n;
                    if (i5 > min) {
                        this.f72a = Arrays.copyOfRange(bArr, e, min);
                        h(aVar, i2);
                        return;
                    }
                    int i6 = bArr[e + 2] & UByte.MAX_VALUE;
                    if (i6 == 74 && n > 0) {
                        this.e++;
                        this.f += n;
                        this.j = i2;
                        aVar.e(bArr, i4, n);
                    } else if (i6 == 73) {
                        this.d++;
                        k(bArr, i4, n, aVar);
                    } else {
                        this.g++;
                    }
                    i3 = i5;
                }
                this.g++;
                i3 = e + 1;
            }
            this.f72a = new byte[0];
            h(aVar, i2);
        } catch (Throwable th) {
            throw th;
        }
    }

    public synchronized void o() {
        this.f72a = new byte[0];
        this.b = a.g.b();
        this.c = null;
        this.d = 0L;
        this.e = 0L;
        this.f = 0L;
        this.g = 0L;
        this.h = 0L;
        this.i = 0L;
        this.j = 0L;
        this.k = 0L;
        this.l = 0L;
        this.m = 0L;
        this.n = 0.0d;
    }
}
