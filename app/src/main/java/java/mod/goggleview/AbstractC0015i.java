package mod.goggleview;

import java.util.Locale;
import kotlin.UByte;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: mod.goggleview.i, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
abstract class AbstractC0015i {

    /* renamed from: a, reason: collision with root package name */
    private static final String[][] f73a = {new String[]{"DJI Goggles 3", "ZV902", "GOGGLES 3", "GOGGLES3"}, new String[]{"DJI Goggles Integra", "ZV901", "INTEGRA"}, new String[]{"DJI Goggles 2", "ZV900", "GOGGLES 2", "GOGGLES2"}, new String[]{"DJI Goggles N3", "ZV300", "GOGGLES N3", "GOGGLESN3"}, new String[]{"DJI FPV Goggles V2", "GP150", "FPV GOGGLES V2", "GOGGLES V2"}, new String[]{"DJI FPV Goggles V1", "GL150", "FPV GOGGLES V1", "GOGGLES V1"}, new String[]{"DJI Goggles FPV Racer", "GL170", "FPV RACER"}, new String[]{"DJI Goggles Racing Edition", "GL811", "RACING EDITION"}};

    static String a(byte[] bArr, int i, int i2) {
        if (bArr != null && i2 > 0) {
            int max = Math.max(0, i);
            int min = Math.min(bArr.length, i2 + max);
            while (max < min) {
                for (String[] strArr : f73a) {
                    for (int i3 = 1; i3 < strArr.length; i3++) {
                        if (d(bArr, max, min, strArr[i3])) {
                            return strArr[0];
                        }
                    }
                }
                max++;
            }
        }
        return null;
    }

    static String b(String str) {
        if (str != null && !str.isEmpty()) {
            String upperCase = str.toUpperCase(Locale.US);
            for (String[] strArr : f73a) {
                for (int i = 1; i < strArr.length; i++) {
                    if (upperCase.contains(strArr[i])) {
                        return strArr[0];
                    }
                }
            }
        }
        return null;
    }

    private static boolean c(String str) {
        return (str == null || str.isEmpty() || "DJI Goggles".equals(str)) ? false : true;
    }

    private static boolean d(byte[] bArr, int i, int i2, String str) {
        int length = str.length();
        if (i + length > i2) {
            return false;
        }
        for (int i3 = 0; i3 < length; i3++) {
            int i4 = bArr[i + i3] & UByte.MAX_VALUE;
            char charAt = str.charAt(i3);
            if (i4 != charAt) {
                if (i4 >= 97 && i4 <= 122) {
                    i4 -= 32;
                }
                if (charAt >= 'a' && charAt <= 'z') {
                    charAt = (char) (charAt - ' ');
                }
                if (i4 != charAt) {
                    return false;
                }
            }
        }
        return true;
    }

    static String e(String str, String str2) {
        if (!c(str2)) {
            if (c(str)) {
                return str;
            }
            if (str != null && !str.isEmpty()) {
                return str;
            }
        }
        return str2;
    }
}
