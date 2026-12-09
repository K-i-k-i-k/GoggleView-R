package mod.goggleview;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInstaller;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class UpdChk implements View.OnClickListener, Runnable, DialogInterface.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    private final Activity f55a;
    public int b;
    public String c;
    public String d;
    public boolean e;
    public String g;
    public ProgressDialog h;
    public boolean q;
    public boolean s;

    public UpdChk(Activity activity, int i) {
        this.f55a = activity;
        this.b = i;
    }

    private void auto() {
        try {
            Activity activity = this.f55a;
            if (Build.VERSION.SDK_INT < 26 || activity.getPackageManager().canRequestPackageInstalls()) {
                UpdChk updChk = new UpdChk(activity, 1);
                updChk.q = true;
                new Thread(updChk).start();
            }
        } catch (Throwable unused) {
        }
    }

    private static int cmp(String str, String str2) {
        try {
            int indexOf = str.indexOf(45);
            if (indexOf >= 0) {
                str = str.substring(0, indexOf);
            }
            int indexOf2 = str2.indexOf(45);
            if (indexOf2 >= 0) {
                str2 = str2.substring(0, indexOf2);
            }
            String[] split = str.split("\\.");
            String[] split2 = str2.split("\\.");
            int i = 0;
            int length = split.length;
            int length2 = split2.length;
            int i2 = length;
            if (i2 < length2) {
                i2 = length2;
            }
            while (i < i2) {
                int parseInt = i < length ? Integer.parseInt(split[i]) : 0;
                int parseInt2 = i < length2 ? Integer.parseInt(split2[i]) : 0;
                if (parseInt != parseInt2) {
                    return parseInt >= parseInt2 ? 1 : -1;
                }
                i++;
            }
            return 0;
        } catch (Exception unused) {
            return 0;
        }
    }

    private void dl() {
        Activity activity;
        int createSession;
        PackageInstaller.Session openSession;
        HttpURLConnection httpURLConnection;
        this.c = null;
        try {
            activity = this.f55a;
            PackageInstaller packageInstaller = activity.getPackageManager().getPackageInstaller();
            createSession = packageInstaller.createSession(new PackageInstaller.SessionParams(1));
            openSession = packageInstaller.openSession(createSession);
            httpURLConnection = (HttpURLConnection) new URL(this.g).openConnection();
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setRequestProperty("User-Agent", "GoggleView-UpdateCheck");
        } catch (Exception unused) {
            this.c = "Download failed. Please check your connection and try again.";
        }
        if (httpURLConnection.getResponseCode() != 200) {
            throw new IOException("HTTP error");
        }
        long contentLength = httpURLConnection.getContentLength();
        InputStream inputStream = httpURLConnection.getInputStream();
        OutputStream openWrite = openSession.openWrite("update.apk", 0L, contentLength);
        byte[] bArr = new byte[32768];
        long j = 0;
        while (true) {
            int read = inputStream.read(bArr);
            if (read < 0) {
                break;
            }
            openWrite.write(bArr, 0, read);
            j += read;
            if (contentLength > 0) {
                this.h.setProgress((int) ((100 * j) / contentLength));
            }
        }
        openSession.fsync(openWrite);
        openWrite.close();
        inputStream.close();
        activity.getApplicationContext().registerReceiver(new UpdRx(), new IntentFilter("mod.goggleview.UPDATE_DONE"), 4);
        Intent intent = new Intent("mod.goggleview.UPDATE_DONE");
        intent.setPackage(activity.getPackageName());
        openSession.commit(PendingIntent.getBroadcast(activity, createSession, intent, 167772160).getIntentSender());
        this.b = 5;
        this.f55a.runOnUiThread(this);
    }

    private String f(String str) {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        httpURLConnection.setConnectTimeout(10000);
        httpURLConnection.setReadTimeout(10000);
        httpURLConnection.setRequestProperty("User-Agent", "GoggleView-UpdateCheck");
        httpURLConnection.setRequestProperty("Accept", "application/json");
        if (httpURLConnection.getResponseCode() != 200) {
            throw new IOException("HTTP error");
        }
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        while (true) {
            String readLine = bufferedReader.readLine();
            if (readLine == null) {
                bufferedReader.close();
                return sb.toString();
            }
            sb.append(readLine);
        }
    }

    private void fin() {
        try {
            ProgressDialog progressDialog = this.h;
            if (progressDialog != null) {
                progressDialog.dismiss();
            }
            String str = this.c;
            if (str != null) {
                Toast.makeText(this.f55a, str, 1).show();
            }
        } catch (Exception unused) {
        }
    }

    private String iv() {
        try {
            Activity activity = this.f55a;
            String str = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
            return str != null ? str.startsWith("v") ? str.substring(1) : str : "0.1.8";
        } catch (Exception unused) {
            return "0.1.8";
        }
    }

    private void n() {
        String f;
        String str;
        int indexOf;
        int i;
        int indexOf2;
        this.e = false;
        this.d = "https://doi.org/10.5281/zenodo.24381321";
        try {
            try {
                f = f("https://zenodo.org/api/records/24381321/versions/latest");
            } catch (Exception e) {
                f = f("https://zenodo.org/api/records/24381321/versions/latest");
            }
            str = null;
            try {
                str = new JSONObject(f).getString("id");
            } catch (Exception unused) {
            }
            indexOf = f.indexOf("GoggleViewR_v");
        } catch (Exception unused2) {
        }
        if (indexOf >= 0 && (indexOf2 = f.indexOf(".apk", (i = indexOf + 13))) >= 0) {
            String substring = f.substring(i, indexOf2);
            if (str != null) {
                this.g = "https://zenodo.org/records/" + str + "/files/GoggleViewR_v" + substring + ".apk?download=1";
            }
            String replace = substring.replace('_', '.');
            String iv = iv();
            int cmp = cmp(replace, iv);
            StringBuilder sb = new StringBuilder();
            if (cmp > 0) {
                sb.append("New version available: v");
                sb.append(replace);
                sb.append("\nInstalled: v");
                sb.append(iv);
                this.e = true;
            } else {
                sb.append("You are up to date.\nInstalled: v");
                sb.append(iv);
                sb.append("\nLatest published: v");
                sb.append(replace);
            }
            this.c = sb.toString();
            if (this.q || this.e) {
                if (this.s || this.e) {
                    this.b = 2;
                    this.f55a.runOnUiThread(this);
                } else {
                    Activity activity = this.f55a;
                    activity.runOnUiThread(new RelNotes(activity));
                    return;
                }
            }
            return;
        }
        this.c = "Could not check for updates.\nPlease check your internet connection and try again.";
        this.e = false;
        if (this.q) {
        }
        if (this.s) {
        }
        this.b = 2;
        this.f55a.runOnUiThread(this);
    }

    private static boolean perm(Activity activity) {
        try {
            if (Build.VERSION.SDK_INT < 26 || activity.getPackageManager().canRequestPackageInstalls()) {
                return false;
            }
            Intent intent = new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + activity.getPackageName()));
            Toast.makeText(activity, "Allow GoggleViewR to install apps, then tap Check Updates again", 1).show();
            activity.startActivity(intent);
            return true;
        } catch (Throwable unused) {
            return false;
        }
    }

    /* JADX WARN: Unreachable blocks removed: 1, instructions: 5 */
    private void u() {
        try {
            AlertDialog.Builder positiveButton = new AlertDialog.Builder(this.f55a).setTitle("Check Updates").setMessage(this.c).setPositiveButton("CLOSE", (DialogInterface.OnClickListener) null);
            if (this.e) {
                positiveButton = positiveButton.setNegativeButton("DOWNLOAD", this);
            }
            boolean z = this.s;
            AlertDialog create = positiveButton.create();
            create.show();
            Button button = create.getButton(-1);
            button.setTextColor(-1);
            Typeface typeface = Typeface.DEFAULT;
            button.setTypeface(typeface, 1);
            Button button2 = create.getButton(-2);
            if (button2 != null) {
                button2.setTypeface(typeface, 1);
            }
            Button button3 = create.getButton(-3);
            if (button3 != null) {
                button3.setTextColor(-4795061);
                button3.setTypeface(typeface, 1);
            }
            Sb.dlg(this.f55a, create);
        } catch (Exception unused) {
        }
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        if (perm(this.f55a)) {
            return;
        }
        String str = this.g;
        try {
            if (str == null) {
                this.f55a.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(this.d)));
                return;
            }
            ProgressDialog progressDialog = new ProgressDialog(this.f55a);
            progressDialog.setMessage("Downloading update...");
            progressDialog.setProgressStyle(1);
            progressDialog.setMax(100);
            progressDialog.setCancelable(false);
            progressDialog.setProgressNumberFormat(null);
            progressDialog.show();
            this.h = progressDialog;
            UpdChk updChk = new UpdChk(this.f55a, 3);
            updChk.g = str;
            updChk.h = progressDialog;
            new Thread(updChk).start();
        } catch (Exception unused) {
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Activity activity = this.f55a;
        if (perm(activity)) {
            return;
        }
        Toast.makeText(activity, "Checking for updates...", 0).show();
        new Thread(new UpdChk(activity, 1)).start();
    }

    @Override // java.lang.Runnable
    public void run() {
        int i = this.b;
        if (i == 1) {
            n();
            return;
        }
        if (i == 8) {
            auto();
            return;
        }
        if (i == 7) {
            UpdChk updChk = new UpdChk(this.f55a, 1);
            updChk.s = true;
            new Thread(updChk).start();
        } else if (i == 3) {
            dl();
        } else if (i == 5) {
            fin();
        } else {
            u();
        }
    }
}
