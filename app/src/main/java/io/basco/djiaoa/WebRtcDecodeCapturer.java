package io.basco.djiaoa;

import android.util.Log;
import android.view.Surface;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import org.webrtc.EglBase;
import org.webrtc.SurfaceTextureHelper;
import org.webrtc.VideoFrame;
import org.webrtc.VideoSink;
import org.webrtc.VideoSource;

/* compiled from: WebRtcDecodeCapturer.kt */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0012\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u0014\u001a\u00020\u000fJ\u0006\u0010\u0015\u001a\u00020\u000fR\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\n \u000b*\u0004\u0018\u00010\n0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u001d\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000f0\r¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lio/basco/djiaoa/WebRtcDecodeCapturer;", "", "eglContext", "Lorg/webrtc/EglBase$Context;", "videoSource", "Lorg/webrtc/VideoSource;", "(Lorg/webrtc/EglBase$Context;Lorg/webrtc/VideoSource;)V", "decoder", "Lio/basco/djiaoa/VideoDecoder;", "helper", "Lorg/webrtc/SurfaceTextureHelper;", "kotlin.jvm.PlatformType", "sink", "Lkotlin/Function1;", "", "", "getSink", "()Lkotlin/jvm/functions/Function1;", "surface", "Landroid/view/Surface;", "start", "stop", "Companion", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
/* loaded from: classes4.dex */
public final class WebRtcDecodeCapturer {
    private static final String TAG = "WebRtcCapture";
    private VideoDecoder decoder;
    private final SurfaceTextureHelper helper;
    private final Function1<byte[], Unit> sink;
    private Surface surface;
    private final VideoSource videoSource;

    public WebRtcDecodeCapturer(EglBase.Context eglContext, VideoSource videoSource) {
        Intrinsics.checkNotNullParameter(eglContext, "eglContext");
        Intrinsics.checkNotNullParameter(videoSource, "videoSource");
        this.videoSource = videoSource;
        this.helper = SurfaceTextureHelper.create(TAG, eglContext);
        this.sink = new Function1<byte[], Unit>() { // from class: io.basco.djiaoa.WebRtcDecodeCapturer$sink$1
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(byte[] bArr) {
                invoke2(bArr);
                return Unit.INSTANCE;
            }

            /* renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(byte[] bytes) {
                VideoDecoder videoDecoder;
                Intrinsics.checkNotNullParameter(bytes, "bytes");
                videoDecoder = WebRtcDecodeCapturer.this.decoder;
                if (videoDecoder != null) {
                    videoDecoder.feed(bytes);
                }
            }
        };
    }

    public final Function1<byte[], Unit> getSink() {
        return this.sink;
    }

    public final void start() {
        if (this.decoder != null) {
            return;
        }
        this.helper.setTextureSize(1920, 1080);
        this.videoSource.getCapturerObserver().onCapturerStarted(true);
        this.helper.startListening(new VideoSink() { // from class: io.basco.djiaoa.WebRtcDecodeCapturer$$ExternalSyntheticLambda0
            @Override // org.webrtc.VideoSink
            public final void onFrame(VideoFrame videoFrame) {
                WebRtcDecodeCapturer.start$lambda$0(WebRtcDecodeCapturer.this, videoFrame);
            }
        });
        Surface surface = new Surface(this.helper.getSurfaceTexture());
        this.surface = surface;
        VideoDecoder videoDecoder = new VideoDecoder(surface);
        videoDecoder.setOnVideoSize(new Function2<Integer, Integer, Unit>() { // from class: io.basco.djiaoa.WebRtcDecodeCapturer$start$2$1
            {
                super(2);
            }

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Unit invoke(Integer num, Integer num2) {
                invoke(num.intValue(), num2.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(int i, int i2) {
                SurfaceTextureHelper surfaceTextureHelper;
                Log.i("WebRtcCapture", "stream size " + i + " x " + i2);
                surfaceTextureHelper = WebRtcDecodeCapturer.this.helper;
                surfaceTextureHelper.setTextureSize(i, i2);
            }
        });
        videoDecoder.start();
        this.decoder = videoDecoder;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void start$lambda$0(WebRtcDecodeCapturer this$0, VideoFrame videoFrame) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.videoSource.getCapturerObserver().onFrameCaptured(videoFrame);
    }

    public final void stop() {
        try {
            this.helper.stopListening();
        } catch (Throwable unused) {
        }
        try {
            this.videoSource.getCapturerObserver().onCapturerStopped();
        } catch (Throwable unused2) {
        }
        VideoDecoder videoDecoder = this.decoder;
        if (videoDecoder != null) {
            videoDecoder.close();
        }
        this.decoder = null;
        Surface surface = this.surface;
        if (surface != null) {
            surface.release();
        }
        this.surface = null;
        try {
            this.helper.dispose();
        } catch (Throwable unused3) {
        }
    }
}
