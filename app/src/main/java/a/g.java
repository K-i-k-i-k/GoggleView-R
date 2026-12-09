package a;

import java.util.Objects;
import kotlin.UByte;
import org.webrtc.VideoFrameBufferType;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* loaded from: classes3.dex */
public final class g {
    private static final g i = new g(null, null, null, null, null, null, null, null);

    /* renamed from: a, reason: collision with root package name */
    private final Integer f10a;
    private final Integer b;
    private final Integer c;
    private final Integer d;
    private final Integer e;
    private final Integer f;
    private final Integer g;
    private final Integer h;

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    private enum a {
        FHD_16_9(10, 1920, 1080),
        K27_16_9(45, 2688, 1512),
        K4_16_9(16, 3840, 2160),
        FHD_4_3(98, 1440, 1080),
        K27_4_3(95, 2688, 2016),
        K4_4_3(103, 3840, 2880);


        /* renamed from: a, reason: collision with root package name */
        final int f11a;
        final int b;
        final int c;

        a(int i, int i2, int i3) {
            this.f11a = i;
            this.b = i2;
            this.c = i3;
        }

        static a b(Integer num) {
            if (num == null) {
                return null;
            }
            for (a aVar : values()) {
                if (aVar.f11a == num.intValue()) {
                    return aVar;
                }
            }
            return null;
        }
    }

    private g(Integer num, Integer num2, Integer num3, Integer num4, Integer num5, Integer num6, Integer num7, Integer num8) {
        this.f10a = num;
        this.b = num2;
        this.c = num3;
        this.d = num4;
        this.e = num5;
        this.f = num6;
        this.g = num7;
        this.h = num8;
    }

    private g a(g gVar) {
        return equals(gVar) ? this : gVar;
    }

    public static g b() {
        return i;
    }

    private static Integer c(byte[] bArr, int i2, int i3) {
        Integer num = null;
        for (int i4 = (i3 + i2) - 1; i4 >= i2; i4--) {
            int q = q(bArr, i4);
            if (q == 4) {
                return 4;
            }
            if (q == 0 || q == 1) {
                num = Integer.valueOf(q);
            }
        }
        return num;
    }

    private static Integer d(int i2) {
        if (i2 == 0 || i2 == 1 || i2 == 4) {
            return Integer.valueOf(i2);
        }
        return null;
    }

    private static Integer e(Integer num, Integer num2) {
        return num != null ? num : num2;
    }

    private static Integer f(int i2, int i3, Integer num) {
        return i2 > 0 ? Integer.valueOf(i2) : i3 > 0 ? Integer.valueOf(i3) : num;
    }

    private static Integer g(Integer num) {
        if (num == null) {
            return null;
        }
        int intValue = num.intValue();
        if (intValue == 3) {
            return 30;
        }
        if (intValue == 10) {
            return 100;
        }
        if (intValue == 5) {
            return 50;
        }
        if (intValue != 6) {
            return intValue != 7 ? null : 120;
        }
        return 60;
    }

    private static boolean h(byte[] bArr, int i2, int i3, int i4) {
        return bArr != null && i2 >= 0 && i3 >= i4 && i2 <= bArr.length && i2 + i3 <= bArr.length;
    }

    private boolean i() {
        return j(this.e);
    }

    private static boolean j(Integer num) {
        if (num != null) {
            return num.intValue() == 0 || num.intValue() == 1;
        }
        return false;
    }

    private static boolean k(int i2, int i3) {
        return (a.b(Integer.valueOf(i2)) == null || g(Integer.valueOf(i3)) == null) ? false : true;
    }

    private static Integer l(int i2) {
        switch (i2) {
            case 1:
                return 25;
            case 2:
                return 50;
            case 3:
                return 100;
            case 4:
                return 200;
            case VideoFrameBufferType.I010 /* 5 */:
                return 400;
            case VideoFrameBufferType.I210 /* 6 */:
                return 800;
            case 7:
                return 1600;
            case 8:
                return 3200;
            case 9:
                return 6400;
            case 10:
                return 12800;
            case 11:
                return 25600;
            default:
                return null;
        }
    }

    private static Integer n(int i2) {
        int r = r(i2);
        if (r > 0) {
            return Integer.valueOf(r);
        }
        return null;
    }

    private static int o(byte[] bArr, int i2) {
        return ((bArr[i2 + 1] & UByte.MAX_VALUE) << 8) | (bArr[i2] & UByte.MAX_VALUE);
    }

    private static long p(byte[] bArr, int i2) {
        return ((bArr[i2 + 3] & 255) << 24) | (bArr[i2] & 255) | ((bArr[i2 + 1] & 255) << 8) | ((bArr[i2 + 2] & 255) << 16);
    }

    private static int q(byte[] bArr, int i2) {
        return bArr[i2] & UByte.MAX_VALUE;
    }

    private static int r(int i2) {
        if ((32768 & i2) == 0) {
            return 0;
        }
        return i2 & 32767;
    }

