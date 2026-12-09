package mod.goggleview;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.view.Window;
import fi.iki.elonen.NanoHTTPD;

/* loaded from: classes3.dex */
public final class Sb implements DialogInterface.OnDismissListener {
    private static int n;

    /* renamed from: a, reason: collision with root package name */
    private final Activity f54a;

    Sb(Activity activity) {
        this.f54a = activity;
    }

    public static void dlg(Activity activity, Dialog dialog) {
        try {
            n++;
            set(activity, true);
            dialog.setOnDismissListener(new Sb(activity));
            Window window = dialog.getWindow();
            if (window != null) {
                window.clearFlags(NanoHTTPD.HTTPSession.MAX_HEADER_SIZE);
            }
        } catch (Throwable unused) {
        }
    }

    public static void set(Activity activity, boolean z) {
        try {
            Window window = activity.getWindow();
            if (z) {
                window.clearFlags(NanoHTTPD.HTTPSession.MAX_HEADER_SIZE);
            } else {
                if (GvMap.fsOn) {
                    return;
                }
                window.addFlags(NanoHTTPD.HTTPSession.MAX_HEADER_SIZE);
            }
        } catch (Throwable unused) {
        }
    }

    @Override // android.content.DialogInterface.OnDismissListener
    public void onDismiss(DialogInterface dialogInterface) {
        int i = n - 1;
        if (i < 0) {
            i = 0;
        }
        n = i;
        if (i <= 0) {
            set(this.f54a, false);
        }
    }
}
