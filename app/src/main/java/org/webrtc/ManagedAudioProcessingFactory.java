package org.webrtc;

/* loaded from: classes4.dex */
public interface ManagedAudioProcessingFactory extends AudioProcessingFactory {
    void destroyNative();

    boolean isEnabled();

    void setEnabled(boolean z);
}
