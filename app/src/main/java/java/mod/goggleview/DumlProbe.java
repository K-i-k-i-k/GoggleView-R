package mod.goggleview;

import android.util.Log;
import java.util.HashMap;
import java.util.Map;
import kotlin.UByte;

/* loaded from: classes3.dex */
public final class DumlProbe {
    private static long bytes;
    private static int cand;
    private static int chunks;
    private static int crc16Ok;
    private static int crc8Ok;
    private static long lastLog;
    private static int posCount;
    private static double lat = Double.NaN;
    private static double lon = Double.NaN;
    private static final HashMap<Integer, Integer> seen = new HashMap<>();
    private static String hexHead = "";

    public static void clear() {
        posCount = 0;
        lat = Double.NaN;
        lon = Double.NaN;
    }

    public static String snapshot() {
        int i = posCount;
        if (i <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(lat);
        sb.append(',');
        sb.append(lon);
        sb.append(',');
        sb.append(i);
        return sb.toString();
    }

    private DumlProbe() {
    }

    public static int crc8(byte[] bArr, int i, int i2) {
        int i3 = 119;
        for (int i4 = 0; i4 < i2; i4++) {
            i3 ^= bArr[i + i4] & UByte.MAX_VALUE;
            for (int i5 = 0; i5 < 8; i5++) {
                i3 = (i3 & 1) != 0 ? (i3 >>> 1) ^ 140 : i3 >>> 1;
            }
        }
        return i3 & 255;
    }

    public static int crc16(byte[] bArr, int i, int i2) {
        int i3 = 13970;
        for (int i4 = 0; i4 < i2; i4++) {
            i3 ^= bArr[i + i4] & UByte.MAX_VALUE;
            for (int i5 = 0; i5 < 8; i5++) {
                i3 = (i3 & 1) != 0 ? (i3 >>> 1) ^ 33800 : i3 >>> 1;
            }
        }
        return i3 & 65535;
    }

    private static String hex(byte[] bArr, int i) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < i; i2++) {
            int i3 = bArr[i2] & UByte.MAX_VALUE;
            if (i3 < 16) {
                sb.append('0');
            }
            sb.append(Integer.toHexString(i3));
            sb.append(' ');
        }
        return sb.toString();
    }

    private static double dbl(byte[] bArr, int i) {
        long j = 0;
        for (int i2 = 7; i2 >= 0; i2--) {
            j = (j << 8) | (bArr[i + i2] & UByte.MAX_VALUE);
        }
        return Double.longBitsToDouble(j);
    }

    public static synchronized String feed(byte[] bArr, int i) {
        String str;
        int i2;
        synchronized (DumlProbe.class) {
            try {
                chunks++;
                bytes += i;
                if (chunks <= 2 && i >= 32) {
                    hexHead += "c" + chunks + "[" + hex(bArr, 32) + "] ";
                }
                int i3 = 0;
                while (i3 + 13 <= i) {
                    if (bArr[i3] != 85) {
                        i2 = i3;
                    } else {
                        int i4 = bArr[i3 + 2] & 255;
                        int i5 = (bArr[i3 + 1] & 255) | ((i4 & 3) << 8);
                        if ((i4 & 252) != 4 || i5 < 13 || i5 > 1023) {
                            i2 = i3;
                        } else if (i3 + i5 > i) {
                            i2 = i3;
                        } else {
                            cand++;
                            if (crc8(bArr, i3, 3) != (bArr[i3 + 3] & UByte.MAX_VALUE)) {
                                i2 = i3;
                            } else {
                                crc8Ok++;
                                int i6 = (bArr[i3 + 10] & UByte.MAX_VALUE) | ((bArr[i3 + 9] & UByte.MAX_VALUE) << 8);
                                Integer num = seen.get(Integer.valueOf(i6));
                                seen.put(Integer.valueOf(i6), Integer.valueOf(num == null ? 1 : num.intValue() + 1));
                                if (crc16(bArr, i3, i5 - 2) == ((bArr[(i3 + i5) - 2] & UByte.MAX_VALUE) | ((bArr[(i3 + i5) - 1] & UByte.MAX_VALUE) << 8))) {
                                    crc16Ok++;
                                }
                                if (i6 == 835 && i5 >= 29) {
                                    double degrees = Math.toDegrees(dbl(bArr, i3 + 11));
                                    double degrees2 = Math.toDegrees(dbl(bArr, i3 + 19));
                                    if (Math.abs(degrees2) <= 90.0d && Math.abs(degrees) <= 180.0d && (degrees2 != 0.0d || degrees != 0.0d)) {
                                        lat = degrees2;
                                        lon = degrees;
                                        posCount++;
                                    }
                                }
                                i2 = (i5 - 1) + i3;
                            }
                        }
                    }
                    i3 = i2 + 1;
                }
                long currentTimeMillis = System.currentTimeMillis();
                if (currentTimeMillis - lastLog < 3000) {
                    str = null;
                } else {
                    lastLog = currentTimeMillis;
                    StringBuilder append = new StringBuilder("DUML probe: bytes=").append(bytes).append(" chunks=").append(chunks).append(" cand=").append(cand).append(" crc8=").append(crc8Ok).append(" crc16=").append(crc16Ok);
                    int i7 = 0;
                    for (Map.Entry<Integer, Integer> entry : seen.entrySet()) {
                        int i8 = i7 + 1;
                        if (i7 >= 12) {
                            break;
                        }
                        int intValue = entry.getKey().intValue();
                        append.append(" | ").append(Integer.toHexString(intValue >> 8)).append('/').append(Integer.toHexString(intValue & 255)).append('x').append(entry.getValue());
                        i7 = i8;
                    }
                    if (posCount > 0) {
                        append.append(" | POS ").append(lat).append(',').append(lon).append(" n=").append(posCount);
                    }
                    if (hexHead.length() > 0) {
                        append.append(" | head ").append(hexHead);
                        hexHead = "";
                    }
                    str = append.toString();
                    Log.i("GVduml", str);
                    GvMap.file(str);
                }
            } catch (Throwable th) {
                str = null;
            }
        }
        return str;
    }
}
