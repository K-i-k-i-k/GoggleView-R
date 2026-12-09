package mod.goggleview;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import java.net.NetworkInterface;
import java.util.Enumeration;

/* loaded from: classes2.dex */
public class WebRtcHotspotBtn implements View.OnClickListener, Runnable {
    private Activity act;
    private ImageView btn;
    private boolean seen;

    public WebRtcHotspotBtn(Activity activity, ImageView imageView) {
        this.act = activity;
        this.btn = imageView;
    }

    static boolean isOn(Context context) {
        try {
            Object systemService = context.getSystemService("wifi");
            if (((Boolean) systemService.getClass().getMethod("isWifiApEnabled", new Class[0]).invoke(systemService, new Object[0])).booleanValue()) {
                return true;
            }
        } catch (Throwable unused) {
        }
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface nextElement = networkInterfaces.nextElement();
                if (nextElement.isUp()) {
                    String name = nextElement.getName();
                    if (name.startsWith("ap") || name.startsWith("swlan")) {
                        return true;
                    }
                    if (name.equals("wlan1") && nextElement.getInetAddresses().hasMoreElements()) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Throwable unused2) {
            return false;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        try {
            Intent intent = new Intent();
            intent.setClassName("com.android.settings", "com.android.settings.Settings$WifiTetherSettingsActivity");
            this.act.startActivity(intent);
        } catch (Throwable th) {
            Toast.makeText(this.act, "Hotspot settings not available", 1).show();
        }
    }

    @Override // java.lang.Runnable
    public void run() {
        ImageView imageView = this.btn;
        try {
            if (isOn(this.act)) {
                imageView.clearColorFilter();
            } else {
                imageView.setColorFilter(-1, PorterDuff.Mode.SRC_IN);
            }
            if (imageView.isAttachedToWindow()) {
                this.seen = true;
            } else if (this.seen) {
                return;
            }
            imageView.postDelayed(this, 1500L);
        } catch (Throwable unused) {
        }
    }
}
