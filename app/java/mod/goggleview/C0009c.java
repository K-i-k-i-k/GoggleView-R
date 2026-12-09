package mod.goggleview;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: mod.goggleview.c, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
final class C0009c {

    /* renamed from: a, reason: collision with root package name */
    private boolean f61a;
    private long b;
    private long c;

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.c$a */
    static final class a {

        /* renamed from: a, reason: collision with root package name */
        private final double f62a;
        private final long b;
        private final int c;

        a(double d, long j, int i) {
            this.f62a = d;
            this.b = j;
            this.c = i;
        }

        long a() {
            return this.b;
        }

        double b() {
            return this.f62a;
        }
    }

    C0009c() {
    }

    void a() {
        this.f61a = false;
        this.b = 0L;
        this.c = 0L;
    }

    a b(C0011e c0011e, long j) {
        double d;
        long b = c0011e.b();
        if (this.f61a) {
            if (j > this.c) {
                d = ((b >= this.b ? b - r4 : b) * 1000.0d) / (j - r2);
                double d2 = d;
                this.f61a = true;
                this.b = b;
                this.c = j;
                return new a(d2, c0011e.a(), c0011e.c());
            }
        }
        d = -1.0d;
        double d22 = d;
        this.f61a = true;
        this.b = b;
        this.c = j;
        return new a(d22, c0011e.a(), c0011e.c());
    }
}
