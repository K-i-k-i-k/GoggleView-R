package mod.goggleview;

import android.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/* loaded from: classes3.dex */
public final class RblDl implements View.OnClickListener {
    private static View btn;
    private static long gateSince;
    private static boolean lastLive;
    private static boolean lastOn;
    private static boolean lastStandby;
    private static volatile boolean saved;
    private static volatile boolean shown;
    private static volatile Context shownCtx;
    private static Handler ui;
    private static volatile long wifiAt;

    public static void saved(Context context) {
        if (GvRec.live() && wifi()) {
            return;
        }
        saved = true;
    }

    public static void showInfo(Context context) {
        try {
            if (context instanceof Activity) {
                AlertDialog show = new AlertDialog.Builder(context).setTitle("ATTENTION").setMessage("Replay Before Loss only saves the clip when the app no longer gets a live feed from the aircraft").setPositiveButton("I understand", (DialogInterface.OnClickListener) null).setCancelable(false).show();
                int identifier = show.getContext().getResources().getIdentifier("alertTitle", "id", "android");
                if (identifier != 0) {
                    View findViewById = show.findViewById(identifier);
                    if (findViewById instanceof TextView) {
                        TextView textView = (TextView) findViewById;
                        textView.setTextColor(-47872);
                        textView.setTextAlignment(4);
                        textView.setGravity(17);
                    }
                }
                Button button = show.getButton(-1);
                if (button != null) {
                    button.setTextColor(-23552);
                }
                UiUtil.bold(show);
            }
        } catch (Throwable unused) {
        }
    }

    private static boolean wifi() {
        long j = wifiAt;
        return j != 0 && SystemClock.elapsedRealtime() - j < 3000;
    }

    public static void wifiNow() {
        wifiAt = SystemClock.elapsedRealtime();
    }

