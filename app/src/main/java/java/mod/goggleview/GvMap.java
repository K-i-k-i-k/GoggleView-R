package mod.goggleview;

import android.R;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.Toast;
import fi.iki.elonen.NanoHTTPD;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.util.Date;

/* loaded from: classes3.dex */
public final class GvMap {
    public static Context c;
    public static boolean fsOn;
    private static boolean gated;
    private static boolean hm;
    private static ViewGroup p;
    private static int pi;
    private static int sv;
    private static WebView v;

    private GvMap() {
    }

    public static void apply(Context context) {
        WebView webView = v;
        if (webView != null) {
            boolean z = prefs(context).getBoolean("map_on", false) | splitOn(context);
            PhoneLoc.overlay(context, true);
            webView.resumeTimers();
            webView.setVisibility((GvrDbl.fs || !z) ? 8 : 0);
            float f = r1.getInt("map_alpha", 100) / 100.0f;
            webView.setAlpha(1.0f);
        }
    }

    public static boolean back() {
        WebView webView;
        if (!fsOn || (webView = v) == null) {
            return false;
        }
        webView.evaluateJavascript("window.gvBack&&window.gvBack()", null);
        return true;
    }

    /* JADX WARN: Can't wrap try/catch for region: R(11:0|1|(4:3|(1:5)|6|7)|9|10|11|(2:12|(1:1)(1:16))|18|19|6|7) */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static View create(Context context) {
        int read;
        WebView webView = v;
        if (webView != null) {
            detach(webView);
            if (c != context) {
                webView.destroy();
            }
            apply(context);
            return v;
        }
        WebRtcGlue.startLog(context);
        Log.w("GVmap", "v0.1.8: session logger started");
        WebView webView2 = new WebView(context);
        webView2.setBackgroundColor(0);
        WebSettings settings = webView2.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        webView2.addJavascriptInterface(new GvMapBridge(), "GVMap");
        GvRec.attach(context, webView2);
        InputStream open = context.getAssets().open("gvmap.html");
        byte[] bArr = new byte[open.available()];
        int i = 0;
        while (true) {
            int length = bArr.length - i;
            if (length <= 0 || (read = open.read(bArr, i, length)) < 0) {
                break;
            }
            i += read;
        }
        open.close();
        webView2.loadDataWithBaseURL("https://map.goggleview.local/", new String(bArr, "UTF-8"), NanoHTTPD.MIME_HTML, "UTF-8", null);
        v = webView2;
        c = context;
        apply(context);
        return v;
    }

    public static void cycleAlpha(Context context) {
        SharedPreferences prefs = prefs(context);
        int i = prefs.getInt("map_alpha", 100) - 25;
        if (i < 25) {
            i = 100;
        }
        prefs.edit().putInt("map_alpha", i).apply();
        apply(context);
    }

