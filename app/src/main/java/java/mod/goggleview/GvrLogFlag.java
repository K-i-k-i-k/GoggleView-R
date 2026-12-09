package mod.goggleview;

import android.app.Activity;
import android.widget.Toast;

/* loaded from: classes3.dex */
public final class GvrLogFlag implements Runnable {
    GvrLogFlag() {
    }

    @Override // java.lang.Runnable
    public void run() {
        Activity activity = GvrHome.act;
        if (activity != null) {
            activity.getSharedPreferences("gvr_ui", 0).edit().putBoolean("log", true).apply();
            Toast.makeText(activity, "Log activated", 0).show();
        }
    }
}
