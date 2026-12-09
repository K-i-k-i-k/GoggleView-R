package mod.goggleview;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import mod.goggleview.RtmpCli;

/* loaded from: classes3.dex */
public final class GvrHome implements Runnable {
    static Activity act;
    static RtmpCli.Bridge bridge;
    static String ctxt;
    public static boolean feed;
    static Handler handler;
    static FrameLayout host;
    static double lastB;
    static double lastF;
    static long lastT;
    static TextView live;
    static View lower;
    static View radar;
    static FrameLayout stage;
    static boolean started;
    static FrameLayout vid;
    static String vtxt;

    static void add(StringBuilder sb, TextView textView) {
        if (textView == null || textView.getVisibility() == 8) {
            return;
        }
        CharSequence text = textView.getText();
        if (text.length() != 0) {
            if (sb.length() != 0) {
                sb.append('\n');
            }
            sb.append(text);
        }
    }

    public static void bindLive(TextView textView) {
        live = textView;
        textView.setSingleLine(false);
        textView.setMaxLines(3);
        textView.setText("Bitrate: --\nFPS: --\nLink: --");
    }

    public static String camText() {
        String str = ctxt;
        return str == null ? "" : str;
    }

    public static void exit(Activity activity) {
        RblDl.reset();
        RtmpCli.stop();
        RtmpIn.offAll(activity);
        RepPop.exitCleanNow(activity);
        activity.finishAndRemoveTask();
    }

    static String join(TextView textView, TextView textView2, TextView textView3) {
        StringBuilder sb = new StringBuilder();
        add(sb, textView);
        add(sb, textView2);
        add(sb, textView3);
        return sb.toString();
    }

