package mod.goggleview;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.webkit.WebView;
import android.widget.Toast;

/* loaded from: classes3.dex */
public final class WifiSet {
    public static void show(Activity activity) {
        try {
            WebView webView = new WebView(activity);
            webView.getSettings().setJavaScriptEnabled(true);
            webView.addJavascriptInterface(new WifiPanel(activity), "G");
            webView.setBackgroundColor(-16777216);
            webView.setMinimumHeight((int) (activity.getResources().getDisplayMetrics().density * 360.0f));
            webView.loadUrl("file:///android_asset/wifi-panel.html");
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            builder.setTitle("Wi-Fi Liveview");
            builder.setView(webView);
            builder.setPositiveButton("Close", (DialogInterface.OnClickListener) null);
            AlertDialog create = builder.create();
            create.show();
            Sb.dlg(activity, create);
            WebRtcPanel.liftTitle(create);
            UiUtil.bold(create);
            create.getButton(-1).setTextColor(-23552);
        } catch (Throwable th) {
            Toast.makeText(activity, "Wi-Fi Liveview: " + th, 1).show();
        }
    }
}
