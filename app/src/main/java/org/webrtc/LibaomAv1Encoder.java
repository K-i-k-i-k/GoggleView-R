package org.webrtc;

import java.util.List;

/* loaded from: classes4.dex */
public class LibaomAv1Encoder extends WrappedNativeVideoEncoder {
    static native long nativeCreate(long j);

    static native List<String> nativeGetSupportedScalabilityModes();

    @Override // org.webrtc.WrappedNativeVideoEncoder, org.webrtc.VideoEncoder
    public boolean isHardwareEncoder() {
        return false;
    }

    @Override // org.webrtc.WrappedNativeVideoEncoder, org.webrtc.VideoEncoder
    public long createNative(long j) {
        return nativeCreate(j);
    }

    static List<String> scalabilityModes() {
        return nativeGetSupportedScalabilityModes();
    }
}
