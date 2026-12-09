package mod.goggleview;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.hardware.usb.UsbAccessory;
import android.hardware.usb.UsbManager;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.text.style.TabStopSpan;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import fi.iki.elonen.NanoHTTPD;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import kotlin.UByte;

/* loaded from: classes3.dex */
public final class GvGogWifi {
    static byte[] buf;
    static volatile int cmd;
    static int n;
    static volatile String res;
    static volatile boolean waiting;

    final class R implements Runnable, View.OnClickListener, DialogInterface.OnClickListener {

        /* renamed from: a, reason: collision with root package name */
        String f38a;
        final Activity act;
        String b;
        int cnt;
        long last;
        final int mode;
        ParcelFileDescriptor pfd;

        R(int i, Activity activity) {
            this.mode = i;
            this.act = activity;
        }

        private void closeFd() {
            ParcelFileDescriptor parcelFileDescriptor = this.pfd;
            if (parcelFileDescriptor != null) {
                try {
                    parcelFileDescriptor.close();
                } catch (Throwable unused) {
                }
            }
        }

        private void dialog() {
            View findViewById;
            Activity activity = this.act;
            AlertDialog show = new AlertDialog.Builder(activity).setTitle("WARNING").setMessage(" ").setPositiveButton("Copy password", (DialogInterface.OnClickListener) null).setNegativeButton("I UNDERSTAND", (DialogInterface.OnClickListener) null).setCancelable(false).show();
            Button button = show.getButton(-1);
            if (button != null) {
                button.setTextColor(-23552);
                R r = new R(5, activity);
                r.b = this.b;
                button.setOnClickListener(r);
            }
            Button button2 = show.getButton(-2);
            if (button2 != null) {
                button2.setTextColor(-1);
            }
            int identifier = show.getContext().getResources().getIdentifier("alertTitle", "id", "android");
            if (identifier != 0) {
                View findViewById2 = show.findViewById(identifier);
                if (findViewById2 instanceof TextView) {
                    TextView textView = (TextView) findViewById2;
                    textView.setTextColor(-47872);
                    textView.setTextAlignment(4);
                    textView.setGravity(17);
                }
            }
            UiUtil.bold(show);
            View findViewById3 = show.findViewById(android.R.id.message);
            if (findViewById3 instanceof TextView) {
                TextView textView2 = (TextView) findViewById3;
                msg(textView2);
                textView2.setBackgroundColor(-16777216);
                int i = (int) (textView2.getResources().getDisplayMetrics().density * 16.0f);
                textView2.setPadding(i, i, i, i);
            }
            int identifier2 = show.getContext().getResources().getIdentifier("contentPanel", "id", "android");
            if (identifier2 == 0 || (findViewById = show.findViewById(identifier2)) == null) {
                return;
            }
            findViewById.setBackgroundColor(-16777216);
        }

        private void msg(TextView textView) {
            TextPaint paint = textView.getPaint();
            int measureText = (int) paint.measureText("Replay Before Loss ");
            int measureText2 = (int) paint.measureText("Password ");
            SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
            spannableStringBuilder.append((CharSequence) "While using Goggles' Share Liveview to Mobile Device via Wi-Fi, some features won't work\n\n");
            GvGogWifi.row(spannableStringBuilder, "Statistics Details", GvGogWifi.col("NONE", -47872), measureText, true);
            GvGogWifi.row(spannableStringBuilder, "WebRTC", GvGogWifi.col("NONE", -47872), measureText, true);
            GvGogWifi.row(spannableStringBuilder, "Map Overlay", GvGogWifi.col("NONE", -47872), measureText, true);
            GvGogWifi.row(spannableStringBuilder, "Replay Before Loss", GvGogWifi.col("POSSIBLE", -11751600), measureText, true);
            spannableStringBuilder.append((CharSequence) "\n");
            GvGogWifi.row(spannableStringBuilder, "SSID", GvGogWifi.nz(this.f38a), measureText2, true);
            GvGogWifi.row(spannableStringBuilder, "Password", GvGogWifi.nz(this.b), measureText2, false);
            textView.setText(spannableStringBuilder);
        }

