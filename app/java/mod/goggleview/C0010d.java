package mod.goggleview;

import android.os.SystemClock;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: mod.goggleview.d, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
final class C0010d {

    /* renamed from: a, reason: collision with root package name */
    private final a f63a;

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.d$a */
    enum a {
        PHONE_LOW_LATENCY,
        HDMI_SMOOTH
    }

    C0010d(a aVar) {
        this.f63a = aVar == null ? a.PHONE_LOW_LATENCY : aVar;
    }

    boolean a() {
        return this.f63a == a.HDMI_SMOOTH;
    }

    int b() {
        return this.f63a == a.HDMI_SMOOTH ? 32 : 64;
    }

    boolean c(boolean z, int i) {
        return z && i == 5;
    }

    boolean d(int i, long j, long j2) {
        if (this.f63a != a.PHONE_LOW_LATENCY) {
            return false;
        }
        if (SystemClock.elapsedRealtime() - m.rtmpMs >= 1500) {
            return i >= 6 || j >= 250000 || j2 >= 250000;
        }
        int delayMs = RtmpTune.delayMs();
        if (delayMs <= 0) {
            return false;
        }
        if (i >= (delayMs <= 250 ? 6 : delayMs / 40)) {
            return true;
        }
        long j3 = delayMs * 1000;
        return j >= j3 || j2 >= j3;
    }
}
