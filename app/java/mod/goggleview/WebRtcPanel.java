package mod.goggleview;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;

/* loaded from: classes2.dex */
public class WebRtcPanel {
    private Context ctx;

    public WebRtcPanel(Context context) {
        this.ctx = context;
        SharedPreferences sharedPreferences = context.getSharedPreferences("gv_webrtc", 0);
        WebRtcGlue.mn = sharedPreferences.getInt("mn", WebRtcGlue.mn);
        WebRtcGlue.mx = sharedPreferences.getInt("mx", WebRtcGlue.mx);
    }

    public static void addHotspotBtn(AlertDialog alertDialog, Activity activity) {
        try {
            Resources resources = activity.getResources();
            float f = resources.getDisplayMetrics().density;
            ImageButton imageButton = new ImageButton(activity);
            imageButton.setImageDrawable(new BitmapDrawable(resources, BitmapFactory.decodeStream(activity.getAssets().open("hotspot.png"))));
            imageButton.setBackgroundColor(0);
            imageButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int i = (int) (6.0f * f);
            imageButton.setPadding(i, i, i, i);
            imageButton.setContentDescription("Hotspot settings");
            imageButton.setOnClickListener(new WebRtcHotspotBtn(activity, imageButton));
            int i2 = (int) (44.0f * f);
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(i2, i2, 8388661);
            layoutParams.setMargins(0, (int) (2.0f * f), (int) (4.0f * f), 0);
            imageButton.setElevation(100.0f);
            ((ViewGroup) alertDialog.getWindow().getDecorView()).addView(imageButton, layoutParams);
            new WebRtcHotspotBtn(activity, imageButton).run();
        } catch (Throwable unused) {
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v1, types: [android.view.View] */
    /* JADX WARN: Type inference failed for: r3v2, types: [android.view.View] */
    /* JADX WARN: Type inference failed for: r3v4, types: [android.view.ViewGroup] */
    public static void liftTitle(AlertDialog alertDialog) {
        ?? findViewById;
        Resources resources = alertDialog.getContext().getResources();
        int identifier = resources.getIdentifier("alertTitle", "id", "android");
        if (identifier == 0 || (findViewById = alertDialog.findViewById(identifier)) == 0) {
            return;
        }
        findViewById.setTranslationY(resources.getDisplayMetrics().density * (-8.0f));
        int i = 0;
        do {
            ViewParent parent = findViewById.getParent();
            if (!(parent instanceof ViewGroup)) {
                return;
            }
            findViewById = (ViewGroup) parent;
            findViewById.setClipChildren(false);
            findViewById.setClipToPadding(false);
            i++;
        } while (i < 3);
    }

    public static void show(Activity activity) {
        WebView webView = new WebView(activity);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.addJavascriptInterface(new WebRtcPanel(activity), "G");
        webView.setBackgroundColor(-16777216);
        webView.setMinimumHeight((int) (activity.getResources().getDisplayMetrics().density * 360.0f));
        webView.loadUrl("file:///android_asset/webrtc-panel.html");
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("WebRTC");
        builder.setView(webView);
        builder.setPositiveButton("Close", (DialogInterface.OnClickListener) null);
        AlertDialog create = builder.create();
        create.show();
        Sb.dlg(activity, create);
        liftTitle(create);
        addHotspotBtn(create, activity);
        UiUtil.bold(create);
        Window window = create.getWindow();
        window.clearFlags(131080);
        window.setSoftInputMode(20);
        create.getButton(-1).setTextColor(-23552);
    }

    @JavascriptInterface
    public int getMax() {
        return WebRtcGlue.mx;
    }

    @JavascriptInterface
    public int getMin() {
        return WebRtcGlue.mn;
    }

    @JavascriptInterface
    public void setBitrate(int i, int i2) {
        WebRtcGlue.mn = i;
        WebRtcGlue.mx = i2;
        this.ctx.getSharedPreferences("gv_webrtc", 0).edit().putInt("mn", i).putInt("mx", i2).apply();
    }

    @JavascriptInterface
    public String state() {
        return WebRtcGlue.status();
    }

    @JavascriptInterface
    public void toggle() {
        WebRtcGlue.toggle(this.ctx);
    }
}
