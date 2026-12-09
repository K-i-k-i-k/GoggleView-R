package mod.goggleview;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.pm.ApplicationInfo;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.util.List;

/* loaded from: classes3.dex */
final class RamClean implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    private final Activity f52a;

    RamClean(Activity activity) {
        this.f52a = activity;
    }

    static void run(Activity activity) {
        try {
            ActivityManager activityManager = (ActivityManager) activity.getSystemService("activity");
            List<ApplicationInfo> installedApplications = activity.getPackageManager().getInstalledApplications(0);
            String packageName = activity.getPackageName();
            for (ApplicationInfo applicationInfo : installedApplications) {
                String str = applicationInfo.packageName;
                if (str != null && !str.equals(packageName) && !skip(activity, applicationInfo)) {
                    activityManager.killBackgroundProcesses(str);
                }
            }
            new Handler(Looper.getMainLooper()).postDelayed(new RamClean(activity), 1500L);
        } catch (Throwable unused) {
        }
    }

    static boolean skip(Activity activity, ApplicationInfo applicationInfo) {
        String lowerCase = applicationInfo.packageName.toLowerCase();
        if (lowerCase.equals("me.hisn.mygesture") || lowerCase.contains("record") || lowerCase.contains("screencast") || lowerCase.contains("mobizen") || lowerCase.contains("rekam") || lowerCase.contains("systemui") || lowerCase.contains("providers.media") || lowerCase.contains("mediaprovider") || lowerCase.contains("externalstorage") || lowerCase.contains("documentsui") || lowerCase.contains("gallery") || lowerCase.contains("screenshot") || lowerCase.contains("screen_shot") || lowerCase.contains("smartshot") || lowerCase.contains("capture") || lowerCase.contains("screengrab") || lowerCase.contains("snip") || lowerCase.contains("tangkap")) {
            return true;
        }
        String lowerCase2 = activity.getPackageManager().getApplicationLabel(applicationInfo).toString().toLowerCase();
        return lowerCase2.contains("record") || lowerCase2.contains("rekam") || lowerCase2.contains("screencast") || lowerCase2.contains("screenshot") || lowerCase2.contains("screen shot") || lowerCase2.contains("capture") || lowerCase2.contains("screengrab") || lowerCase2.contains("snip") || lowerCase2.contains("tangkap");
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            Activity activity = this.f52a;
            if (activity.isFinishing()) {
                return;
            }
            ActivityManager activityManager = (ActivityManager) activity.getSystemService("activity");
            ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
            activityManager.getMemoryInfo(memoryInfo);
            Toast.makeText(activity, "RAM cleaned. Free RAM: " + (memoryInfo.availMem >> 20) + " MB", 0);
        } catch (Throwable unused) {
        }
    }
}
