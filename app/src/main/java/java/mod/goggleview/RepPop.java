package mod.goggleview;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes3.dex */
public final class RepPop {
    private static final int MATCH = -1;
    private static final int ORANGE = -23296;
    private static final int WRAP = -2;
    private static volatile Dialog cur;
    private static int lastX = Integer.MIN_VALUE;
    private static int lastY = Integer.MIN_VALUE;
    private static int lastW = -1;
    private static int lastH = -1;

    class Sk implements View.OnTouchListener, View.OnLayoutChangeListener {
        Sk() {
        }

        @Override // android.view.View.OnLayoutChangeListener
        public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
            try {
                view.setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, i3 - i, i4 - i2)));
            } catch (Throwable th) {
            }
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            ViewParent parent;
            if (motionEvent.getActionMasked() != 0 || (parent = view.getParent()) == null) {
                return false;
            }
            parent.requestDisallowInterceptTouchEvent(true);
            return false;
        }
    }

    public static void exitCleanNow(Context context) {
        try {
            Context applicationContext = context.getApplicationContext();
            if (applicationContext == null) {
                applicationContext = context;
            }
            GvRec.purgeOnExit(applicationContext);
            WaitFeed.pruneOnExit(applicationContext);
            if (gvSaved(applicationContext)) {
                return;
            }
            DumlProbe.clear();
            PhoneLoc.clear();
            RblDl.reset();
            new AnonymousClass4(applicationContext).run();
        } catch (Throwable unused) {
        }
    }

    static boolean gvSaved(Context context) {
        try {
            String string = context.getSharedPreferences("goggleview_prefs", 0).getString("saved_map", "");
            if (string != null) {
                return string.length() > 0;
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static void wipe(Context context) {
        try {
            delDeep(new File(context.getFilesDir(), "gvrec"), false);
        } catch (Throwable unused) {
        }
        try {
            delDeep(context.getCodeCacheDir(), false);
        } catch (Throwable unused2) {
        }
    }

    private RepPop() {
    }

    public static void closeAll() {
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: mod.goggleview.RepPop.1
            @Override // java.lang.Runnable
            public void run() {
                Dialog dialog = RepPop.cur;
                Dialog unused = RepPop.cur = null;
                if (dialog != null) {
                    try {
                        if (dialog.isShowing()) {
                            dialog.dismiss();
                        }
                    } catch (Throwable th) {
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dp(Activity activity, int i) {
        return (int) ((i * activity.getResources().getDisplayMetrics().density) + 0.5f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String fmt(int i) {
        if (i < 0) {
            i = 0;
        }
        int i2 = i / 1000;
        return (i2 / 60) + ":" + (i2 % 60 < 10 ? "0" : "") + (i2 % 60);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clamp(int i, int i2, int i3) {
        int i4 = i3 < i2 ? i2 : i3;
        return i < i2 ? i2 : i > i4 ? i4 : i;
    }

    static final class Ico extends View {
        int mode;
        final Paint p;

        Ico(Activity activity, int i) {
            super(activity);
            this.p = new Paint(1);
            this.mode = i;
        }

        void setMode(int i) {
            if (this.mode != i) {
                this.mode = i;
                invalidate();
            }
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float width = getWidth();
            float height = getHeight();
            if (this.mode == 3) {
                this.p.setColor(RepPop.ORANGE);
                this.p.setStyle(Paint.Style.STROKE);
                this.p.setStrokeCap(Paint.Cap.ROUND);
                this.p.setStrokeWidth(Math.max(2.0f, 0.08f * width));
                float f = width * 0.18f;
                float f2 = width * 0.22f;
                for (int i = 1; i <= 3; i++) {
                    canvas.drawLine(width - f, (height - f) - (i * f2), (width - f) - (i * f2), height - f, this.p);
                }
                return;
            }
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(-1);
            float min = Math.min(width, height) * 0.3f;
            float f3 = width / 2.0f;
            float f4 = height / 2.0f;
            if (this.mode == 0) {
                Path path = new Path();
                path.moveTo(f3 - (min * 0.7f), f4 - min);
                path.lineTo((1.0f * min) + f3, f4);
                path.lineTo(f3 - (min * 0.7f), f4 + min);
                path.close();
                canvas.drawPath(path, this.p);
                return;
            }
            canvas.drawRect(f3 - (min * 0.9f), f4 - min, f3 - (min * 0.2f), f4 + min, this.p);
            canvas.drawRect(f3 + (min * 0.2f), f4 - min, f3 + (min * 0.9f), f4 + min, this.p);
        }
    }

    static final class St {
        boolean done;
        int dur;
        float dx;
        float dy;
        boolean err;
        Handler h = new Handler(Looper.getMainLooper());
        boolean moved;
        MediaPlayer mp;
        boolean seeking;
        int sh0;
        int sw0;
        int sx;
        int sy;
        Runnable tick;
        boolean was;

        static void seek(St st, VideoView videoView, int i) {
            try {
                MediaPlayer mediaPlayer = st.mp;
                if (mediaPlayer != null) {
                    mediaPlayer.seekTo(i, 3);
                } else {
                    videoView.seekTo(i);
                }
            } catch (Throwable th) {
                try {
                    videoView.seekTo(i);
                } catch (Throwable unused) {
                }
            }
        }

        St() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int scrW(Activity activity) {
        int i = 0;
        try {
            i = activity.getWindow().getDecorView().getWidth();
        } catch (Throwable th) {
        }
        return i > 0 ? i : activity.getResources().getDisplayMetrics().widthPixels;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int scrH(Activity activity) {
        int i = 0;
        try {
            i = activity.getWindow().getDecorView().getHeight();
        } catch (Throwable th) {
        }
        return i > 0 ? i : activity.getResources().getDisplayMetrics().heightPixels;
    }

    private static void toast(final Context context, final String str) {
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: mod.goggleview.RepPop.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Toast.makeText(context.getApplicationContext(), str, 1).show();
                } catch (Throwable th) {
                }
            }
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static void export(Context context, File file, long j) {
        Throwable th;
        InputStream inputStream;
        FileInputStream fileInputStream;
        OutputStream outputStream = null;
        OutputStream outputStream2 = null;
        Object[] objArr = 0;
        try {
            if (file != null) {
                try {
                    if (file.exists() && file.length() > 0 && file.lastModified() >= j - 2000) {
                        String str = "GoggleView_replay_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".mp4";
                        if (Build.VERSION.SDK_INT >= 29) {
                            ContentValues contentValues = new ContentValues();
                            contentValues.put("_display_name", str);
                            contentValues.put("mime_type", "video/mp4");
                            contentValues.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
                            Uri insert = context.getContentResolver().insert(Uri.parse("content://media/external/downloads"), contentValues);
                            if (insert == null) {
                                throw new IOException("insert failed");
                            }
                            outputStream2 = context.getContentResolver().openOutputStream(insert);
                        } else {
                            File externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            externalStoragePublicDirectory.mkdirs();
                            outputStream2 = new FileOutputStream(new File(externalStoragePublicDirectory, str));
                        }
                        try {
                            fileInputStream = new FileInputStream(file);
                            try {
                                byte[] bArr = new byte[65536];
                                while (true) {
                                    int read = fileInputStream.read(bArr);
                                    if (read <= 0) {
                                        break;
                                    } else {
                                        outputStream2.write(bArr, 0, read);
                                    }
                                }
                                outputStream2.flush();
                                toast(context, "Replay saved to Downloads: " + str);
                                RblDl.saved(context);
                                if (fileInputStream != null) {
                                    try {
                                        fileInputStream.close();
                                    } catch (Throwable th2) {
                                    }
                                }
                                if (outputStream2 != null) {
                                    try {
                                        outputStream2.close();
                                        return;
                                    } catch (Throwable th3) {
                                        return;
                                    }
                                }
                                return;
                            } catch (Throwable th4) {
                                toast(context, "Could not save replay to Downloads");
                                if (fileInputStream != null) {
                                    try {
                                        fileInputStream.close();
                                    } catch (Throwable th5) {
                                    }
                                }
                                if (outputStream2 != null) {
                                    try {
                                        outputStream2.close();
                                        return;
                                    } catch (Throwable th6) {
                                        return;
                                    }
                                }
                                return;
                            }
                        } catch (Throwable th7) {
                            th = th7;
                            inputStream = null;
                            if (inputStream != null) {
                                try {
                                    inputStream.close();
                                } catch (Throwable th8) {
                                }
                            }
                            if (outputStream2 == null) {
                                throw th;
                            }
                            try {
                                outputStream2.close();
                                throw th;
                            } catch (Throwable th9) {
                                throw th;
                            }
                        }
                    }
                } catch (Throwable th10) {
                    th = th10;
                    inputStream = null;
                    outputStream2 = null;
                }
            }
            if (0 != 0) {
                try {
                    (objArr == true ? 1 : 0).close();
                } catch (Throwable th11) {
                }
            }
            if (0 != 0) {
                try {
                    outputStream.close();
                } catch (Throwable th12) {
                }
            }
        } catch (Throwable th13) {
            th = th13;
            inputStream = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void delDeep(File file, boolean z) {
        try {
            File[] listFiles = file.listFiles();
            if (listFiles != null) {
                for (File file2 : listFiles) {
                    delDeep(file2, true);
                }
            }
            if (z) {
                file.delete();
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void trunc(File file) {
        try {
            if (!file.exists() || file.length() <= 0) {
                return;
            }
            new FileOutputStream(file, false).close();
        } catch (Throwable th) {
        }
    }

    public static void cleanup(Context context) {
        try {
            File[] listFiles = new File(context.getFilesDir(), "gvrec").listFiles();
            if (listFiles != null) {
                for (File file : listFiles) {
                    if (!file.getName().startsWith("seg")) {
                        delDeep(file, true);
                    }
                }
            }
        } catch (Throwable th) {
        }
        try {
            delDeep(context.getCacheDir(), false);
        } catch (Throwable th2) {
        }
        try {
            File externalCacheDir = context.getExternalCacheDir();
            if (externalCacheDir != null) {
                delDeep(externalCacheDir, false);
            }
        } catch (Throwable th3) {
        }
        trunc(new File(context.getFilesDir(), "gv_probe.log"));
        trunc(new File(context.getFilesDir(), "gv_session.log"));
        try {
            Field declaredField = Class.forName("mod.goggleview.GvMap").getDeclaredField("v");
            declaredField.setAccessible(true);
            final Object obj = declaredField.get(null);
            if (obj instanceof WebView) {
                ((WebView) obj).post(new Runnable() { // from class: mod.goggleview.RepPop.3
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            ((WebView) obj).clearCache(true);
                        } catch (Throwable th4) {
                        }
                    }
                });
            }
        } catch (Throwable th4) {
        }
        closeAll();
    }

    /* renamed from: mod.goggleview.RepPop$4, reason: invalid class name */
    class AnonymousClass4 implements Runnable {
        final /* synthetic */ Context val$c;

        private static void w(File file, String str) {
            try {
                RepPop.delDeep(new File(file, str), true);
            } catch (Throwable th) {
            }
        }

        private static void x(Context context) {
            try {
                RepPop.delDeep(context.getCodeCacheDir(), false);
                File dir = context.getDir("webview", 0);
                w(dir, "GPUCache");
                w(dir, "ShaderCache");
                w(dir, "Default/GPUCache");
                w(dir, "Default/Code Cache");
                w(dir, "Default/Cache");
            } catch (Throwable th) {
            }
        }

        AnonymousClass4(Context context) {
            this.val$c = context;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                RepPop.delDeep(this.val$c.getCacheDir(), false);
            } catch (Throwable th) {
            }
            try {
                File externalCacheDir = this.val$c.getExternalCacheDir();
                if (externalCacheDir != null) {
                    RepPop.delDeep(externalCacheDir, false);
                }
            } catch (Throwable th2) {
            }
            try {
                File file = new File(new File(this.val$c.getFilesDir(), "gvrec"), "clip_tmp.mp4");
                if (file.exists() && System.currentTimeMillis() - file.lastModified() > 60000) {
                    file.delete();
                }
            } catch (Throwable th3) {
            }
            RepPop.trunc(new File(this.val$c.getFilesDir(), "gv_probe.log"));
            RepPop.trunc(new File(this.val$c.getFilesDir(), "gv_session.log"));
            x(this.val$c);
        }
    }

    public static void exitClean(Context context) {
        if (context.getApplicationContext() != null) {
            context = context.getApplicationContext();
        }
        GvRec.purgeOnExit(context);
        WaitFeed.pruneOnExit(context);
        if (!gvSaved(context)) {
            DumlProbe.clear();
            PhoneLoc.clear();
            RblDl.reset();
            new Thread(new AnonymousClass4(context)).start();
        }
    }

    public static Dialog make(final Activity activity, File file) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(1);
        final St st = new St();
        final int scaledTouchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        FrameLayout frameLayout = new FrameLayout(activity);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-16777216);
        gradientDrawable.setStroke(dp(activity, 2), ORANGE);
        gradientDrawable.setCornerRadius(dp(activity, 4));
        frameLayout.setBackgroundDrawable(gradientDrawable);
        frameLayout.setPadding(dp(activity, 2), dp(activity, 2), dp(activity, 2), dp(activity, 2));
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackgroundColor(-14803426);
        TextView textView = new TextView(activity);
        textView.setText("REPLAY BEFORE LOSS");
        textView.setTextColor(ORANGE);
        textView.setTextSize(14.0f);
        textView.setTypeface(textView.getTypeface(), 1);
        textView.setSingleLine(true);
        textView.setPadding(dp(activity, 8), 0, 0, 0);
        textView.setGravity(16);
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -1, 1.0f));
        TextView textView2 = new TextView(activity);
        textView2.setText("✕");
        textView2.setTextColor(-1);
        textView2.setTextSize(18.0f);
        textView2.setGravity(17);
        linearLayout2.addView(textView2, new LinearLayout.LayoutParams(dp(activity, 44), -1));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, dp(activity, 32)));
        final FrameLayout frameLayout2 = new FrameLayout(activity);
        final VideoView videoView = new VideoView(activity);
        frameLayout2.addView(videoView, new FrameLayout.LayoutParams(-1, -1, 17));
        final TextView textView3 = new TextView(activity);
        textView3.setText("Tap to replay");
        textView3.setTextColor(-1);
        textView3.setTextSize(13.0f);
        textView3.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
        textView3.setBackgroundColor(-1728053248);
        textView3.setVisibility(8);
        frameLayout2.addView(textView3, new FrameLayout.LayoutParams(WRAP, WRAP, 17));
        linearLayout.addView(frameLayout2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout3 = new LinearLayout(activity);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout3.setBackgroundColor(-14803426);
        linearLayout3.setPadding(dp(activity, 2), 0, dp(activity, 26), 0);
        final Ico ico = new Ico(activity, 0);
        linearLayout3.addView(ico, new LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 36)));
        final SeekBar seekBar = new SeekBar(activity);
        seekBar.setMax(1);
        try {
            seekBar.setProgressTintList(ColorStateList.valueOf(ORANGE));
            seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(-8947849));
            seekBar.setThumbTintList(ColorStateList.valueOf(ORANGE));
        } catch (Throwable th) {
        }
        linearLayout3.addView(seekBar, new LinearLayout.LayoutParams(0, -1, 1.0f));
        final TextView textView4 = new TextView(activity);
        textView4.setText("0:00 / 0:00");
        textView4.setTextColor(-1);
        textView4.setTextSize(11.0f);
        textView4.setSingleLine(true);
        textView4.setPadding(dp(activity, 4), 0, dp(activity, 2), 0);
        linearLayout3.addView(textView4, new LinearLayout.LayoutParams(WRAP, -1));
        linearLayout.addView(linearLayout3, new LinearLayout.LayoutParams(-1, dp(activity, 40)));
        textView4.setGravity(16);
        Ico ico2 = new Ico(activity, 3);
        frameLayout.addView(ico2, new FrameLayout.LayoutParams(dp(activity, 32), dp(activity, 32), 85));
        final Runnable runnable = new Runnable() { // from class: mod.goggleview.RepPop.5
            @Override // java.lang.Runnable
            public void run() {
                if (!St.this.err) {
                    if (St.this.done || textView3.getVisibility() == 0) {
                        St.this.done = false;
                        textView3.setVisibility(8);
                        videoView.seekTo(0);
                        videoView.start();
                        ico.setMode(1);
                        return;
                    }
                    if (videoView.isPlaying()) {
                        videoView.pause();
                        ico.setMode(0);
                    } else {
                        videoView.start();
                        ico.setMode(1);
                    }
                }
            }
        };
        ico.setOnClickListener(new View.OnClickListener() { // from class: mod.goggleview.RepPop.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
            }
        });
        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: mod.goggleview.RepPop.7
            @Override // android.media.MediaPlayer.OnPreparedListener
            public void onPrepared(MediaPlayer mediaPlayer) {
                St.this.mp = mediaPlayer;
                St.this.done = false;
                St.this.err = false;
                int duration = videoView.getDuration();
                St st2 = St.this;
                if (duration <= 0) {
                    duration = 0;
                }
                st2.dur = duration;
                seekBar.setMax(Math.max(1, St.this.dur));
                textView3.setVisibility(8);
                videoView.start();
                ico.setMode(1);
            }
        });
        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: mod.goggleview.RepPop.8
            @Override // android.media.MediaPlayer.OnCompletionListener
            public void onCompletion(MediaPlayer mediaPlayer) {
                St.this.done = true;
                textView3.setText("Tap to replay");
                textView3.setVisibility(0);
                ico.setMode(0);
                seekBar.setProgress(seekBar.getMax());
            }
        });
        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: mod.goggleview.RepPop.9
            @Override // android.media.MediaPlayer.OnErrorListener
            public boolean onError(MediaPlayer mediaPlayer, int i, int i2) {
                St.this.err = true;
                textView3.setText("Cannot play clip");
                textView3.setVisibility(0);
                ico.setMode(0);
                return true;
            }
        });
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: mod.goggleview.RepPop.10
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i, boolean z) {
                if (z && !St.this.err) {
                    St.seek(St.this, videoView, i);
                }
                textView4.setText(RepPop.fmt(i) + " / " + RepPop.fmt(St.this.dur));
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
                St.this.seeking = true;
                St.this.was = false;
                try {
                    St.this.was = videoView.isPlaying();
                    if (St.this.was) {
                        videoView.pause();
                    }
                } catch (Throwable th2) {
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
                St.this.seeking = false;
                if (!St.this.err) {
                    St.this.done = false;
                    textView3.setVisibility(8);
                    St.seek(St.this, videoView, seekBar2.getProgress());
                    if (St.this.was) {
                        videoView.start();
                        ico.setMode(1);
                    } else {
                        ico.setMode(0);
                    }
                }
            }
        });
        Sk sk = new Sk();
        seekBar.setOnTouchListener(sk);
        seekBar.addOnLayoutChangeListener(sk);
        View.OnTouchListener onTouchListener = new View.OnTouchListener() { // from class: mod.goggleview.RepPop.11
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                Window window = dialog.getWindow();
                if (window == null) {
                    return false;
                }
                WindowManager.LayoutParams attributes = window.getAttributes();
                switch (motionEvent.getActionMasked()) {
                    case 0:
                        st.dx = motionEvent.getRawX();
                        st.dy = motionEvent.getRawY();
                        st.sx = attributes.x;
                        st.sy = attributes.y;
                        st.moved = false;
                        return true;
                    case 1:
                        if (!st.moved && view == frameLayout2) {
                            runnable.run();
                        }
                        return true;
                    case 2:
                        float rawX = motionEvent.getRawX() - st.dx;
                        float rawY = motionEvent.getRawY() - st.dy;
                        if (!st.moved && Math.abs(rawX) < scaledTouchSlop && Math.abs(rawY) < scaledTouchSlop) {
                            return true;
                        }
                        st.moved = true;
                        int dp = RepPop.dp(activity, 56);
                        attributes.x = RepPop.clamp((int) (rawX + st.sx), dp - attributes.width, RepPop.scrW(activity) - dp);
                        attributes.y = RepPop.clamp((int) (st.sy + rawY), 0, RepPop.scrH(activity) - RepPop.dp(activity, 32));
                        window.setAttributes(attributes);
                        int unused = RepPop.lastX = attributes.x;
                        int unused2 = RepPop.lastY = attributes.y;
                        return true;
                    case 3:
                        return true;
                    default:
                        return true;
                }
            }
        };
        linearLayout2.setOnTouchListener(onTouchListener);
        frameLayout2.setOnTouchListener(onTouchListener);
        ico2.setOnTouchListener(new View.OnTouchListener() { // from class: mod.goggleview.RepPop.12
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                Window window = dialog.getWindow();
                if (window == null) {
                    return false;
                }
                WindowManager.LayoutParams attributes = window.getAttributes();
                switch (motionEvent.getActionMasked()) {
                    case 0:
                        st.dx = motionEvent.getRawX();
                        st.dy = motionEvent.getRawY();
                        st.sw0 = attributes.width;
                        st.sh0 = attributes.height;
                        break;
                    case 2:
                        int dp = RepPop.dp(activity, 230);
                        int dp2 = RepPop.dp(activity, 150);
                        int rawX = (int) (st.sw0 + (motionEvent.getRawX() - st.dx));
                        int rawY = (int) (st.sh0 + (motionEvent.getRawY() - st.dy));
                        attributes.width = RepPop.clamp(rawX, dp, Math.max(dp, RepPop.scrW(activity) - attributes.x));
                        attributes.height = RepPop.clamp(rawY, dp2, Math.max(dp2, RepPop.scrH(activity) - attributes.y));
                        window.setAttributes(attributes);
                        int unused = RepPop.lastW = attributes.width;
                        int unused2 = RepPop.lastH = attributes.height;
                        break;
                }
                return true;
            }
        });
        textView2.setOnClickListener(new View.OnClickListener() { // from class: mod.goggleview.RepPop.13
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    videoView.stopPlayback();
                } catch (Throwable th2) {
                }
                dialog.dismiss();
            }
        });
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: mod.goggleview.RepPop.14
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                try {
                    videoView.stopPlayback();
                } catch (Throwable th2) {
                }
                if (st.tick != null) {
                    st.h.removeCallbacks(st.tick);
                }
            }
        });
        st.tick = new Runnable() { // from class: mod.goggleview.RepPop.15
            @Override // java.lang.Runnable
            public void run() {
                if (dialog.isShowing()) {
                    if (!st.seeking && !st.err) {
                        try {
                            int currentPosition = videoView.getCurrentPosition();
                            if (currentPosition > seekBar.getMax()) {
                                currentPosition = seekBar.getMax();
                            }
                            seekBar.setProgress(currentPosition);
                        } catch (Throwable th2) {
                        }
                    }
                    st.h.postDelayed(this, 200L);
                }
            }
        };
        dialog.setContentView(frameLayout);
        dialog.setCanceledOnTouchOutside(false);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.clearFlags(2);
            window.setFlags(40, 40);
        }
        videoView.setVideoPath(file.getAbsolutePath());
        dialog.show();
        if (window != null) {
            int scrW = scrW(activity);
            int scrH = scrH(activity);
            int dp = dp(activity, 230);
            int dp2 = dp(activity, 150);
            int min = lastW > 0 ? lastW : Math.min(dp(activity, 420), scrW - dp(activity, 24));
            int min2 = lastH > 0 ? lastH : Math.min(dp(activity, 300), scrH - dp(activity, 24));
            int clamp = clamp(min, dp, Math.max(dp, scrW));
            int clamp2 = clamp(min2, dp2, Math.max(dp2, scrH));
            int i = lastX != Integer.MIN_VALUE ? lastX : (scrW - clamp) / 2;
            int i2 = lastY != Integer.MIN_VALUE ? lastY : (scrH - clamp2) / 2;
            int dp3 = dp(activity, 56);
            int clamp3 = clamp(i, dp3 - clamp, scrW - dp3);
            int clamp4 = clamp(i2, 0, scrH - dp(activity, 32));
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.gravity = 51;
            attributes.x = clamp3;
            attributes.y = clamp4;
            attributes.width = clamp;
            attributes.height = clamp2;
            attributes.dimAmount = 0.0f;
            window.setAttributes(attributes);
            try {
                window.getDecorView().setSystemUiVisibility(activity.getWindow().getDecorView().getSystemUiVisibility());
            } catch (Throwable th2) {
            }
            window.clearFlags(8);
        }
        st.h.postDelayed(st.tick, 200L);
        cur = dialog;
        return dialog;
    }
}
