package mod.goggleview;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.PixelCopy;
import android.view.SurfaceView;
import java.io.InputStream;
import java.lang.reflect.Field;
import kotlin.UByte;

/* loaded from: classes3.dex */
public final class GvScene {
    private static int banCnt;
    private static Bitmap bmp;
    private static volatile boolean busy;
    private static Field fld;
    private static int lastErr;
    public static volatile long lastLive;
    private static int liveCnt;
    private static int[] pix;
    public static volatile boolean recOk;
    private static byte[] ref;
    public static volatile boolean sawLive;
    public static volatile boolean standby;
    private static boolean wasLive;

    class L implements PixelCopy.OnPixelCopyFinishedListener {
        L() {
        }

        @Override // android.view.PixelCopy.OnPixelCopyFinishedListener
        public void onPixelCopyFinished(int i) {
            GvScene.onCopy(i);
        }
    }

    private GvScene() {
    }

    private static boolean banner(int[] iArr) {
        int i = 0;
        for (int i2 = 1900; i2 < 1915; i2++) {
            int i3 = iArr[i2];
            int i4 = (i3 >> 16) & 255;
            int i5 = (i3 >> 8) & 255;
            int i6 = i3 & 255;
            if (i4 > 140 && i4 - i5 > 70 && i4 - i6 > 60) {
                i++;
            }
        }
        if (i < 11) {
            banCnt = 0;
            return false;
        }
        if (wasLive) {
            int i7 = banCnt + 1;
            banCnt = i7;
            if (i7 < 2) {
                return false;
            }
        }
        GvMap.log("RBL no-signal banner detected");
        return true;
    }

    private static double corr(int[] iArr, int i) {
        double d = iArr[i];
        double d2 = (iArr[i + 5] * d) - (iArr[i + 1] * iArr[i + 2]);
        double d3 = iArr[i + 1];
        double d4 = (iArr[i + 3] * d) - (d3 * d3);
        double d5 = iArr[i + 4] * d;
        double d6 = iArr[i + 2];
        double d7 = d5 - (d6 * d6);
        if (d4 <= 1.0d || d7 <= 1.0d) {
            return -1.0d;
        }
        return d2 / Math.sqrt(d4 * d7);
    }

    private static void loadRef(Context context) {
        int read;
        try {
            InputStream open = context.getAssets().open("rbl_ref.bin");
            byte[] bArr = new byte[4608];
            int i = 0;
            while (true) {
                int length = bArr.length - i;
                if (length <= 0 || (read = open.read(bArr, i, length)) < 0) {
                    break;
                } else {
                    i += read;
                }
            }
            open.close();
            if (i == 4608) {
                ref = bArr;
            }
        } catch (Throwable th) {
        }
    }

    private static boolean match(int[] iArr, byte[] bArr, int i) {
        int i2;
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        int i8 = 0;
        int i9 = 0;
        int i10 = 0;
        int i11 = 0;
        int i12 = 0;
        int i13 = 0;
        for (int i14 = 0; i14 < 2304; i14++) {
            int i15 = iArr[i14];
            int i16 = (((((i15 >> 16) & 255) * 77) + (((i15 >> 8) & 255) * 150)) + ((i15 & 255) * 29)) >> 8;
            int i17 = bArr[i + i14] & UByte.MAX_VALUE;
            i3 += i16;
            i4 += i17;
            i5 += i16 * i16;
            i6 += i17 * i17;
            i7 += i16 * i17;
            int i18 = i14 & 63;
            int i19 = (i14 >> 6) - 23;
            if (i19 >= 0 && i19 - 8 < 0 && i18 - 43 >= 0 && i2 - 17 < 0) {
                i8++;
                i9 += i16;
                i10 += i17;
                i11 += i16 * i16;
                i12 += i17 * i17;
                i13 += i16 * i17;
            }
        }
        int[] iArr2 = {2304, i3, i4, i5, i6, i7, i8, i9, i10, i11, i12, i13};
        return corr(iArr2, 0) >= 0.93d && corr(iArr2, 6) >= 0.85d;
    }

    public static void onCopy(int i) {
        busy = false;
        if (i != 0) {
            if (lastErr != i) {
                lastErr = i;
                GvMap.log("RBL pixelcopy err=" + i);
                return;
            }
            return;
        }
        try {
            Bitmap bitmap = bmp;
            byte[] bArr = ref;
            if (bitmap == null || bArr == null) {
                return;
            }
            int[] iArr = pix;
            if (iArr == null) {
                iArr = new int[2304];
                pix = iArr;
            }
            bitmap.getPixels(iArr, 0, 64, 0, 0, 64, 36);
            byte[] bArr2 = ref;
            boolean match = match(iArr, bArr2, 0);
            if (!match && !(match = match(iArr, bArr2, 2304))) {
                match = banner(iArr);
            }
            update(match);
        } catch (Throwable th) {
        }
    }

    public static void reset() {
        liveCnt = 0;
        wasLive = false;
        recOk = true;
        standby = false;
        sawLive = false;
    }

    public static void sample() {
        try {
            if (busy) {
                return;
            }
            Context ctxPub = GvRec.ctxPub();
            if (ctxPub instanceof Activity) {
                if (ref == null) {
                    loadRef(ctxPub);
                    if (ref == null) {
                        return;
                    }
                }
                Field field = fld;
                if (field == null) {
                    field = ctxPub.getClass().getDeclaredField("q");
                    field.setAccessible(true);
                    fld = field;
                }
                SurfaceView surfaceView = (SurfaceView) field.get(ctxPub);
                if (surfaceView == null || !surfaceView.getHolder().getSurface().isValid()) {
                    return;
                }
                Bitmap bitmap = bmp;
                if (bitmap == null) {
                    bitmap = Bitmap.createBitmap(64, 36, Bitmap.Config.ARGB_8888);
                    bmp = bitmap;
                }
                busy = true;
                PixelCopy.request(surfaceView, bitmap, new L(), new Handler(Looper.getMainLooper()));
            }
        } catch (Throwable th) {
            busy = false;
        }
    }

    public static void update(boolean z) {
        if (z) {
            liveCnt = 0;
            recOk = false;
        } else {
            int i = liveCnt + 1;
            liveCnt = i;
            if (i >= 2) {
                wasLive = true;
                recOk = true;
            } else if (wasLive) {
                recOk = true;
            }
        }
        if (!z) {
            standby = false;
            lastLive = SystemClock.elapsedRealtimeNanos() / 1000;
            sawLive = true;
        } else {
            if (standby) {
                return;
            }
            standby = true;
            GvMap.log("RBL standby picture detected");
            if (sawLive) {
                sawLive = false;
                GvRec.cutUs = lastLive - 300000;
                GvRec.save();
            }
        }
    }
}
