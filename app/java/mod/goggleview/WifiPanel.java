package mod.goggleview;

import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.webkit.JavascriptInterface;

/* loaded from: classes3.dex */
public final class WifiPanel {
    private final Context ctx;

    public WifiPanel(Context context) {
        this.ctx = context;
    }

    @JavascriptInterface
    public void apply() {
        try {
            Context context = this.ctx;
            WifiTune.save(context);
            Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            launchIntentForPackage.addFlags(268468224);
            context.startActivity(launchIntentForPackage);
            Thread.sleep(300L);
        } catch (Throwable unused) {
        }
        Process.killProcess(Process.myPid());
    }

    @JavascriptInterface
    public int get(int i) {
        return WifiTune.get(i);
    }

    @JavascriptInterface
    public void reset() {
        WifiTune.defaults();
        WifiTune.save(this.ctx);
    }

    @JavascriptInterface
    public void set(int i, int i2) {
        WifiTune.put(i, i2);
        WifiTune.save(this.ctx);
        if (i == 3 && i2 == 0) {
            WifiBoost.down();
        }
    }

    @JavascriptInterface
    public String stat() {
        return WifiRx.liveStat();
    }
}
