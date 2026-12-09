package mod.goggleview;

import android.content.Context;
import android.util.Base64;
import fi.iki.elonen.NanoHTTPD;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/* loaded from: classes3.dex */
public final class PbfFs {
    private static byte[] d;

    private PbfFs() {
    }

    private static byte[] data() {
        byte[] bArr = d;
        if (bArr != null) {
            return bArr;
        }
        try {
            Context context = GvMap.c;
            if (context == null) {
                return null;
            }
            InputStream open = context.getAssets().open("home_placeholder.osm.pbf");
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr2 = new byte[NanoHTTPD.HTTPSession.BUFSIZE];
            while (true) {
                int read = open.read(bArr2);
                if (read < 0) {
                    open.close();
                    byte[] byteArray = byteArrayOutputStream.toByteArray();
                    d = byteArray;
                    return byteArray;
                }
                byteArrayOutputStream.write(bArr2, 0, read);
            }
        } catch (Throwable th) {
            return null;
        }
    }

    public static String read(String str, long j, int i) {
        int i2;
        int length;
        try {
            byte[] data = data();
            if (data == null || i <= 0 || (i2 = (int) j) < 0 || i2 >= (length = data.length)) {
                return "";
            }
            int i3 = length - i2;
            if (i < i3) {
                i3 = i;
            }
            return Base64.encodeToString(data, i2, i3, 2);
        } catch (Throwable th) {
            return "";
        }
    }

    public static long size(String str) {
        try {
            if (data() == null) {
                return 0L;
            }
            return r0.length;
        } catch (Throwable th) {
            return 0L;
        }
    }
}