    private static void detach(View view) {
        ViewParent parent = view.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(view);
        }
    }

    public static void doFs(boolean z) {
        log(z ? "GvMap: fullscreen map ON" : "GvMap: fullscreen map OFF");
        try {
            doFs0(z);
        } catch (Throwable th) {
            try {
                log(Log.getStackTraceString(th));
                toast(th);
                recover();
            } catch (Throwable unused) {
            }
        }
    }

    private static void doFs0(boolean z) {
        WebView webView = v;
        if (webView != null) {
            fsOn = z;
            Context context = webView.getContext();
            PhoneLoc.fsChanged(context, z);
            if (context instanceof Activity) {
                Activity activity = (Activity) context;
                Sb.set(activity, z);
                View findViewById = activity.findViewById(R.id.content);
                if (findViewById instanceof ViewGroup) {
                    ViewGroup viewGroup = (ViewGroup) findViewById;
                    if (!z) {
                        ViewGroup viewGroup2 = p;
                        if (viewGroup2 != null) {
                            viewGroup.removeView(webView);
                            viewGroup2.addView(webView, pi, new FrameLayout.LayoutParams(-1, -1));
                            webView.requestFocus();
                            webView.invalidate();
                            p = null;
                            splitLater();
                            return;
                        }
                        return;
                    }
                    ViewParent parent = webView.getParent();
                    if (parent == viewGroup || !(parent instanceof ViewGroup)) {
                        return;
                    }
                    ViewGroup viewGroup3 = (ViewGroup) parent;
                    int indexOfChild = viewGroup3.indexOfChild(webView);
                    p = viewGroup3;
                    pi = indexOfChild;
                    viewGroup3.removeView(webView);
                    viewGroup.addView(webView, new FrameLayout.LayoutParams(-1, -1));
                    webView.requestFocus();
                    webView.invalidate();
                }
            }
        }
    }

    public static void doOpen() {
        try {
            WebView webView = v;
            if (webView == null || hm) {
                return;
            }
            webView.setVisibility(0);
            webView.evaluateJavascript("window.gvOpenFs&&window.gvOpenFs()", null);
        } catch (Throwable th) {
            toast(th);
        }
    }

    public static void doSplit() {
        ViewGroup.LayoutParams layoutParams;
        int i;
        int i2;
        int height;
        WebView webView = v;
        if (webView == null || fsOn) {
            return;
        }
        ViewParent parent = webView.getParent();
        if (parent instanceof FrameLayout) {
            FrameLayout frameLayout = (FrameLayout) parent;
            Context context = webView.getContext();
            boolean splitOn = splitOn(context);
            if (GvrStack.pre(webView, frameLayout, splitOn) || (layoutParams = webView.getLayoutParams()) == null) {
                return;
            }
            int i3 = layoutParams.width;
            int i4 = layoutParams.height;
            if (splitOn) {
                i = frameLayout.getWidth() / 2;
                if (i <= 0) {
                    return;
                }
                int i5 = -1;
                View childAt = frameLayout.getChildAt(0);
                if (childAt != null && childAt != webView && (height = childAt.getHeight()) > 0) {
                    i5 = height;
                }
                if (i3 == i && i4 == i5) {
                    return;
                }
                webView.setLayoutParams(new FrameLayout.LayoutParams(i, i5, 21));
                webView.setVisibility((hm ? 1 : 0) * 4);
                webView.setAlpha(1.0f);
                webView.evaluateJavascript("window.gvSplit&&window.gvSplit(true)", null);
                i2 = 19;
            } else {
                i = -1;
                if (i3 == -1) {
                    return;
                }
                webView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
                webView.evaluateJavascript("window.gvSplit&&window.gvSplit(false)", null);
                i2 = 17;
            }
            int childCount = frameLayout.getChildCount();
            for (int i6 = 0; i6 < childCount; i6++) {
                View childAt2 = frameLayout.getChildAt(i6);
                if (childAt2 != webView) {
                    childAt2.setLayoutParams(new FrameLayout.LayoutParams(i, -1, i2));
                }
            }
            if (splitOn) {
                return;
            }
            apply(context);
        }
    }

    public static void file(String str) {
        Context context;
        if (str == null || (context = c) == null) {
            return;
        }
        try {
            File file = new File(context.getFilesDir(), "gv_probe.log");
            if (file.length() > 200000) {
                file.delete();
            }
            FileWriter fileWriter = new FileWriter(file, true);
            fileWriter.write(new Date().toString() + "  " + str + "\n");
            fileWriter.close();
        } catch (Throwable unused) {
        }
    }

    public static void gate() {
        WebView webView;
        if (fsOn || (webView = v) == null) {
            return;
        }
        if (webView.getResources().getConfiguration().orientation == 1 && !GvrHome.feed) {
            int visibility = webView.getVisibility();
            if (visibility != 8) {
                if (visibility != 4) {
                    webView.setVisibility(4);
                }
                gated = true;
                int i = GvrStack.slot;
                if (i > 0) {
                    sv = i;
                    GvrStack.slot = 0;
                    GvrStack.slotJs();
                    return;
                }
                return;
            }
            return;
        }
        if (gated) {
            gated = false;
            int i2 = sv;
            if (i2 > 0) {
                GvrStack.slot = i2;
                GvrStack.slotJs();
            }
            if (hm) {
                return;
            }
            Context context = webView.getContext();
            if (isOn(context) || splitOn(context)) {
                webView.setVisibility(0);
            }
        }
    }

    public static void hideMap(boolean z) {
        hm = z;
        WebView webView = v;
        if (webView == null || fsOn) {
            return;
        }
        int visibility = webView.getVisibility();
        if (z) {
            if (visibility == 0) {
                webView.setVisibility(4);
            }
        } else {
            if (visibility != 4 || gated) {
                return;
            }
            Context context = webView.getContext();
            if (isOn(context) || splitOn(context)) {
                webView.setVisibility(0);
            }
        }
    }

    public static void hook(FrameLayout frameLayout) {
        frameLayout.addOnLayoutChangeListener(new GvMapSplit());
        splitLater();
    }

    public static boolean isFsOn() {
        WebView webView;
        if (!fsOn || (webView = v) == null) {
            return false;
        }
        return webView.isAttachedToWindow();
    }

    public static boolean isOn(Context context) {
        return prefs(context).getBoolean("map_on", false);
    }

    public static String labelAlpha(Context context) {
        return "Map transparency: " + (100 - prefs(context).getInt("map_alpha", 100)) + '%';
    }

    public static String labelOverlay(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append("Map Overlay");
        if (isOn(context)) {
            sb.append(' ');
            sb.append((char) 9745);
        }
        return sb.toString();
    }

    public static String loadMap() {
        WebView webView = v;
        return webView != null ? prefs(webView.getContext()).getString("saved_map", "") : "";
    }

    public static void log(String str) {
        if (str != null) {
            try {
                Log.i("GVusb", str);
            } catch (Throwable unused) {
            }
            file(str);
        }
    }

    public static void openFs() {
        WebView webView = v;
        if (webView != null) {
            webView.post(new GvMapOpen());
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("goggleview_prefs", 0);
    }

    private static void recover() {
        ViewGroup viewGroup;
        fsOn = false;
        WebView webView = v;
        if (webView != null && webView.getParent() == null && (viewGroup = p) != null) {
            try {
                viewGroup.addView(webView, pi);
            } catch (Throwable unused) {
            }
        }
        WebView webView2 = v;
        if (webView2 != null) {
            try {
                webView2.evaluateJavascript("window.gvBack&&window.gvBack()", null);
            } catch (Throwable unused2) {
            }
        }
    }

    public static void saveMap(String str) {
        if (str == null || str.length() == 0) {
            DumlProbe.clear();
            PhoneLoc.clear();
            RblDl.reset();
        }
        GvRec.onMap(str);
        WebView webView = v;
        if (webView != null) {
            prefs(webView.getContext()).edit().putString("saved_map", str).commit();
        }
    }

    public static void setFs(boolean z) {
        WebView webView = v;
        if (webView != null) {
            webView.post(new GvMapFs(z));
        }
    }

    public static void splitLater() {
        WebView webView = v;
        if (webView != null) {
            webView.post(new GvMapSplit());
        }
    }

    public static boolean splitOn(Context context) {
        if (GvrDbl.fs) {
            return false;
        }
        return prefs(context).getBoolean("map_split", false);
    }

    public static void sync() {
        View view;
        gate();
        WebView webView = v;
        if (webView == null || (view = GvrHome.lower) == null || !GvrStack.on || webView.getParent() != GvrHome.host) {
            return;
        }
        webView.setTranslationY(((int) (webView.getResources().getDisplayMetrics().density * 10.0f)) - view.getScrollY());
    }

    public static void toast(Throwable th) {
        try {
            WebView webView = v;
            if (webView != null) {
                Context context = webView.getContext();
                StringBuilder sb = new StringBuilder();
                sb.append("Map error: ");
                sb.append(th.toString());
                StackTraceElement[] stackTrace = th.getStackTrace();
                if (stackTrace.length != 0) {
                    StackTraceElement stackTraceElement = stackTrace[0];
                    sb.append(" @ ");
                    sb.append(stackTraceElement.toString());
                }
                Toast.makeText(context, sb.toString(), 1).show();
            }
        } catch (Throwable unused) {
        }
    }

    public static void toggle(Context context) {
        WebView webView;
        SharedPreferences prefs = prefs(context);
        boolean z = !prefs.getBoolean("map_on", false);
        prefs.edit().putBoolean("map_on", z).apply();
        apply(context);
        if (!z || (webView = v) == null) {
            return;
        }
        webView.evaluateJavascript("window.gvSnapTR&&window.gvSnapTR()", null);
    }

    public static void toggleSplit() {
        Context context = c;
        if (context != null) {
            prefs(context).edit().putBoolean("map_split", !r1.getBoolean("map_split", false)).apply();
            splitLater();
        }
    }

    public static void unsave() {
        GvRec.unpin();
        GvRec.keep();
        WebView webView = v;
        if (webView != null) {
            prefs(webView.getContext()).edit().remove("saved_map").commit();
        }
    }
}
