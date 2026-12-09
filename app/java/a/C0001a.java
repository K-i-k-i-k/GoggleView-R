package a;

import android.content.Context;
import android.util.AttributeSet;
import android.view.SurfaceView;
import android.view.View;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: a.a, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
public final class C0001a extends SurfaceView {

    /* renamed from: a, reason: collision with root package name */
    private int f4a;
    private int b;

    public C0001a(Context context) {
        super(context);
        this.f4a = 16;
        this.b = 9;
    }

    public C0001a(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.f4a = 16;
        this.b = 9;
    }

    public void a(int i, int i2) {
        if (i <= 0 || i2 <= 0) {
            return;
        }
        this.f4a = i;
        this.b = i2;
        requestLayout();
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onMeasure(int i, int i2) {
        int size = View.MeasureSpec.getSize(i);
        int size2 = View.MeasureSpec.getSize(i2);
        if (size == 0 || size2 == 0) {
            super.onMeasure(i, i2);
            return;
        }
        int i3 = this.b;
        int i4 = this.f4a;
        int i5 = (size * i3) / i4;
        if (i5 > size2) {
            size = (i4 * size2) / i3;
        } else {
            size2 = i5;
        }
        setMeasuredDimension(size, size2);
    }
}
