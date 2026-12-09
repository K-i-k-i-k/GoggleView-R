package org.webrtc;

import java.util.Arrays;
import java.util.HashSet;
import org.webrtc.EglBase;

/* loaded from: classes4.dex */
public class DefaultBlacklistedVideoDecoderFactory implements VideoDecoderFactory {
    private static final String TAG = "DefaultBlacklistedVideoDecoderFactory";
    private static final java.util.function.Predicate<VideoDecoder> defaultBlacklistedPredicate = new java.util.function.Predicate() { // from class: org.webrtc.DefaultBlacklistedVideoDecoderFactory$$ExternalSyntheticLambda0
        @Override // java.util.function.Predicate
        public final boolean test(Object obj) {
            boolean isExynosVP9;
            isExynosVP9 = DefaultBlacklistedVideoDecoderFactory.isExynosVP9((VideoDecoder) obj);
            return isExynosVP9;
        }
    };
    private final VideoDecoderFactory hardwareVideoDecoderFactory;
    private final java.util.function.Predicate<VideoDecoder> isHardwareDecoderBlacklisted;
    private final VideoDecoderFactory platformSoftwareVideoDecoderFactory;
    private final VideoDecoderFactory softwareVideoDecoderFactory;

    public DefaultBlacklistedVideoDecoderFactory(EglBase.Context context) {
        this(context, null);
    }

    public DefaultBlacklistedVideoDecoderFactory(EglBase.Context context, java.util.function.Predicate<VideoDecoder> predicate) {
        java.util.function.Predicate<VideoDecoder> or;
        this.hardwareVideoDecoderFactory = new HardwareVideoDecoderFactory(context);
        this.softwareVideoDecoderFactory = new SoftwareVideoDecoderFactory();
        this.platformSoftwareVideoDecoderFactory = new PlatformSoftwareVideoDecoderFactory(context);
        if (predicate == null) {
            or = defaultBlacklistedPredicate;
        } else {
            or = predicate.or(defaultBlacklistedPredicate);
        }
        this.isHardwareDecoderBlacklisted = or;
    }

    @Override // org.webrtc.VideoDecoderFactory
    public VideoDecoder createDecoder(VideoCodecInfo videoCodecInfo) {
        VideoDecoder createDecoder = this.softwareVideoDecoderFactory.createDecoder(videoCodecInfo);
        VideoDecoder createDecoder2 = this.hardwareVideoDecoderFactory.createDecoder(videoCodecInfo);
        if (createDecoder == null) {
            createDecoder = this.platformSoftwareVideoDecoderFactory.createDecoder(videoCodecInfo);
        }
        if (this.isHardwareDecoderBlacklisted.test(createDecoder2)) {
            Logging.d(TAG, "Hardware decoder is blacklisted: " + createDecoder2.getImplementationName());
            return createDecoder;
        }
        if (createDecoder2 == null || createDecoder == null) {
            return createDecoder2 != null ? createDecoder2 : createDecoder;
        }
        return new VideoDecoderFallback(createDecoder, createDecoder2);
    }

    @Override // org.webrtc.VideoDecoderFactory
    public VideoCodecInfo[] getSupportedCodecs() {
        HashSet hashSet = new HashSet();
        hashSet.addAll(Arrays.asList(this.softwareVideoDecoderFactory.getSupportedCodecs()));
        hashSet.addAll(Arrays.asList(this.hardwareVideoDecoderFactory.getSupportedCodecs()));
        hashSet.addAll(Arrays.asList(this.platformSoftwareVideoDecoderFactory.getSupportedCodecs()));
        return (VideoCodecInfo[]) hashSet.toArray(new VideoCodecInfo[0]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isExynosVP9(VideoDecoder videoDecoder) {
        if (videoDecoder == null) {
            return false;
        }
        String lowerCase = videoDecoder.getImplementationName().toLowerCase();
        return lowerCase.contains("exynos") && lowerCase.contains("vp9");
    }
}
