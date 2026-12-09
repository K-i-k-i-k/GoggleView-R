package mod.goggleview;

import android.content.Context;
import android.webkit.JavascriptInterface;

/* loaded from: classes3.dex */
public final class GvMapBridge {
    @JavascriptInterface
    public void boxRect(double d, double d2, double d3, double d4) {
        GvrDbl.box(d, d2, d3, d4);
    }

    @JavascriptInterface
    public void fs(boolean z) {
        if (!z) {
            RepPop.closeAll();
        }
        GvMap.setFs(z);
    }

    @JavascriptInterface
    public boolean hasClip() {
        return GvRec.has();
    }

    @JavascriptInterface
    public boolean live() {
        boolean live = GvRec.live();
        return live ? !GvRec.pin : live;
    }

    @JavascriptInterface
    public String loadMap() {
        return GvMap.loadMap();
    }

    @JavascriptInterface
    public void log(String str) {
        GvMap.log(str);
    }

    @JavascriptInterface
    public String pbfRead(String str, long j, int i) {
        return PbfFs.read(str, j, i);
    }

    @JavascriptInterface
    public long pbfSize(String str) {
        return PbfFs.size(str);
    }

    @JavascriptInterface
    public String phone() {
        return PhoneLoc.snapshot();
    }

    @JavascriptInterface
    public String pos() {
        return DumlProbe.snapshot();
    }

    @JavascriptInterface
    public void replay() {
        GvRec.replay();
    }

    @JavascriptInterface
    public void saveMap(String str) {
        GvMap.saveMap(str);
    }

    @JavascriptInterface
    public boolean split() {
        Context context = GvMap.c;
        if (context == null) {
            return false;
        }
        return GvMap.splitOn(context);
    }

    @JavascriptInterface
    public void unpin() {
        GvRec.unpin();
    }

    @JavascriptInterface
    public void unsave() {
        GvMap.unsave();
    }
}
