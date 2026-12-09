package mod.goggleview;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

/* loaded from: classes3.dex */
public final class GvrFull implements Runnable {
    final int mode;

    GvrFull(int i) {
        this.mode = i;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.mode == 1) {
            GvMap.hideMap(true);
        } else {
            GvMap.hideMap(false);
        }
        View view = GvrHome.host;
        if (view == null) {
            view = GvrHome.lower;
        }
        if (view != null) {
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
            if (this.mode == 1) {
                ((ViewGroup.LayoutParams) layoutParams).height = ((View) view.getParent()).getHeight();
                layoutParams.weight = 0.0f;
                view.setTranslationY(-view.getTop());
            } else {
                ((ViewGroup.LayoutParams) layoutParams).height = 0;
                layoutParams.weight = 1.0f;
                view.setTranslationY(0.0f);
            }
            view.setLayoutParams(layoutParams);
            view.bringToFront();
        }
    }
}
