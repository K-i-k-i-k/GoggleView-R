package mod.goggleview;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: mod.goggleview.b, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
final class C0008b {

    /* renamed from: a, reason: collision with root package name */
    private String f60a = "Ready";
    private boolean b;
    private boolean c;

    C0008b() {
    }

    String a() {
        return this.c ? "HDMI: Output" : this.b ? "HDMI: Connected" : "";
    }

    void b(boolean z, boolean z2) {
        this.b = z || z2;
        this.c = z2;
    }

    void c(String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        this.f60a = str;
    }

    String d() {
        return this.f60a;
    }
}
