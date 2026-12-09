package mod.goggleview;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/* loaded from: classes3.dex */
public class UpdRx extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        try {
            int intExtra = intent.getIntExtra("android.content.pm.extra.STATUS", -999);
            if (intExtra == -1) {
                Intent intent2 = (Intent) intent.getParcelableExtra("android.intent.extra.INTENT");
                intent2.addFlags(268435456);
                context.startActivity(intent2);
            } else {
                if (intExtra == 0 || intExtra == 3) {
                    return;
                }
                String stringExtra = intent.getStringExtra("android.content.pm.extra.STATUS_MESSAGE");
                if (stringExtra == null) {
                    stringExtra = "Update failed";
                }
                Toast.makeText(context, stringExtra, 1).show();
            }
        } catch (Exception unused) {
        }
    }
}