    public static boolean allow() {
        if (GvScene.recOk) {
            gateSince = 0L;
            return true;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        if (gateSince == 0) {
            gateSince = elapsedRealtime;
            return false;
        }
        if (elapsedRealtime - gateSince <= 8000) {
            return false;
        }
        GvScene.recOk = true;
        gateSince = 0L;
        return true;
    }

    public static void reset() {
        saved = false;
        lastOn = false;
        lastStandby = false;
        try {
            if (ui == null) {
                ui = new Handler(Looper.getMainLooper());
            }
            ui.post(new Sync());
        } catch (Throwable th) {
        }
    }

    public static void tick() {
        boolean z = false;
        try {
            Context ctxPub = GvRec.ctxPub();
            if (ctxPub != null) {
                boolean rblOn = GvRec.rblOn(ctxPub);
                boolean z2 = lastOn;
                if (rblOn && !z2) {
                    saved = true;
                }
                lastOn = rblOn;
            }
            boolean live = GvRec.live();
            boolean z3 = lastLive;
            if (live && !z3) {
                saved = false;
            }
            lastLive = live;
            boolean z4 = GvScene.standby;
            if (lastStandby && !z4) {
                saved = false;
            }
            lastStandby = z4;
            Context ctxPub2 = GvRec.ctxPub();
            if (saved && (ctxPub2 instanceof Activity) && GvRec.rblOn(ctxPub2)) {
                z = true;
                if (GvMap.isFsOn()) {
                    z = false;
                }
            }
            if (z != shown || (z && shownCtx != ctxPub2)) {
                if (ui == null) {
                    ui = new Handler(Looper.getMainLooper());
                }
                ui.post(new Sync());
            }
        } catch (Throwable th) {
        }
    }

    static final class Sync implements Runnable {
        Sync() {
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                Context ctxPub = GvRec.ctxPub();
                if (RblDl.btn != null) {
                    ViewParent parent = RblDl.btn.getParent();
                    if (parent instanceof ViewGroup) {
                        ((ViewGroup) parent).removeView(RblDl.btn);
                    }
                    View unused = RblDl.btn = null;
                }
                boolean unused2 = RblDl.shown = false;
                Context unused3 = RblDl.shownCtx = null;
                if (RblDl.saved && (ctxPub instanceof Activity) && GvRec.rblOn(ctxPub) && !GvMap.isFsOn()) {
                    Activity activity = (Activity) ctxPub;
                    if (!activity.isFinishing()) {
                        View findViewById = activity.findViewById(R.id.content);
                        if (findViewById instanceof FrameLayout) {
                            View build = RblDl.build(activity);
                            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2, 81);
                            layoutParams.bottomMargin = RblDl.dp(activity, 28);
                            ((FrameLayout) findViewById).addView(build, layoutParams);
                            build.bringToFront();
                            View unused4 = RblDl.btn = build;
                            boolean unused5 = RblDl.shown = true;
                            Context unused6 = RblDl.shownCtx = ctxPub;
                        }
                    }
                }
            } catch (Throwable th) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dp(Context context, int i) {
        return (int) ((i * context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static View build(Context context) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(context, 14), dp(context, 8), dp(context, 18), dp(context, 8));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-434102240);
        gradientDrawable.setCornerRadius(dp(context, 24));
        gradientDrawable.setStroke(dp(context, 1), 1728053247);
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setElevation(dp(context, 8));
        linearLayout.addView(new Ico(context), new LinearLayout.LayoutParams(dp(context, 26), dp(context, 26)));
        TextView textView = new TextView(context);
        textView.setText("REPLAY BEFORE LOSS");
        textView.setTextColor(-1);
        textView.setTextSize(2, 13.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setLetterSpacing(0.04f);
        textView.setSingleLine(true);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = dp(context, 8);
        linearLayout.addView(textView, layoutParams);
        linearLayout.setClickable(true);
        linearLayout.setOnClickListener(new RblDl());
        return linearLayout;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        try {
            if (GvRec.has()) {
                GvRec.replay();
                return;
            }
        } catch (Throwable unused) {
        }
        Context context = view.getContext();
        try {
            Intent intent = new Intent("android.intent.action.VIEW_DOWNLOADS");
            intent.addFlags(268435456);
            context.startActivity(intent);
        } catch (Throwable th) {
            try {
                Intent intent2 = new Intent("android.intent.action.VIEW");
                intent2.setDataAndType(Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADownload"), "vnd.android.document/directory");
                intent2.addFlags(268435456);
                context.startActivity(intent2);
            } catch (Throwable th2) {
                try {
                    Toast.makeText(context, "Cannot open Downloads folder", 0).show();
                } catch (Throwable th3) {
                }
            }
        }
    }

    static final class Ico extends View {
        private final Path arrow;
        private final Paint p;
        private final RectF r;

        Ico(Context context) {
            super(context);
            this.p = new Paint(1);
            this.arrow = new Path();
            this.r = new RectF();
            this.arrow.moveTo(12.0f, 5.0f);
            this.arrow.lineTo(12.0f, 1.0f);
            this.arrow.lineTo(7.0f, 6.0f);
            this.arrow.lineTo(12.0f, 11.0f);
            this.arrow.lineTo(12.0f, 7.0f);
            this.arrow.cubicTo(15.31f, 7.0f, 18.0f, 9.69f, 18.0f, 13.0f);
            this.arrow.cubicTo(18.0f, 16.31f, 15.31f, 19.0f, 12.0f, 19.0f);
            this.arrow.cubicTo(8.69f, 19.0f, 6.0f, 16.31f, 6.0f, 13.0f);
            this.arrow.lineTo(4.0f, 13.0f);
            this.arrow.cubicTo(4.0f, 17.42f, 7.58f, 21.0f, 12.0f, 21.0f);
            this.arrow.cubicTo(16.42f, 21.0f, 20.0f, 17.42f, 20.0f, 13.0f);
            this.arrow.cubicTo(20.0f, 8.58f, 16.42f, 5.0f, 12.0f, 5.0f);
            this.arrow.close();
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float min = Math.min(getWidth(), getHeight()) / 24.0f;
            canvas.scale(min, min);
            this.p.setColor(-1);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(1.6f);
            this.r.set(2.5f, 4.5f, 21.5f, 19.5f);
            canvas.drawRoundRect(this.r, 2.0f, 2.0f, this.p);
            this.p.setStrokeWidth(1.0f);
            canvas.drawLine(6.0f, 4.8f, 6.0f, 19.2f, this.p);
            canvas.drawLine(18.0f, 4.8f, 18.0f, 19.2f, this.p);
            this.p.setStyle(Paint.Style.FILL);
            for (float f : new float[]{6.2f, 9.6f, 13.0f, 16.4f}) {
                canvas.drawRect(3.6f, f, 5.0f, f + 1.6f, this.p);
                canvas.drawRect(19.0f, f, 20.4f, f + 1.6f, this.p);
            }
            canvas.save();
            canvas.translate(4.8f, 5.4f);
            canvas.scale(0.6f, 0.6f);
            canvas.drawPath(this.arrow, this.p);
            canvas.restore();
        }
    }
}
