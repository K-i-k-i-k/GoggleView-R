package mod.goggleview;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageItemInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import mod.goggleview.WaitFeed;

/* loaded from: classes3.dex */
public class WaitPick extends Activity implements DialogInterface.OnCancelListener, DialogInterface.OnClickListener {
    static WaitPick cur;
    ArrayList acts;
    int kind;
    ArrayList lst;
    String type;

    private void collect(String str, PackageManager packageManager, HashSet hashSet, ArrayList arrayList) {
        Intent intent = new Intent(str);
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType(this.type);
        List<ResolveInfo> queryIntentActivities = packageManager.queryIntentActivities(intent, 0);
        if (queryIntentActivities != null) {
            int size = queryIntentActivities.size();
            int i = 0;
            while (i < size) {
                ResolveInfo resolveInfo = queryIntentActivities.get(i);
                i++;
                ActivityInfo activityInfo = resolveInfo.activityInfo;
                if (activityInfo != null) {
                    if (hashSet.add(((PackageItemInfo) activityInfo).packageName + "/" + ((PackageItemInfo) activityInfo).name)) {
                        ApplicationInfo applicationInfo = ((ComponentInfo) activityInfo).applicationInfo;
                        CharSequence loadLabel = applicationInfo != null ? applicationInfo.loadLabel(packageManager) : resolveInfo.loadLabel(packageManager);
                        this.lst.add(resolveInfo);
                        this.acts.add(str);
                        arrayList.add(loadLabel);
                    }
                }
            }
        }
    }

    private boolean gallery() {
        try {
            int i = this.kind;
            Intent intent = new Intent("android.intent.action.PICK", i == 1 ? MediaStore.Images.Media.EXTERNAL_CONTENT_URI : MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
            intent.setPackage("com.android.gallery3d");
            startActivityForResult(intent, i);
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        Uri data;
        super.onActivityResult(i, i2, intent);
        if (i2 != -1 || intent == null || (data = intent.getData()) == null) {
            finish();
            return;
        }
        Context applicationContext = getApplicationContext();
        Toast.makeText(applicationContext, "Loading...", 0).show();
        new Thread(new WaitFeed.R(1, applicationContext, data, i)).start();
    }

    @Override // android.content.DialogInterface.OnCancelListener
    public void onCancel(DialogInterface dialogInterface) {
        finish();
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        try {
            ActivityInfo activityInfo = ((ResolveInfo) this.lst.get(i)).activityInfo;
            Intent intent = new Intent((String) this.acts.get(i));
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType(this.type);
            intent.setComponent(new ComponentName(((PackageItemInfo) activityInfo).packageName, ((PackageItemInfo) activityInfo).name));
            startActivityForResult(intent, this.kind);
        } catch (Throwable th) {
            finish();
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (bundle != null) {
            return;
        }
        cur = this;
        try {
            int intExtra = getIntent().getIntExtra("kind", 1);
            this.kind = intExtra;
            this.type = intExtra == 1 ? "image/*" : "video/*";
            if (gallery()) {
                return;
            }
            this.lst = new ArrayList();
            this.acts = new ArrayList();
            ArrayList arrayList = new ArrayList();
            HashSet hashSet = new HashSet();
            PackageManager packageManager = getPackageManager();
            collect("android.intent.action.GET_CONTENT", packageManager, hashSet, arrayList);
            collect("android.intent.action.OPEN_DOCUMENT", packageManager, hashSet, arrayList);
            Intent intent = new Intent("android.intent.action.GET_CONTENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType(this.type);
            ArrayList arrayList2 = new ArrayList();
            int size = this.lst.size();
            for (int i = 0; i < size; i++) {
                if (((String) this.acts.get(i)).equals("android.intent.action.OPEN_DOCUMENT")) {
                    ActivityInfo activityInfo = ((ResolveInfo) this.lst.get(i)).activityInfo;
                    Intent intent2 = new Intent("android.intent.action.OPEN_DOCUMENT");
                    intent2.addCategory("android.intent.category.OPENABLE");
                    intent2.setType(this.type);
                    intent2.setComponent(new ComponentName(((PackageItemInfo) activityInfo).packageName, ((PackageItemInfo) activityInfo).name));
                    arrayList2.add(intent2);
                }
            }
            Intent createChooser = Intent.createChooser(intent, "Complete action using");
            int size2 = arrayList2.size();
            if (size2 != 0) {
                createChooser.putExtra("android.intent.extra.INITIAL_INTENTS", (Intent[]) arrayList2.toArray(new Intent[size2]));
            }
            startActivityForResult(createChooser, this.kind);
        } catch (Throwable th) {
            finish();
        }
    }
}
