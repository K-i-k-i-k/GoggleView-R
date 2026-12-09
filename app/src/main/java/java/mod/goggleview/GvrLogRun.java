package mod.goggleview;

import android.app.Activity;

/* loaded from: classes3.dex */
public final class GvrLogRun implements Runnable {
    GvrLogRun() {
    }

    @Override // java.lang.Runnable
    public void run() {
        Activity activity = GvrHome.act;
        if (activity != null) {
            WebRtcGlue.shareLog(activity);
        }
    }
}
