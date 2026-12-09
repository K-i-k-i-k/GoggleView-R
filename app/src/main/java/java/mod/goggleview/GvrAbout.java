package mod.goggleview;

import android.view.View;
import android.webkit.WebView;

/* loaded from: classes3.dex */
public final class GvrAbout {
    public static boolean open;

    public static boolean back() {
        View view;
        if (!open || (view = GvrHome.lower) == null) {
            return false;
        }
        open = false;
        ((WebView) view).evaluateJavascript("window.gvAboutClose&&window.gvAboutClose()", null);
        return true;
    }

    public static void set(int i) {
        if (i == 1) {
            open = true;
        } else {
            open = false;
        }
    }
}
