package mod.goggleview;

import a.C0001a;
import android.app.Presentation;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.ColorDrawable;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import mod.goggleview.C0013g;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: mod.goggleview.g, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
public final class C0013g implements AutoCloseable {

    /* renamed from: a, reason: collision with root package name */
    private final Context f67a;
    private final DisplayManager b;
    private final c d;
    private boolean g;
    private boolean h;
    private boolean i;
    private volatile boolean j;
    private d k;
    private Surface l;
    private String m;
    private boolean p;
    private final Handler c = new Handler(Looper.getMainLooper());
    private final Runnable e = new Runnable() { // from class: a.c
        @Override // java.lang.Runnable
        public final void run() {
            C0013g.this.x();
        }
    };
    private final DisplayManager.DisplayListener f = new a();
    private int n = 16;
    private int o = 9;

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.g$a */
    class a implements DisplayManager.DisplayListener {
        a() {
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayAdded(int i) {
            C0013g.this.w();
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayChanged(int i) {
            C0013g.this.w();
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayRemoved(int i) {
            C0013g.this.w();
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.g$b */
    class b implements d.b {
        b() {
        }

        @Override // mod.goggleview.C0013g.d.b
        public void a(d dVar, Surface surface, String str) {
            if (C0013g.this.i || C0013g.this.k != dVar) {
                return;
            }
            C0013g.this.r(surface, str);
            C0013g.this.q("HDMI On");
        }

        @Override // mod.goggleview.C0013g.d.b
        public void b(d dVar, String str) {
            if (C0013g.this.i || C0013g.this.k != dVar) {
                return;
            }
            C0013g.this.r(null, str);
            C0013g c0013g = C0013g.this;
            c0013g.q(c0013g.j ? "HDMI Ready" : "No HDMI");
        }
    }

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.g$c */
    public interface c {
        void a(String str);

        void b(Surface surface, String str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.g$d */
    static final class d extends Presentation {

        /* renamed from: a, reason: collision with root package name */
        private final b f70a;
        private final String b;
        private C0001a c;
        private int d;
        private int e;
        private View f;
        private boolean g;

        /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
        /* renamed from: mod.goggleview.g$d$a */
        class a implements SurfaceHolder.Callback {
            a() {
            }

            @Override // android.view.SurfaceHolder.Callback
            public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
                d.this.f70a.a(d.this, surfaceHolder.getSurface(), d.this.b);
            }

            @Override // android.view.SurfaceHolder.Callback
            public void surfaceCreated(SurfaceHolder surfaceHolder) {
                d.this.f70a.a(d.this, surfaceHolder.getSurface(), d.this.b);
            }

            @Override // android.view.SurfaceHolder.Callback
            public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
                b bVar = d.this.f70a;
                d dVar = d.this;
                bVar.b(dVar, dVar.b);
            }
        }

        /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
        /* renamed from: mod.goggleview.g$d$b */
        interface b {
            void a(d dVar, Surface surface, String str);

            void b(d dVar, String str);
        }

        d(Context context, Display display, b bVar) {
            super(context, display);
            this.d = 16;
            this.e = 9;
            this.f70a = bVar;
            this.b = display.getName();
        }

        void c(boolean z) {
            this.g = z;
            View view = this.f;
            if (view != null) {
                view.setVisibility(z ? 8 : 0);
            }
        }

        void d(int i, int i2) {
            if (i <= 0 || i2 <= 0) {
                return;
            }
            this.d = i;
            this.e = i2;
            C0001a c0001a = this.c;
            if (c0001a != null) {
                c0001a.a(i, i2);
            }
        }

        @Override // android.app.Dialog
        protected void onCreate(Bundle bundle) {
            super.onCreate(bundle);
            Window window = getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(-16777216));
            }
            FrameLayout frameLayout = new FrameLayout(getContext());
            frameLayout.setBackgroundColor(-16777216);
            C0001a c0001a = new C0001a(getContext());
            this.c = c0001a;
            c0001a.a(this.d, this.e);
            this.c.getHolder().addCallback(new a());
            frameLayout.addView(this.c, new FrameLayout.LayoutParams(-1, -1, 17));
            View view = new View(getContext());
            this.f = view;
            view.setBackgroundColor(-16777216);
            this.f.setVisibility(this.g ? 8 : 0);
            frameLayout.addView(this.f, new FrameLayout.LayoutParams(-1, -1));
            setContentView(frameLayout);
        }
    }

    public C0013g(Context context, c cVar) {
        this.f67a = context;
        this.d = cVar;
        this.b = (DisplayManager) context.getSystemService("display");
    }

    private void k() {
        d dVar = this.k;
        this.k = null;
        if (dVar != null) {
            dVar.dismiss();
        }
        r(null, "HDMI");
    }

    private Display l(int i) {
        Display display = null;
        for (Display display2 : this.b.getDisplays("android.hardware.display.category.PRESENTATION")) {
            if (display2 != null && display2.isValid()) {
                if (display2.getDisplayId() == i) {
                    return display2;
                }
                if (display == null) {
                    display = display2;
                }
            }
        }
        return display;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void o() {
        d dVar;
        if (this.i || (dVar = this.k) == null) {
            return;
        }
        dVar.d(this.n, this.o);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void p(d dVar, Display display, DialogInterface dialogInterface) {
        if (this.i || this.k != dVar) {
            return;
        }
        this.k = null;
        r(null, display.getName());
        w();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void q(String str) {
        if (str == null || str.equals(this.m)) {
            return;
        }
        this.m = str;
        c cVar = this.d;
        if (cVar != null) {
            cVar.a(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void r(Surface surface, String str) {
        if (surface == null || !surface.isValid()) {
            surface = null;
        }
        if (this.l == surface) {
            return;
        }
        this.l = surface;
        this.p = false;
        d dVar = this.k;
        if (dVar != null) {
            dVar.c(false);
        }
        c cVar = this.d;
        if (cVar != null) {
            cVar.b(surface, str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void w() {
        if (this.i) {
            return;
        }
        this.c.removeCallbacks(this.e);
        this.c.post(this.e);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void x() {
        if (this.i) {
            return;
        }
        if (!this.g) {
            this.j = false;
            k();
            q("HDMI Off");
            return;
        }
        d dVar = this.k;
        final Display l = l(dVar == null ? -1 : dVar.getDisplay().getDisplayId());
        this.j = l != null;
        if (l == null) {
            k();
            q("No HDMI");
            return;
        }
        d dVar2 = this.k;
        if (dVar2 != null && dVar2.getDisplay().getDisplayId() == l.getDisplayId()) {
            q(this.l != null ? "HDMI On" : "HDMI Ready");
            return;
        }
        k();
        final d dVar3 = new d(this.f67a, l, new b());
        dVar3.d(this.n, this.o);
        dVar3.c(false);
        dVar3.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: mod.goggleview.f
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                C0013g.this.p(dVar3, l, dialogInterface);
            }
        });
        this.k = dVar3;
        try {
            dVar3.show();
            q(this.l != null ? "HDMI On" : "HDMI Ready");
        } catch (WindowManager.InvalidDisplayException unused) {
            if (this.k == dVar3) {
                this.k = null;
            }
            dVar3.dismiss();
            this.j = false;
            r(null, "HDMI");
            q("No HDMI");
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        if (this.i) {
            return;
        }
        this.i = true;
        this.g = false;
        this.j = false;
        this.c.removeCallbacks(this.e);
        if (this.h) {
            this.b.unregisterDisplayListener(this.f);
            this.h = false;
        }
        k();
        r(null, "HDMI");
    }

    public boolean m() {
        return !this.i && this.j;
    }

    public void s(boolean z) {
        if (this.i || this.g == z) {
            return;
        }
        this.g = z;
        w();
    }

    /* renamed from: t, reason: merged with bridge method [inline-methods] */
    public void n(final boolean z) {
        if (this.i) {
            return;
        }
        if (Looper.myLooper() != this.c.getLooper()) {
            this.c.post(new Runnable() { // from class: a.b
                @Override // java.lang.Runnable
                public final void run() {
                    C0013g.this.n(z);
                }
            });
            return;
        }
        this.p = z;
        d dVar = this.k;
        if (dVar != null) {
            dVar.c(z);
        }
    }

    public void u(int i, int i2) {
        if (i <= 0 || i2 <= 0 || this.i) {
            return;
        }
        this.n = i;
        this.o = i2;
        this.c.post(new Runnable() { // from class: a.d
            @Override // java.lang.Runnable
            public final void run() {
                C0013g.this.o();
            }
        });
    }

    public void v() {
        if (this.h || this.i) {
            return;
        }
        this.h = true;
        this.b.registerDisplayListener(this.f, this.c);
        w();
    }
}
