package mod.goggleview;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.ViewGroup;
import android.widget.Button;

/* loaded from: classes3.dex */
public final class GvrBat implements Runnable, DialogInterface.OnClickListener {
    static AlertDialog cur;
    static boolean shown;
    final Activity act;

    GvrBat(Activity activity) {
        this.act = activity;
    }

    private static void box(Button button, int i, int i2, int i3) {
        float f = button.getResources().getDisplayMetrics().density;
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setStroke((int) f, i2);
        gradientDrawable.setCornerRadius(8.0f * f);
        button.setBackground(gradientDrawable);
        button.setTextColor(i3);
        button.setMinWidth(0);
        button.setMinHeight(0);
        button.setTextSize(2, 14.0f);
        button.setTypeface(null, 1);
        int i4 = (int) (10.0f * f);
        int i5 = (int) (18.0f * f);
        button.setPadding(i5, i4, i5, i4);
    }

    public static void start(Activity activity) {
        new Handler(Looper.getMainLooper()).postDelayed(new GvrBat(activity), 2000L);
    }

    private static void style(AlertDialog alertDialog) {
        try {
            box(alertDialog.getButton(-2), 0, -7829368, -1);
            box(alertDialog.getButton(-1), -23552, -23552, -16777216);
            Button button = alertDialog.getButton(-2);
            int i = (int) (12.0f * button.getResources().getDisplayMetrics().density);
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) button.getLayoutParams();
            marginLayoutParams.setMargins(0, 0, i, 0);
            button.setLayoutParams(marginLayoutParams);
        } catch (Throwable th) {
        }
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        try {
            Activity activity = this.act;
            Intent intent = new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS");
            intent.setData(Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(intent);
        } catch (Throwable th) {
            try {
                this.act.startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
            } catch (Throwable th2) {
            }
        }
    }

    @Override // java.lang.Runnable
    public void run() {
        PowerManager powerManager;
        try {
            AlertDialog alertDialog = cur;
            if (alertDialog != null && !alertDialog.isShowing()) {
                shown = false;
            }
            if (shown) {
                return;
            }
            Activity activity = this.act;
            if (activity.isFinishing() || activity.isDestroyed() || (powerManager = (PowerManager) activity.getSystemService("power")) == null || powerManager.isIgnoringBatteryOptimizations(activity.getPackageName())) {
                return;
            }
            shown = true;
            AlertDialog show = new AlertDialog.Builder(activity, 4).setTitle("Battery optimization").setMessage("To keep the live video running smoothly, allow GoggleViewR to ignore battery optimization. You will be taken to the system settings to turn it off for this app.").setPositiveButton("OPEN SETTINGS", this).setNegativeButton("NOT NOW", (DialogInterface.OnClickListener) null).show();
            cur = show;
            style(show);
        } catch (Throwable th) {
        }
    }
}