    static void refresh() {
        try {
            Activity activity = act;
            if (activity instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) activity;
                vtxt = mainActivity.gvrText(0);
                ctxt = mainActivity.gvrText(1);
            }
        } catch (Throwable th) {
        }
    }

    public static View stage(Activity activity, FrameLayout frameLayout, int i) {
        start();
        FrameLayout frameLayout2 = new FrameLayout(activity);
        frameLayout2.setBackgroundColor(-16777216);
        frameLayout2.setLayoutParams(new LinearLayout.LayoutParams(-1, i));
        frameLayout2.addView(frameLayout, new FrameLayout.LayoutParams(-1, -1));
        return frameLayout2;
    }

    static void start() {
        if (started) {
            return;
        }
        started = true;
        bridge = new RtmpCli.Bridge();
        Handler handler2 = new Handler(Looper.getMainLooper());
        handler = handler2;
        handler2.postDelayed(new GvrHome(), 500L);
    }

    public static View top(Activity activity) {
        start();
        View view = new View(activity);
        view.setLayoutParams(new LinearLayout.LayoutParams(0, 0));
        return view;
    }

    public static String videoText() {
        String str = vtxt;
        return str == null ? "" : str;
    }

    static boolean wFeed() {
        try {
            RtmpCli.Bridge bridge2 = bridge;
            if (bridge2 == null || !bridge2.wmode()) {
                return false;
            }
            Activity activity = act;
            if (activity instanceof MainActivity) {
                return !"Source: None".equals(((MainActivity) activity).srcText());
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    static WebView web(Activity activity, String str) {
        WebView webView = new WebView(activity);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.addJavascriptInterface(new RtmpCli.Bridge(), "G");
        webView.setBackgroundColor(-16777216);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
        webView.setOverScrollMode(2);
        webView.loadUrl(str);
        return webView;
    }

    public static View wrap(Activity activity, View view, FrameLayout frameLayout) {
        start();
        act = activity;
        ViewParent parent = frameLayout.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(frameLayout);
        }
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(-16777216);
        DisplayMetrics displayMetrics = activity.getResources().getDisplayMetrics();
        linearLayout.addView(web(activity, "file:///android_asset/rtmpc-panel.html#head"), new LinearLayout.LayoutParams(-1, (int) (100.0f * displayMetrics.density)));
        int min = Math.min((displayMetrics.widthPixels * 9) / 16, displayMetrics.heightPixels / 2);
        FrameLayout frameLayout2 = new FrameLayout(activity);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, min);
        frameLayout2.addView(frameLayout, new FrameLayout.LayoutParams(-1, -1));
        WebView web = web(activity, "file:///android_asset/rtmpc-panel.html#radar");
        radar = web;
        frameLayout2.addView(web, new FrameLayout.LayoutParams(-1, -1));
        linearLayout.addView(frameLayout2, layoutParams);
        WebView web2 = web(activity, "file:///android_asset/rtmpc-panel.html#lower");
        lower = web2;
        FrameLayout frameLayout3 = new FrameLayout(activity);
        host = frameLayout3;
        stage = frameLayout2;
        vid = frameLayout;
        frameLayout3.addView(web2, new FrameLayout.LayoutParams(-1, -1));
        linearLayout.addView(frameLayout3, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        web2.setOnScrollChangeListener(new GvrScroll());
        return linearLayout;
    }

    /* JADX WARN: Removed duplicated region for block: B:42:0x00db  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x00de  */
    /* JADX WARN: Removed duplicated region for block: B:47:0x010c A[Catch: Throwable -> 0x0133, TryCatch #0 {Throwable -> 0x0133, blocks: (B:3:0x0003, B:5:0x0007, B:7:0x000d, B:9:0x0013, B:10:0x0016, B:12:0x0028, B:15:0x003e, B:19:0x0051, B:24:0x005d, B:27:0x006c, B:29:0x0070, B:30:0x0073, B:32:0x0077, B:34:0x0082, B:35:0x008d, B:37:0x00a9, B:39:0x00b8, B:40:0x00d3, B:45:0x00df, B:47:0x010c, B:48:0x0111), top: B:2:0x0003 }] */
    @Override // java.lang.Runnable
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void run() {
        int i;
        int i2;
        int i3;
        refresh();
        try {
            Activity activity = act;
            if (activity != null && !activity.isDestroyed() && !activity.isFinishing()) {
                RtmpCli.autoKick();
            }
            String[] split = bridge.info().split("\\|", -1);
            if (split.length >= 12) {
                int i4 = 0;
                boolean equals = split[0].equals("1");
                int length = split[2].length();
                if (equals && length != 0) {
                    if (System.currentTimeMillis() - RtmpCli.lastFeed < 3000) {
                        i4 = 8;
                    }
                }
                if (i4 != 8 && wFeed()) {
                    i4 = 8;
                }
                feed = i4 == 8;
                GvMap.gate();
                if (bridge.wmode()) {
                    i4 = 8;
                }
                View view = radar;
                if (view != null) {
                    view.setVisibility(i4);
                }
                TextView textView = live;
                if (textView != null) {
                    if (split[1].startsWith("Publishing")) {
                        double parseDouble = Double.parseDouble(split[9]);
                        double parseDouble2 = Double.parseDouble(split[10]);
                        long currentTimeMillis = System.currentTimeMillis();
                        if (lastT > 0) {
                            double d = (currentTimeMillis - r10) / 1000.0d;
                            if (d > 0.0d) {
                                i = (int) (((((parseDouble - lastB) * 8.0d) / d) / 1000000.0d) * 100.0d);
                                i2 = (int) ((parseDouble2 - lastF) / d);
                                lastT = currentTimeMillis;
                                lastB = parseDouble;
                                lastF = parseDouble2;
                                if (i < 0) {
                                    i = 0;
                                }
                                if (i2 < 0) {
                                    i2 = 0;
                                }
                                String str = bridge.info().split("\\|", -1)[11];
                                StringBuilder sb = new StringBuilder();
                                sb.append("Bitrate: ");
                                sb.append(i / 100);
                                sb.append('.');
                                i3 = i % 100;
                                if (i3 < 10) {
                                    sb.append('0');
                                }
                                sb.append(i3);
                                sb.append(" Mbps\nFPS: ");
                                sb.append(i2);
                                sb.append(" fps\nLink: ");
                                sb.append(str);
                                textView.setText(sb.toString());
                            }
                        }
                        i = 0;
                        i2 = 0;
                        lastT = currentTimeMillis;
                        lastB = parseDouble;
                        lastF = parseDouble2;
                        if (i < 0) {
                        }
                        if (i2 < 0) {
                        }
                        String str2 = bridge.info().split("\\|", -1)[11];
                        StringBuilder sb2 = new StringBuilder();
                        sb2.append("Bitrate: ");
                        sb2.append(i / 100);
                        sb2.append('.');
                        i3 = i % 100;
                        if (i3 < 10) {
                        }
                        sb2.append(i3);
                        sb2.append(" Mbps\nFPS: ");
                        sb2.append(i2);
                        sb2.append(" fps\nLink: ");
                        sb2.append(str2);
                        textView.setText(sb2.toString());
                    } else {
                        lastT = 0L;
                        textView.setText("Bitrate: --\nFPS: --\nLink: --");
                    }
                }
            }
        } catch (Throwable th) {
        }
        handler.postDelayed(this, 500L);
    }
}
