package mod.goggleview;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/* loaded from: classes3.dex */
public final class WaitFeed {
    static MainActivity act;
    static Bitmap bmp;
    static FrameLayout ov;
    static int ovMode;
    static TextView tv;

    final class C implements View.OnClickListener {

        /* renamed from: a, reason: collision with root package name */
        final Activity f57a;
        final Dialog d;
        final int w;

        C(Activity activity, Dialog dialog, int i) {
            this.f57a = activity;
            this.d = dialog;
            this.w = i;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            try {
                this.d.dismiss();
                int i = this.w;
                Activity activity = this.f57a;
                if (i == 0) {
                    WaitFeed.set(activity, i);
                    WaitFeed.show(activity);
                } else {
                    Intent intent = new Intent(activity, (Class<?>) WaitPick.class);
                    intent.putExtra("kind", i);
                    activity.startActivity(intent);
                }
            } catch (Throwable th) {
            }
        }
    }

    final class P implements MediaPlayer.OnPreparedListener, MediaPlayer.OnErrorListener {
        P() {
        }

        @Override // android.media.MediaPlayer.OnErrorListener
        public boolean onError(MediaPlayer mediaPlayer, int i, int i2) {
            return true;
        }

        @Override // android.media.MediaPlayer.OnPreparedListener
        public void onPrepared(MediaPlayer mediaPlayer) {
            mediaPlayer.setLooping(true);
            mediaPlayer.setVolume(0.0f, 0.0f);
        }
    }

    final class R implements Runnable {
        Context ctx;
        int kind;
        boolean ok;
        int op;
        Uri uri;

        R(int i, Context context, Uri uri, int i2) {
            this.op = i;
            this.ctx = context;
            this.uri = uri;
            this.kind = i2;
        }

        @Override // java.lang.Runnable
        public void run() {
            MainActivity mainActivity;
            int i = this.op;
            if (i == 0) {
                TextView textView = WaitFeed.tv;
                if (textView != null) {
                    WaitFeed.sync(textView, textView.getVisibility());
                    return;
                }
                return;
            }
            if (i == 1) {
                int i2 = this.kind;
                Context context = this.ctx;
                Uri uri = this.uri;
                boolean importLogo = i2 == 1 ? WaitFeed.importLogo(context, uri) : WaitFeed.importVideo(context, uri);
                R r = new R(2, context, uri, i2);
                r.ok = importLogo;
                new Handler(Looper.getMainLooper()).post(r);
                return;
            }
            WaitPick waitPick = WaitPick.cur;
            if (waitPick != null) {
                waitPick.finish();
                WaitPick.cur = null;
            }
            boolean z = this.ok;
            Context context2 = this.ctx;
            if (!z) {
                Toast.makeText(context2, "Could not load that file", 1).show();
                return;
            }
            int i3 = this.kind;
            WaitFeed.set(context2, i3);
            if (i3 != 1 || (mainActivity = WaitFeed.act) == null) {
                return;
            }
            WaitFeed.show(mainActivity);
        }
    }

    final class S implements SeekBar.OnSeekBarChangeListener {
        final Context c;
        final Dialog d;
        float dm;
        final View r;
        final TextView t;

        S(Context context, TextView textView, Dialog dialog, View view) {
            this.c = context;
            this.t = textView;
            this.d = dialog;
            this.r = view;
        }

