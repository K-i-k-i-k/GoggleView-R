package mod.goggleview;

import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

/* loaded from: classes3.dex */
public final class GvrStack {
    public static boolean on;
    public static int slot;

    static void fix(FrameLayout frameLayout, int i) {
        ViewGroup.LayoutParams layoutParams;
        if (GvrDbl.fs) {
            return;
        }
        ViewGroup.LayoutParams layoutParams2 = frameLayout.getLayoutParams();
        if ((layoutParams2 instanceof LinearLayout.LayoutParams) && layoutParams2.height != i) {
            layoutParams2.height = i;
            frameLayout.setLayoutParams(layoutParams2);
        }
        View view = GvrHome.radar;
        if (view == null || (layoutParams = view.getLayoutParams()) == null || layoutParams.height == -1) {
            return;
        }
        view.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
    }

    public static boolean pre(WebView webView, FrameLayout frameLayout, boolean z) {
        FrameLayout frameLayout2;
        FrameLayout frameLayout3;
        ViewGroup.LayoutParams layoutParams;
        ViewGroup.LayoutParams layoutParams2;
        FrameLayout frameLayout4 = GvrHome.host;
        if (frameLayout4 == null || (frameLayout2 = GvrHome.stage) == null || (frameLayout3 = GvrHome.vid) == null) {
            return false;
        }
        Resources resources = webView.getContext().getResources();
        int i = resources.getConfiguration().orientation;
        DisplayMetrics displayMetrics = resources.getDisplayMetrics();
        int i2 = displayMetrics.widthPixels;
        int i3 = displayMetrics.heightPixels;
        float f = displayMetrics.density;
        int min = Math.min((i2 * 9) / 16, i3 / 2);
        int min2 = Math.min(min * 2, (i3 * 6) / 10) / 2;
        if (i != 1 || !z) {
            if (!on) {
                return false;
            }
            on = false;
            slot = 0;
            slotJs();
            fix(frameLayout2, min);
            if (webView.getParent() == frameLayout4) {
                frameLayout4.removeView(webView);
                frameLayout3.addView(webView, new FrameLayout.LayoutParams(-2, -2));
            }
            webView.setTranslationY(0.0f);
            GvMap.splitLater();
            return true;
        }
        ViewParent parent = webView.getParent();
        if (parent != frameLayout4 || (layoutParams2 = webView.getLayoutParams()) == null || layoutParams2.height != min2 || !on) {
            FrameLayout.LayoutParams layoutParams3 = new FrameLayout.LayoutParams(-1, min2, 51);
            if (parent == frameLayout4) {
                webView.setLayoutParams(layoutParams3);
            } else {
                if (parent instanceof ViewGroup) {
                    ((ViewGroup) parent).removeView(webView);
                }
                frameLayout4.addView(webView, layoutParams3);
            }
            webView.setVisibility(0);
            webView.setAlpha(1.0f);
            webView.evaluateJavascript("window.gvSplit&&window.gvSplit(true)", null);
            slot = (int) (min2 / f);
            on = true;
            slotJs();
        }
        fix(frameLayout2, min);
        int childCount = frameLayout3.getChildCount();
        for (int i4 = 0; i4 < childCount; i4++) {
            View childAt = frameLayout3.getChildAt(i4);
            if (childAt != webView && (layoutParams = childAt.getLayoutParams()) != null) {
                int i5 = layoutParams.width;
                int i6 = layoutParams.height;
                if (i5 != -1 || i6 != -1) {
                    childAt.setLayoutParams(new FrameLayout.LayoutParams(-1, -1, 17));
                }
            }
        }
        GvMap.sync();
        return true;
    }

    static void slotJs() {
        View view = GvrHome.lower;
        if (view instanceof WebView) {
            ((WebView) view).evaluateJavascript("window.gvSlotUpd&&window.gvSlotUpd()", null);
        }
    }
}
