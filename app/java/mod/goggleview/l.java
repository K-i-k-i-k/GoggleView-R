package mod.goggleview;

import java.util.Arrays;
import kotlin.UByte;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* loaded from: classes3.dex */
abstract class l {

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    private static final class a {

        /* renamed from: a, reason: collision with root package name */
        private final byte[] f76a;
        private int b;

        a(byte[] bArr) {
            this.f76a = bArr;
        }

        boolean a() {
            return b(1) != 0;
        }

        int b(int i) {
            if (i < 0 || i > 31 || this.b + i > this.f76a.length * 8) {
                throw new IllegalArgumentException("Truncated SPS");
            }
            int i2 = 0;
            for (int i3 = 0; i3 < i; i3++) {
                int i4 = this.b;
                i2 = (i2 << 1) | ((this.f76a[i4 >>> 3] >>> (7 - (i4 & 7))) & 1);
                this.b = i4 + 1;
            }
            return i2;
        }

        int c() {
            int d = d();
            return (d & 1) == 0 ? -(d / 2) : (d + 1) / 2;
        }

        int d() {
            int i = 0;
            while (!a()) {
                i++;
                if (i > 30) {
                    throw new IllegalArgumentException("Invalid Exp-Golomb value");
                }
            }
            long b = ((1 << i) - 1) + (i == 0 ? 0L : b(i));
            if (b <= 2147483647L) {
                return (int) b;
            }
            throw new IllegalArgumentException("Exp-Golomb value too large");
        }

        void e(int i) {
            b(i);
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    static final class b {

        /* renamed from: a, reason: collision with root package name */
        private final int f77a;
        private final int b;

        b(int i, int i2) {
            this.f77a = i;
            this.b = i2;
        }

        int a() {
            return this.b;
        }

        int b() {
            return this.f77a;
        }
    }

    private static boolean a(int i) {
        return i == 44 || i == 83 || i == 86 || i == 100 || i == 110 || i == 118 || i == 122 || i == 128 || i == 244 || i == 134 || i == 135 || i == 138 || i == 139;
    }

    static b b(byte[] bArr) {
        boolean z;
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        if (bArr == null || bArr.length == 0) {
            return null;
        }
        try {
            int d = d(bArr);
            if (d < 0) {
                d = 0;
            }
            if (d >= bArr.length || (bArr[d] & 31) != 7) {
                return null;
            }
            a aVar = new a(e(bArr, d + 1));
            int b2 = aVar.b(8);
            aVar.e(8);
            aVar.e(8);
            aVar.d();
            if (a(b2)) {
                i = aVar.d();
                if (i >= 0 && i <= 3) {
                    z = i == 3 ? aVar.a() : false;
                    aVar.d();
                    aVar.d();
                    aVar.e(1);
                    if (aVar.a()) {
                        int i6 = i == 3 ? 12 : 8;
                        int i7 = 0;
                        while (i7 < i6) {
                            if (aVar.a()) {
                                c(aVar, i7 < 6 ? 16 : 64);
                            }
                            i7++;
                        }
                    }
                }
                return null;
            }
            z = false;
            i = 1;
            aVar.d();
            int d2 = aVar.d();
            int i8 = 2;
            if (d2 == 0) {
                aVar.d();
            } else if (d2 == 1) {
                aVar.e(1);
                aVar.c();
                aVar.c();
                int d3 = aVar.d();
                if (d3 > 256) {
                    return null;
                }
                for (int i9 = 0; i9 < d3; i9++) {
                    aVar.c();
                }
            } else if (d2 != 2) {
                return null;
            }
            aVar.d();
            aVar.e(1);
            int d4 = aVar.d();
            int d5 = aVar.d();
            boolean a2 = aVar.a();
            if (!a2) {
                aVar.e(1);
            }
            aVar.e(1);
            if (aVar.a()) {
                i3 = aVar.d();
                i4 = aVar.d();
                i5 = aVar.d();
                i2 = aVar.d();
            } else {
                i2 = 0;
                i3 = 0;
                i4 = 0;
                i5 = 0;
            }
            long j = (d4 + 1) * 16;
            int i10 = i2;
            long j2 = (d5 + 1) * (a2 ? 1L : 2L) * 16;
            int i11 = z ? 0 : i;
            if (i11 != 0) {
                int i12 = i11 == 3 ? 1 : 2;
                i8 = (i11 == 1 ? 2 : 1) * (a2 ? 1 : 2);
                r4 = i12;
            } else if (a2) {
                i8 = 1;
            }
            long j3 = j - ((i3 + i4) * r4);
            long j4 = j2 - ((i5 + i10) * i8);
            if (j3 <= 0 || j4 <= 0 || j3 > 16384 || j4 > 16384) {
                return null;
            }
            try {
                return new b((int) j3, (int) j4);
            } catch (IllegalArgumentException unused) {
                return null;
            }
        } catch (IllegalArgumentException unused2) {
            return null;
        }
    }

    private static void c(a aVar, int i) {
        int i2 = 8;
        int i3 = 8;
        for (int i4 = 0; i4 < i; i4++) {
            if (i2 != 0) {
                i2 = (aVar.c() + i3 + 256) & 255;
            }
            if (i2 != 0) {
                i3 = i2;
            }
        }
    }

    private static int d(byte[] bArr) {
        if (bArr.length >= 4 && bArr[0] == 0 && bArr[1] == 0 && bArr[2] == 0 && bArr[3] == 1) {
            return 4;
        }
        return (bArr.length >= 3 && bArr[0] == 0 && bArr[1] == 0 && bArr[2] == 1) ? 3 : -1;
    }

    private static byte[] e(byte[] bArr, int i) {
        if (i < 0 || i > bArr.length) {
            throw new IllegalArgumentException("Invalid SPS offset");
        }
        byte[] bArr2 = new byte[bArr.length - i];
        int i2 = 0;
        int i3 = 0;
        while (i < bArr.length) {
            byte b2 = bArr[i];
            int i4 = b2 & UByte.MAX_VALUE;
            if (i3 == 2 && i4 == 3) {
                i3 = 0;
            } else {
                int i5 = i2 + 1;
                bArr2[i2] = b2;
                i3 = i4 == 0 ? Math.min(i3 + 1, 2) : 0;
                i2 = i5;
            }
            i++;
        }
        return Arrays.copyOf(bArr2, i2);
    }
}