    private static Integer t(byte[] bArr, int i2, int i3) {
        int i4 = i2 + i3;
        if (i3 >= 5 && q(bArr, i2) == 0 && q(bArr, i2 + 1) == 1) {
            return n(o(bArr, i2 + 2));
        }
        if (i3 >= 5 && q(bArr, i2) == 0 && q(bArr, i2 + 3) == 0 && q(bArr, i2 + 4) == 0) {
            return n(o(bArr, i2 + 1));
        }
        if (i3 >= 4 && q(bArr, i2) == 1) {
            return n(o(bArr, i2 + 1));
        }
        if (i3 >= 2) {
            return n(o(bArr, i4 - 2));
        }
        return null;
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x0047  */
    /* JADX WARN: Removed duplicated region for block: B:9:0x002a  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public g A(byte[] bArr, int i2, int i3) {
        Integer num;
        Integer num2;
        Integer num3;
        if (h(bArr, i2, i3, 2)) {
            if (i3 >= 3) {
                int q = q(bArr, i2 + 1);
                int q2 = q(bArr, i2 + 2);
                if (k(q, q2)) {
                    num = Integer.valueOf(q);
                    num2 = Integer.valueOf(q2);
                    if (num == null) {
                        int q3 = q(bArr, i2);
                        int q4 = q(bArr, i2 + 1);
                        if (k(q3, q4)) {
                            num = Integer.valueOf(q3);
                            num2 = Integer.valueOf(q4);
                        }
                    }
                    num3 = num;
                    Integer num4 = num2;
                    if (num3 != null) {
                        return a(new g(this.f10a, this.b, num3, num4, this.e, this.f, this.g, this.h));
                    }
                }
            }
            num = null;
            num2 = null;
            if (num == null) {
            }
            num3 = num;
            Integer num42 = num2;
            if (num3 != null) {
            }
        }
        return this;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof g)) {
            return false;
        }
        g gVar = (g) obj;
        return Objects.equals(this.f10a, gVar.f10a) && Objects.equals(this.b, gVar.b) && Objects.equals(this.c, gVar.c) && Objects.equals(this.d, gVar.d) && Objects.equals(this.e, gVar.e) && Objects.equals(this.f, gVar.f) && Objects.equals(this.g, gVar.g) && Objects.equals(this.h, gVar.h);
    }

    public int hashCode() {
        return Objects.hash(this.f10a, this.b, this.c, this.d, this.e, this.f, this.g, this.h);
    }

    public String m() {
        Integer num = this.f;
        if (num == null || num.intValue() != 0) {
            Integer num2 = this.g;
            if (num2 == null || num2.intValue() <= 0) {
                return "ISO: --";
            }
            return "ISO: " + this.g;
        }
        Integer num3 = this.g;
        if (num3 == null || num3.intValue() <= 0) {
            return "ISO: Auto";
        }
        return "ISO: Auto (" + this.g + ")";
    }

    public String s() {
        a b = a.b(this.c);
        Integer g = g(this.d);
        if (b == null) {
            return "Resolution: --";
        }
        String str = b.b + "x" + b.c;
        if (g != null) {
            str = str + " " + g + "fps";
        }
        return "Resolution: " + str;
    }

    public String u() {
        if (!i()) {
            Integer num = this.h;
            if (num == null || num.intValue() <= 0) {
                return "Shutter: --";
            }
            return "Shutter: 1/" + this.h;
        }
        Integer num2 = this.h;
        if (num2 == null || num2.intValue() <= 0) {
            return "Shutter: Auto";
        }
        return "Shutter: Auto (1/" + this.h + ")";
    }

    public g v(byte[] bArr, int i2, int i3) {
        if (!h(bArr, i2, i3, 91)) {
            return this;
        }
        Integer f = f(q(bArr, i2 + 40), r(o(bArr, i2 + 2)), this.h);
        int q = q(bArr, i2 + 5);
        int o = o(bArr, i2 + 43);
        if (o <= 0 || o >= Integer.MAX_VALUE) {
            o = e(l(q), this.g).intValue();
        }
        Integer valueOf = Integer.valueOf(o);
        int q2 = q(bArr, i2 + 13);
        int i4 = i2 + 14;
        int q3 = q(bArr, i4);
        if (!k(q2, q3)) {
            q2 = q(bArr, i4);
            q3 = q(bArr, i2 + 15);
        }
        Integer num = this.c;
        Integer num2 = this.d;
        if (k(q2, q3)) {
            num = Integer.valueOf(q2);
            num2 = Integer.valueOf(q3);
        }
        Integer num3 = num;
        Integer num4 = num2;
        Integer d = d(q(bArr, i2 + 20));
        Integer num5 = this.e;
        return a(new g(this.f10a, this.b, num3, num4, num5 == null ? d : num5, Integer.valueOf(q), valueOf, f));
    }

    public g w(byte[] bArr, int i2, int i3) {
        return !h(bArr, i2, i3, 37) ? this : a(new g(Integer.valueOf((int) ((p(bArr, i2) & 192) >> 6)), Integer.valueOf(q(bArr, i2 + 4)), this.c, this.d, this.e, this.f, this.g, this.h));
    }

    public g x(byte[] bArr, int i2, int i3) {
        Integer c;
        return (h(bArr, i2, i3, 1) && (c = c(bArr, i2, i3)) != null) ? a(new g(this.f10a, this.b, this.c, this.d, c, this.f, this.g, this.h)) : this;
    }

    public g y(byte[] bArr, int i2, int i3) {
        if (!h(bArr, i2, i3, 1)) {
            return this;
        }
        int q = q(bArr, (i2 + i3) - 1);
        return a(new g(this.f10a, this.b, this.c, this.d, this.e, Integer.valueOf(q), e(l(q), this.g), this.h));
    }

    public g z(byte[] bArr, int i2, int i3) {
        if (!h(bArr, i2, i3, 1)) {
            return this;
        }
        return a(new g(this.f10a, this.b, this.c, this.d, this.e, this.f, this.g, e(t(bArr, i2, i3), this.h)));
    }
}