        private void fade(boolean z) {
            float f;
            int i;
            View findViewById;
            View findViewById2;
            try {
                Dialog dialog = this.d;
                if (z) {
                    f = 0.4f;
                    i = 102;
                } else {
                    f = 1.0f;
                    i = 255;
                }
                View view = this.r;
                if (view != null) {
                    view.setAlpha(f);
                }
                Resources resources = this.c.getResources();
                int identifier = resources.getIdentifier("topPanel", "id", "android");
                if (identifier != 0 && (findViewById2 = dialog.findViewById(identifier)) != null) {
                    findViewById2.setAlpha(f);
                }
                int identifier2 = resources.getIdentifier("buttonPanel", "id", "android");
                if (identifier2 != 0 && (findViewById = dialog.findViewById(identifier2)) != null) {
                    findViewById.setAlpha(f);
                }
                Window window = dialog.getWindow();
                Drawable background = window.getDecorView().getBackground();
                if (background != null) {
                    background.mutate().setAlpha(i);
                }
                if (!z) {
                    window.setDimAmount(this.dm);
                } else {
                    this.dm = window.getAttributes().dimAmount;
                    window.setDimAmount(0.0f);
                }
            } catch (Throwable unused) {
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
            int i2 = i + 10;
            TextView textView = this.t;
            if (textView != null) {
                textView.setText(WaitFeed.sizeLabel(i2));
            }
            if (z) {
                SharedPreferences.Editor edit = this.c.getSharedPreferences("goggleview_prefs", 0).edit();
                edit.putInt("wait_logo_pct", i2);
                edit.apply();
                WaitFeed.applyScale(i2);
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
            fade(true);
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
            fade(false);
        }
    }

    static void applyScale(int i) {
        try {
            FrameLayout frameLayout = ov;
            if (frameLayout != null) {
                View childAt = frameLayout.getChildAt(0);
                if (childAt instanceof ImageView) {
                    float f = i / 100.0f;
                    childAt.setScaleX(f);
                    childAt.setScaleY(f);
                }
            }
        } catch (Throwable unused) {
        }
    }

    static void buildExtras(Activity activity, LinearLayout linearLayout, int i, Dialog dialog) {
        if (i != 0) {
            SharedPreferences sharedPreferences = activity.getSharedPreferences("goggleview_prefs", 0);
            if (i == 1) {
                int i2 = sharedPreferences.getInt("wait_logo_pct", 100);
                if (i2 < 10) {
                    i2 = 10;
                }
                if (i2 > 100) {
                    i2 = 100;
                }
                TextView textView = new TextView(activity);
                textView.setText(sizeLabel(i2));
                dp(activity, 8);
                SeekBar seekBar = new SeekBar(activity);
                seekBar.setMax(90);
                seekBar.setProgress(i2 - 10);
                seekBar.setOnSeekBarChangeListener(new S(activity, textView, dialog, linearLayout.getChildAt(0)));
                ColorStateList valueOf = ColorStateList.valueOf(-23552);
                seekBar.setProgressTintList(valueOf);
                seekBar.setThumbTintList(valueOf);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.topMargin = dp(activity, 14);
                linearLayout.addView(seekBar, layoutParams);
                textView.setPadding(seekBar.getPaddingLeft(), dp(activity, 4), 0, 0);
                linearLayout.addView(textView);
            }
        }
    }

    static void clearMedia(Context context) {
        try {
            File filesDir = context.getFilesDir();
            String[] strArr = {"wait_logo.png", "wait_video.mp4", "wait_video.tmp"};
            for (int i = 0; i < 3; i++) {
                new File(filesDir, strArr[i]).delete();
            }
            bmp = null;
        } catch (Throwable unused) {
        }
    }

    static int dp(Context context, int i) {
        return (int) ((context.getResources().getDisplayMetrics().density * i) + 0.5f);
    }

    static boolean importLogo(Context context, Uri uri) {
        int i;
        int i2;
        try {
            ContentResolver contentResolver = context.getContentResolver();
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            InputStream openInputStream = contentResolver.openInputStream(uri);
            BitmapFactory.decodeStream(openInputStream, null, options);
            openInputStream.close();
            int i3 = options.outWidth;
            int i4 = options.outHeight;
            if (i3 <= 0 || i4 <= 0) {
                return false;
            }
            int i5 = 1;
            while (true) {
                if (i3 / i5 <= 3840 && i4 / i5 <= 2160) {
                    break;
                }
                i5 *= 2;
            }
            options.inJustDecodeBounds = false;
            options.inSampleSize = i5;
            InputStream openInputStream2 = contentResolver.openInputStream(uri);
            Bitmap decodeStream = BitmapFactory.decodeStream(openInputStream2, null, options);
            openInputStream2.close();
            if (decodeStream == null) {
                return false;
            }
            int width = decodeStream.getWidth();
            int height = decodeStream.getHeight();
            if (width > 1920 || height > 1080) {
                int i6 = width * 1080;
                int i7 = height * 1920;
                if (i6 > i7) {
                    i = 1920;
                    i2 = i7 / width;
                } else {
                    i = i6 / height;
                    i2 = 1080;
                }
                if (i <= 0) {
                    i = 1;
                }
                if (i2 <= 0) {
                    i2 = 1;
                }
                decodeStream = Bitmap.createScaledBitmap(decodeStream, i, i2, true);
            }
            FileOutputStream fileOutputStream = new FileOutputStream(new File(context.getFilesDir(), "wait_logo.png"));
            decodeStream.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
            fileOutputStream.close();
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    static boolean importVideo(Context context, Uri uri) {
        try {
            InputStream openInputStream = context.getContentResolver().openInputStream(uri);
            File file = new File(context.getFilesDir(), "wait_video.tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            byte[] bArr = new byte[16384];
            while (true) {
                int read = openInputStream.read(bArr);
                if (read < 0) {
                    fileOutputStream.close();
                    openInputStream.close();
                    File file2 = new File(context.getFilesDir(), "wait_video.mp4");
                    file2.delete();
                    return file.renameTo(file2);
                }
                fileOutputStream.write(bArr, 0, read);
            }
        } catch (Throwable th) {
            return false;
        }
    }

    static FrameLayout make(Context context, int i) {
        try {
            FrameLayout frameLayout = new FrameLayout(context);
            frameLayout.setBackgroundColor(-16777216);
            File filesDir = context.getFilesDir();
            if (i != 1) {
                File file = new File(filesDir, "wait_video.mp4");
                VideoView videoView = new VideoView(context);
                videoView.setZOrderMediaOverlay(true);
                frameLayout.addView(videoView, new FrameLayout.LayoutParams(-1, -1, 17));
                P p = new P();
                videoView.setOnPreparedListener(p);
                videoView.setOnErrorListener(p);
                videoView.setVideoPath(file.getAbsolutePath());
                videoView.start();
                return frameLayout;
            }
            File file2 = new File(filesDir, "wait_logo.png");
            Bitmap bitmap = bmp;
            if (bitmap == null) {
                bitmap = BitmapFactory.decodeFile(file2.getAbsolutePath());
                bmp = bitmap;
            }
            if (bitmap == null) {
                return null;
            }
            ImageView imageView = new ImageView(context);
            imageView.setImageBitmap(bitmap);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            frameLayout.addView(imageView, new FrameLayout.LayoutParams(-1, -1));
            float min = Math.min(context.getSharedPreferences("goggleview_prefs", 0).getInt("wait_logo_pct", 100), 100) / 100.0f;
            imageView.setScaleX(min);
            imageView.setScaleY(min);
            return frameLayout;
        } catch (Throwable th) {
            return null;
        }
    }

    static int mode(Context context) {
        String str;
        context.getSharedPreferences("goggleview_prefs", 0).getInt("wait_mode", 0);
        if (0 == 0) {
            return 0;
        }
        if (0 != 1) {
            str = 0 == 2 ? "wait_video.mp4" : "wait_logo.png";
        }
        return new File(context.getFilesDir(), str).exists() ? 0 : 0;
    }

    static String name(int i) {
        return i == 0 ? "Text" : i == 1 ? "Logo" : "Video";
    }

    public static void pruneOnExit(Context context) {
        try {
            int i = context.getSharedPreferences("goggleview_prefs", 0).getInt("wait_mode", 0);
            File filesDir = context.getFilesDir();
            new File(filesDir, "wait_video.tmp").delete();
            if (i != 1) {
                new File(filesDir, "wait_logo.png").delete();
            }
            if (i != 2) {
                new File(filesDir, "wait_video.mp4").delete();
            }
        } catch (Throwable unused) {
        }
    }

    static void refresh() {
        MainActivity mainActivity = act;
        if (mainActivity != null) {
            mainActivity.wfRefresh();
            return;
        }
        TextView textView = tv;
        if (textView != null) {
            sync(textView, textView.getVisibility());
        }
    }

    static void remove() {
        FrameLayout frameLayout = ov;
        if (frameLayout == null) {
            return;
        }
        ov = null;
        try {
            if (frameLayout.getChildCount() > 0) {
                View childAt = frameLayout.getChildAt(0);
                if (childAt instanceof VideoView) {
                    ((VideoView) childAt).stopPlayback();
                }
            }
            ViewParent parent = frameLayout.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(frameLayout);
            }
        } catch (Throwable th) {
        }
    }

    static void resume() {
        try {
            remove();
            refresh();
        } catch (Throwable th) {
        }
    }

    static void set(Context context, int i) {
        SharedPreferences.Editor edit = context.getSharedPreferences("goggleview_prefs", 0).edit();
        edit.putInt("wait_mode", i);
        edit.apply();
        bmp = null;
        remove();
        if (i == 0) {
            clearMedia(context);
        }
        refresh();
    }

    public static void show(Activity activity) {
        try {
            if (activity instanceof MainActivity) {
                act = (MainActivity) activity;
            }
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(17);
            int dp = dp(activity, 20);
            int dp2 = dp(activity, 12);
            linearLayout.setPadding(dp, dp2, dp, dp2);
            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(1);
            int dp3 = dp(activity, 20);
            linearLayout2.setPadding(dp3, 0, dp3, 0);
            linearLayout2.addView(linearLayout);
            linearLayout.setPadding(0, 0, 0, 0);
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            builder.setTitle("Waiting Feed");
            builder.setView(linearLayout2);
            builder.setPositiveButton("Close", (DialogInterface.OnClickListener) null);
            AlertDialog create = builder.create();
            int mode = mode(activity);
            for (int i = 0; i < 3; i++) {
                Button button = new Button(activity);
                button.setText(name(i));
                if (mode == i) {
                    button.setBackgroundColor(-23552);
                    button.setTextColor(-16777216);
                }
                button.setAllCaps(false);
                button.setTypeface(null, 1);
                button.setOnClickListener(new C(activity, create, i));
                linearLayout.addView(button, new LinearLayout.LayoutParams(0, -2, 1.0f));
            }
            buildExtras(activity, linearLayout2, mode(activity), create);
            create.show();
            Sb.dlg(activity, create);
            WebRtcPanel.liftTitle(create);
            UiUtil.bold(create);
            create.getButton(-1).setTextColor(-23552);
        } catch (Throwable th) {
        }
    }

    static String sizeLabel(int i) {
        return "Logo size: " + i + "%";
    }

    public static void sync(TextView textView, int i) {
        try {
            tv = textView;
            ViewParent parent = textView.getParent();
            if (parent == null) {
                textView.post(new R(0, null, null, 0));
                return;
            }
            if (parent instanceof FrameLayout) {
                FrameLayout frameLayout = (FrameLayout) parent;
                Context context = textView.getContext();
                int mode = mode(context);
                if (i != 0 || mode == 0) {
                    remove();
                    return;
                }
                FrameLayout frameLayout2 = ov;
                if (frameLayout2 != null) {
                    if (frameLayout2.getParent() == frameLayout && ovMode == mode) {
                        return;
                    } else {
                        remove();
                    }
                }
                FrameLayout make = make(context, mode);
                if (make == null) {
                    return;
                }
                ov = make;
                ovMode = mode;
                frameLayout.addView(make, frameLayout.indexOfChild(textView) + 1, new FrameLayout.LayoutParams(-1, -1));
            }
        } catch (Throwable th) {
        }
    }

    public static String text(TextView textView) {
        return mode(textView.getContext()) != 0 ? "" : "Waiting for Video Feed...";
    }
}