        private void work() {
            I i;
            Activity activity = this.act;
            try {
                if ((activity instanceof MainActivity) && (i = ((MainActivity) activity).c) != null && i.isOpen()) {
                    String ask = GvGogWifi.ask(i, 7);
                    String ask2 = GvGogWifi.ask(i, 14);
                    if (ask == null && ask2 == null) {
                        GvGogWifi.toast(activity, "The goggles did not answer the Wi-Fi request.");
                        return;
                    }
                    R r = new R(2, activity);
                    r.f38a = ask;
                    r.b = ask2;
                    activity.runOnUiThread(r);
                    return;
                }
                UsbManager usbManager = (UsbManager) activity.getSystemService("usb");
                UsbAccessory[] accessoryList = usbManager.getAccessoryList();
                if (accessoryList == null || accessoryList.length == 0) {
                    GvGogWifi.toast(activity, "Goggles USB accessory not found. Check the USB cable.");
                    return;
                }
                UsbAccessory usbAccessory = accessoryList[0];
                if (!usbManager.hasPermission(usbAccessory)) {
                    GvGogWifi.toast(activity, "No USB permission for the goggles. Replug the cable and allow access.");
                    return;
                }
                ParcelFileDescriptor openAccessory = usbManager.openAccessory(usbAccessory);
                if (openAccessory == null) {
                    GvGogWifi.toast(activity, "Could not open the goggles USB link (already in use?).");
                    return;
                }
                this.pfd = openAccessory;
                R r2 = new R(3, activity);
                r2.pfd = openAccessory;
                Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(r2, 5000L);
                FileDescriptor fileDescriptor = openAccessory.getFileDescriptor();
                FileInputStream fileInputStream = new FileInputStream(fileDescriptor);
                FileOutputStream fileOutputStream = new FileOutputStream(fileDescriptor);
                String query = GvGogWifi.query(fileInputStream, fileOutputStream, 7);
                String query2 = GvGogWifi.query(fileInputStream, fileOutputStream, 14);
                handler.removeCallbacks(r2);
                openAccessory.close();
                R r3 = new R(2, activity);
                r3.f38a = query;
                r3.b = query2;
                activity.runOnUiThread(r3);
            } catch (Throwable th) {
                closeFd();
                GvGogWifi.toast(activity, "Could not read the goggles Wi-Fi settings.");
            }
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            String str = this.b;
            if (str != null) {
                Activity activity = this.act;
                ((ClipboardManager) activity.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("Goggles Wi-Fi password", str));
                Toast.makeText(activity, "Password copied", 0).show();
            }
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (this.mode == 5) {
                onClick(null, 0);
                return;
            }
            if (!((TextView) view).getText().toString().equals("Source: DJI Goggles 3")) {
                this.cnt = 0;
                return;
            }
            long elapsedRealtime = SystemClock.elapsedRealtime();
            if (elapsedRealtime - this.last > 1500) {
                this.cnt = 0;
            }
            this.last = elapsedRealtime;
            int i = this.cnt + 1;
            this.cnt = i;
            if (i >= 5) {
                this.cnt = 0;
                GvGogWifi.start(this.act);
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            int i = this.mode;
            if (i == 1) {
                work();
                return;
            }
            if (i == 2) {
                dialog();
            } else if (i == 3) {
                closeFd();
            } else if (i == 4) {
                Toast.makeText(this.act, this.f38a, 1).show();
            }
        }
    }

    private GvGogWifi() {
    }

