package a;

import kotlin.UByte;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: a.e, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
public final class C0005e {

    /* renamed from: a, reason: collision with root package name */
    private int f8a = 1;

    private byte[] d(int i, int i2, byte[] bArr, int i3) {
        if (bArr == null) {
            bArr = new byte[0];
        }
        int length = bArr.length + 13;
        if (length > 1023) {
            throw new IllegalArgumentException("DUML length too large: " + length);
        }
        int i4 = this.f8a;
        this.f8a = i4 + 1;
        byte[] bArr2 = new byte[length];
        bArr2[0] = 85;
        bArr2[1] = (byte) (length & 255);
        bArr2[2] = (byte) (((length >>> 8) & 3) | 4);
        bArr2[3] = (byte) f(bArr2, 0, 3);
        bArr2[4] = 2;
        bArr2[5] = (byte) (i3 & 255);
        bArr2[6] = (byte) (((65535 & i4) >>> 8) & 255);
        bArr2[7] = (byte) (i4 & 255);
        bArr2[8] = 64;
        bArr2[9] = (byte) (i & 255);
        bArr2[10] = (byte) (i2 & 255);
        if (bArr.length > 0) {
            System.arraycopy(bArr, 0, bArr2, 11, bArr.length);
        }
        int length2 = bArr.length;
        int i5 = length2 + 11;
        int e = e(bArr2, 0, i5);
        bArr2[i5] = (byte) (e & 255);
        bArr2[length2 + 12] = (byte) ((e >>> 8) & 255);
        return bArr2;
    }

    private static int e(byte[] bArr, int i, int i2) {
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

    private static int f(byte[] bArr, int i, int i2) {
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

    private static byte[] g(byte[] bArr) {
        byte[] bArr2 = new byte[bArr.length + 8];
        bArr2[0] = 85;
        bArr2[1] = -52;
        bArr2[2] = 73;
        bArr2[3] = 87;
        bArr2[4] = (byte) (bArr.length & 255);
        bArr2[5] = (byte) ((bArr.length >>> 8) & 255);
        bArr2[6] = 0;
        bArr2[7] = 0;
        System.arraycopy(bArr, 0, bArr2, 8, bArr.length);
        return bArr2;
    }

    public synchronized byte[] a(int i, byte[] bArr) {
        return b(2, i, bArr);
    }

    public synchronized byte[] b(int i, int i2, byte[] bArr) {
        return c(i, i2, bArr, 1);
    }

    public synchronized byte[] c(int i, int i2, byte[] bArr, int i3) {
        return g(d(i, i2, bArr, i3));
    }
}
