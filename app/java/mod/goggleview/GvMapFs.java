package mod.goggleview;

/* loaded from: classes3.dex */
final class GvMapFs implements Runnable {
    private final boolean z;

    GvMapFs(boolean z) {
        this.z = z;
    }

    @Override // java.lang.Runnable
    public void run() {
        GvMap.doFs(this.z);
    }
}
