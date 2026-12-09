package mod.goggleview;

import android.app.Activity;

/* loaded from: classes3.dex */
final class GvrUpd implements Runnable {
    GvrUpd() {
    }

    @Override // java.lang.Runnable
    public void run() {
        Activity activity = GvrHome.act;
        if (activity != null) {
            new UpdChk(activity, 0).onClick(null);
        }
    }
}
