package mod.goggleview;

import android.view.View;

/* loaded from: classes3.dex */
final class GvrScroll implements View.OnScrollChangeListener {
    GvrScroll() {
    }

    @Override // android.view.View.OnScrollChangeListener
    public void onScrollChange(View view, int i, int i2, int i3, int i4) {
        GvMap.sync();
    }
}
