package mod.goggleview;

import android.content.Context;

/* loaded from: classes3.dex */
final class GvRecExp implements Runnable {
    private final Context c;

    GvRecExp(Context context) {
        this.c = context;
    }

    @Override // java.lang.Runnable
    public void run() {
        GvRec.exportLast(this.c);
    }
}
