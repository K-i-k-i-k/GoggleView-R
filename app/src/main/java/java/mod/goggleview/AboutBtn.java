package mod.goggleview;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;

/* loaded from: classes3.dex */
public final class AboutBtn implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    private final Activity f28a;
    private final int b;
    public Dialog c;

    public AboutBtn(Activity activity, int i) {
        this.f28a = activity;
        this.b = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Dialog dialog = this.c;
        if (dialog != null) {
            dialog.dismiss();
        }
        if (this.b == 2) {
            GvrHome.exit(this.f28a);
        }
    }
}
