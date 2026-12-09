package mod.goggleview;

import java.util.Objects;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* loaded from: classes3.dex */
final class J {

    /* renamed from: a, reason: collision with root package name */
    private final long f41a;
    private String b;
    private String c;
    private long d;

    J(long j) {
        this.f41a = Math.max(0L, j);
    }

    private long f(String str, long j) {
        if (!Objects.equals(this.c, str)) {
            return 0L;
        }
        long max = this.d - Math.max(0L, j);
        if (max > 0) {
            return max;
        }
        this.c = null;
        this.d = 0L;
        return 0L;
    }

    private static long g(long j, long j2) {
        if (j2 > Long.MAX_VALUE - j) {
            return Long.MAX_VALUE;
        }
        return j + j2;
    }

    synchronized boolean a(String str, long j) {
        if (str != null) {
            if (!str.isEmpty() && this.b == null) {
                if (f(str, j) > 0) {
                    return false;
                }
                this.b = str;
                return true;
            }
        }
        return false;
    }

    synchronized void b(String str) {
        try {
            if (Objects.equals(this.b, str)) {
                this.b = null;
            }
            if (Objects.equals(this.c, str)) {
                this.c = null;
                this.d = 0L;
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    synchronized boolean c(String str, boolean z, long j) {
        try {
            if (!Objects.equals(this.b, str)) {
                return false;
            }
            this.b = null;
            if (!z) {
                this.c = str;
                this.d = g(Math.max(0L, j), this.f41a);
            } else if (Objects.equals(this.c, str)) {
                this.c = null;
                this.d = 0L;
            }
            return true;
        } catch (Throwable th) {
            throw th;
        }
    }

    synchronized void d() {
        this.b = null;
        this.c = null;
        this.d = 0L;
    }

    synchronized long e(String str, long j) {
        return f(str, j);
    }
}
