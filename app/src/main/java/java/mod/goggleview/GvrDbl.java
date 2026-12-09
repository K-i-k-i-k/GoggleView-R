package mod.goggleview;

import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

/* loaded from: classes3.dex */
public final class GvrDbl extends GestureDetector.SimpleOnGestureListener {
    static MainActivity act;
    static float bh;
    static float bw;
    static float bx;
    static float by;
    static boolean fs;
    static GestureDetector gd;
    static int origH;

    public static void apply(MainActivity mainActivity) {
        GvMap.apply(mainActivity);
        GvMap.splitLater();
        if (fs && mainActivity.getResources().getConfiguration().orientation == 2) {
            mainActivity.setRequestedOrientation(6);
        }
        int i = fs ? 8 : 0;
        FrameLayout frameLayout = GvrHome.host;
        if (frameLayout != null) {
            frameLayout.setVisibility(i);
        }
        View view = GvrHome.lower;
        if (view != null) {
            view.setVisibility(i);
        }
        boolean z = fs;
        if (z) {
            sys(mainActivity);
        }
        FrameLayout frameLayout2 = GvrHome.stage;
        if (frameLayout2 == null) {
            return;
        }
        ViewParent parent = frameLayout2.getParent();
        if (parent instanceof LinearLayout) {
            View childAt = ((LinearLayout) parent).getChildAt(0);
            ViewGroup.LayoutParams layoutParams = frameLayout2.getLayoutParams();
            if (layoutParams == null) {
                return;
            }
            if (z) {
                int i2 = layoutParams.height;
                if (i2 != -1) {
                    origH = i2;
                }
                layoutParams.height = -1;
                if (childAt != null && childAt != frameLayout2) {
                    childAt.setVisibility(8);
                }
            } else {
                if (layoutParams.height != -1) {
                    return;
                }
                int i3 = origH;
                if (i3 > 0) {
                    layoutParams.height = i3;
                }
                if (childAt != null && childAt != frameLayout2) {
                    childAt.setVisibility(0);
                }
            }
            frameLayout2.setLayoutParams(layoutParams);
        }
    }

    public static boolean back(MainActivity mainActivity) {
        if (!fs || act != mainActivity) {
            return false;
        }
        toggle(mainActivity);
        return true;
    }

    public static void box(double d, double d2, double d3, double d4) {
        bx = (float) d;
        by = (float) d2;
        bw = (float) d3;
        bh = (float) d4;
    }

    public static void feed(MainActivity mainActivity, MotionEvent motionEvent) {
        GestureDetector gestureDetector = gd;
        if (gestureDetector == null || act != mainActivity) {
            act = mainActivity;
            fs = false;
            gestureDetector = new GestureDetector(mainActivity, new GvrDbl());
            gd = gestureDetector;
        }
        gestureDetector.onTouchEvent(motionEvent);
    }

    public static void focus(MainActivity mainActivity) {
        if (fs) {
            sys(mainActivity);
        }
    }

    static void sys(MainActivity mainActivity) {
        mainActivity.getWindow().getDecorView().setSystemUiVisibility(5894);
    }

    static void toggle(MainActivity mainActivity) {
        int i;
        boolean z = fs;
        boolean z2 = !fs;
        fs = z2;
        if (z2) {
            i = mainActivity.getResources().getConfiguration().orientation == 1 ? 6 : 6;
        } else {
            i = -1;
            mainActivity.getWindow().getDecorView().setSystemUiVisibility(0);
        }
        mainActivity.setRequestedOrientation(i);
        apply(mainActivity);
    }

    @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
    public boolean onDoubleTap(MotionEvent motionEvent) {
        MainActivity mainActivity;
        FrameLayout frameLayout;
        if (GvrAbout.open || (mainActivity = act) == null || GvMap.fsOn) {
            return false;
        }
        if ((!fs && !mainActivity.gvrLive()) || (frameLayout = GvrHome.stage) == null) {
            return false;
        }
        int[] iArr = new int[2];
        frameLayout.getLocationOnScreen(iArr);
        int i = iArr[0];
        int i2 = iArr[1];
        int width = frameLayout.getWidth() + i;
        int height = frameLayout.getHeight() + i2;
        float f = i;
        float f2 = i2;
        float f3 = width;
        float f4 = height;
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        if (rawX < f || rawX > f3 || rawY < f2 || rawY > f4) {
            return false;
        }
        if (!fs && mainActivity.getResources().getConfiguration().orientation == 2 && GvMap.splitOn(mainActivity) && rawX >= (f + f3) / 2.0f) {
            GvMap.openFs();
            return true;
        }
        float f5 = bw;
        if (f5 > 0.0f && GvMap.isOn(mainActivity)) {
            float f6 = mainActivity.getResources().getDisplayMetrics().density;
            float f7 = (bx * f6) + f;
            float f8 = (by * f6) + f2;
            float f9 = (f5 * f6) + f7;
            float f10 = (bh * f6) + f8;
            if (rawX >= f7 && rawX <= f9 && rawY >= f8 && rawY <= f10) {
                return false;
            }
        }
        toggle(mainActivity);
        return true;
    }
}
