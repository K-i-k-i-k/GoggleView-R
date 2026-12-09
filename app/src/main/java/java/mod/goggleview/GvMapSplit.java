package mod.goggleview;

import android.view.View;

/* loaded from: classes3.dex */
final class GvMapSplit implements Runnable, View.OnLayoutChangeListener {
    GvMapSplit() {
    }

    @Override // android.view.View.OnLayoutChangeListener
    public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        GvMap.splitLater();
    }

    @Override // java.lang.Runnable
    public void run() {
        GvMap.doSplit();
    }
}
