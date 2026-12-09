package mod.goggleview;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.view.View;

/* loaded from: classes3.dex */
public final class RelNotes implements Runnable, View.OnClickListener, DialogInterface.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    private final Activity f53a;

    public RelNotes(Activity activity) {
        this.f53a = activity;
    }

    private void show() {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this.f53a);
            builder.setTitle("Release Notes");
            builder.setMessage("GoggleView v0.2.10\n\nWhat's new:\n• Added a checkbox to Waiting Feed.\n• Added a slider to the Logo mode of Waiting Feed.\n• Added opacity to Waiting Feed when sliding the logo size.\n• Improved Exit cleanup.");
            builder.setPositiveButton("CLOSE", (DialogInterface.OnClickListener) null);
            AlertDialog create = builder.create();
            create.show();
            UiUtil.bold(create);
            create.getButton(-1).setTextColor(-23552);
        } catch (Throwable unused) {
        }
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        show();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        show();
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            Activity activity = this.f53a;
            if (activity.isFinishing()) {
                return;
            }
            SharedPreferences sharedPreferences = activity.getSharedPreferences("goggleview_prefs", 0);
            if ("0.2.10".equals(sharedPreferences.getString("rn_seen", ""))) {
                return;
            }
            show();
            SharedPreferences.Editor edit = sharedPreferences.edit();
            edit.putString("rn_seen", "0.2.10");
            edit.apply();
        } catch (Throwable unused) {
        }
    }
}