    /* JADX WARN: Code restructure failed: missing block: B:8:0x0023, code lost:
    
        r2 = r2 + 1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    static String ask(I i, int i2) {
        res = null;
        n = 0;
        cmd = i2;
        waiting = true;
        int i3 = 0;
        loop0: do {
            i.l(frame(i2), false);
            int i4 = 0;
            while (true) {
                if (res != null) {
                    break loop0;
                }
                Thread.sleep(50L);
                i4++;
                if (i4 >= 30) {
                    break;
                }
            }
        } while (i3 < 2);
        waiting = false;
        return res;
    }

    static CharSequence col(String str, int i) {
        SpannableString spannableString = new SpannableString(str);
        spannableString.setSpan(new ForegroundColorSpan(i), 0, str.length(), 33);
        return spannableString;
    }

    static byte[] frame(int i) {
        byte[] bArr = new byte[13];
        bArr[0] = 85;
        bArr[1] = 13;
        bArr[2] = 4;
        bArr[3] = (byte) DumlProbe.crc8(bArr, 0, 3);
        bArr[4] = 2;
        bArr[5] = 27;
        bArr[7] = (byte) i;
        bArr[8] = 64;
        bArr[9] = 7;
        bArr[10] = (byte) i;
        int crc16 = DumlProbe.crc16(bArr, 0, 11);
        bArr[11] = (byte) crc16;
        bArr[12] = (byte) (crc16 >>> 8);
        return bArr;
    }

    public static void hook(TextView textView, Activity activity) {
        textView.setOnClickListener(new R(0, activity));
    }

    static String nz(String str) {
        return str != null ? str : "?";
    }

    static String query(FileInputStream fileInputStream, FileOutputStream fileOutputStream, int i) {
        String scan;
        fileOutputStream.write(frame(i));
        fileOutputStream.flush();
        byte[] bArr = new byte[NanoHTTPD.HTTPSession.BUFSIZE];
        int i2 = 0;
        byte[] bArr2 = new byte[2048];
        do {
            int read = fileInputStream.read(bArr2);
            if (read < 0) {
                return null;
            }
            int i3 = i2 + read;
            if (i3 > 8192) {
                i2 = 0;
                i3 = read;
            }
            System.arraycopy(bArr2, 0, bArr, i2, read);
            i2 = i3;
            scan = scan(bArr, i2, i);
        } while (scan == null);
        return scan;
    }

    static void row(SpannableStringBuilder spannableStringBuilder, String str, CharSequence charSequence, int i, boolean z) {
        int length = spannableStringBuilder.length();
        spannableStringBuilder.append((CharSequence) str);
        spannableStringBuilder.append("\t: ");
        spannableStringBuilder.append(charSequence);
        if (z) {
            spannableStringBuilder.append("\n");
        }
        spannableStringBuilder.setSpan(new TabStopSpan.Standard(i), length, spannableStringBuilder.length(), 33);
    }

    public static void rx(byte[] bArr, int i) {
        if (waiting) {
            try {
                byte[] bArr2 = buf;
                if (bArr2 == null) {
                    bArr2 = new byte[131072];
                    buf = bArr2;
                }
                int i2 = n;
                int i3 = i2 + i;
                if (i3 > bArr2.length) {
                    i2 = 0;
                    i3 = i;
                }
                if (i <= bArr2.length) {
                    System.arraycopy(bArr, 0, bArr2, i2, i);
                    n = i3;
                    String scan = scan(bArr2, i3, cmd);
                    if (scan != null) {
                        res = scan;
                        waiting = false;
                    }
                }
            } catch (Throwable unused) {
            }
        }
    }

    static String scan(byte[] bArr, int i, int i2) {
        int i3;
        int i4 = 0;
        while (i4 + 13 <= i) {
            if (bArr[i4] == 85 && DumlProbe.crc8(bArr, i4, 3) == (bArr[i4 + 3] & UByte.MAX_VALUE) && (i3 = ((bArr[i4 + 2] & 3) << 8) | (bArr[i4 + 1] & 255)) >= 13) {
                int i5 = i4 + i3;
                if (i5 > i) {
                    return null;
                }
                if (DumlProbe.crc16(bArr, i4, i3 - 2) == ((bArr[i5 - 2] & UByte.MAX_VALUE) | ((bArr[i5 - 1] & UByte.MAX_VALUE) << 8))) {
                    if ((bArr[i4 + 8] & 128) != 0 && bArr[i4 + 9] == 7 && bArr[i4 + 10] == i2) {
                        int i6 = i4 + 11;
                        int i7 = i3 - 13;
                        if (i7 < 2 || bArr[i6] != 0) {
                            return "(unavailable)";
                        }
                        int i8 = bArr[i6 + 1] & 255;
                        int i9 = i7 - 2;
                        if (i8 > i9) {
                            i8 = i9;
                        }
                        return new String(bArr, i6 + 2, i8, "UTF-8");
                    }
                    i4 += i3;
                }
            }
            i4++;
        }
        return null;
    }

    public static void start(Activity activity) {
        new Thread(new R(1, activity)).start();
    }

    static void toast(Activity activity, String str) {
        R r = new R(4, activity);
        r.f38a = str;
        activity.runOnUiThread(r);
    }
}
