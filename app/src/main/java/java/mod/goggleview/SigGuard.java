package mod.goggleview;

import android.content.Context;
import android.content.pm.Signature;
import java.security.MessageDigest;
import kotlin.UByte;

/* loaded from: classes3.dex */
public class SigGuard {
    private static int cached;
    private static Context ctx;

    private static boolean compute() {
        Signature[] signatureArr;
        try {
            Context context = ctx;
            if (context == null || (signatureArr = context.getPackageManager().getPackageInfo(context.getPackageName(), 64).signatures) == null || signatureArr.length == 0) {
                return false;
            }
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(signatureArr[0].toByteArray());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                String hexString = Integer.toHexString(b & UByte.MAX_VALUE);
                if (hexString.length() <= 1) {
                    hexString = "0" + hexString;
                }
                sb.append(hexString);
            }
            return sb.toString().equalsIgnoreCase("71941b724570e5f6e3214ff2bd3397d070b521e087f850e631ea9cd07929c192");
        } catch (Exception unused) {
            return false;
        }
    }

    public static void init(Context context) {
        ctx = context.getApplicationContext();
    }

    public static boolean ok() {
        if (cached == 0) {
            cached = compute() ? 1 : 2;
        }
        return cached == 1;
    }
}
