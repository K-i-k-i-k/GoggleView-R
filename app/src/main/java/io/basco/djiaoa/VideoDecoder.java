package io.basco.djiaoa;

import android.media.MediaCodec;
import android.media.MediaCrypto;
import android.media.MediaFormat;
import android.os.Build;
import android.util.Log;
import android.view.Surface;
import io.basco.djiaoa.H264Sps;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: VideoDecoder.kt */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0010\u000b\n\u0002\b\t\u0018\u0000 -2\u00020\u0001:\u0001-B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010 \u001a\u00020\u0011J\b\u0010!\u001a\u00020\u0011H\u0002J\u000e\u0010\"\u001a\u00020\u00112\u0006\u0010#\u001a\u00020\u0007J\u0018\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020\u00072\u0006\u0010'\u001a\u00020\u0007H\u0002J\b\u0010(\u001a\u00020\u0011H\u0002J\u0018\u0010)\u001a\u00020\u00112\u0006\u0010*\u001a\u00020\u00072\u0006\u0010+\u001a\u00020%H\u0002J\u0006\u0010,\u001a\u00020\u0011R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000RL\u0010\n\u001a4\u0012\u0013\u0012\u00110\f¢\u0006\f\b\r\u0012\b\b\u000e\u0012\u0004\b\b(\u000f\u0012\u0013\u0012\u00110\f¢\u0006\f\b\r\u0012\b\b\u000e\u0012\u0004\b\b(\u0010\u0012\u0004\u0012\u00020\u0011\u0018\u00010\u000bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u001e\u0010\u001b\u001a\u00020\f2\u0006\u0010\u001a\u001a\u00020\f@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u001e\u0010\u001e\u001a\u00020\f2\u0006\u0010\u001a\u001a\u00020\f@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u001d¨\u0006."}, d2 = {"Lio/basco/djiaoa/VideoDecoder;", "", "surface", "Landroid/view/Surface;", "(Landroid/view/Surface;)V", "byteQueue", "Ljava/util/concurrent/LinkedBlockingQueue;", "", "codec", "Landroid/media/MediaCodec;", "onVideoSize", "Lkotlin/Function2;", "", "Lkotlin/ParameterName;", "name", "width", "height", "", "getOnVideoSize", "()Lkotlin/jvm/functions/Function2;", "setOnVideoSize", "(Lkotlin/jvm/functions/Function2;)V", "running", "Ljava/util/concurrent/atomic/AtomicBoolean;", "thread", "Ljava/lang/Thread;", "<set-?>", "videoHeight", "getVideoHeight", "()I", "videoWidth", "getVideoWidth", "close", "drainOutput", "feed", "data", "initCodec", "", "sps", "pps", "loop", "queueNal", "nal", "isKey", "start", "Companion", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
/* loaded from: classes4.dex */
public final class VideoDecoder {
    private static final int NAL_IDR = 5;
    private static final int NAL_PPS = 8;
    private static final int NAL_SLICE = 1;
    private static final int NAL_SPS = 7;
    private static final String TAG = "VideoDecoder";
    private final LinkedBlockingQueue<byte[]> byteQueue;
    private MediaCodec codec;
    private volatile Function2<? super Integer, ? super Integer, Unit> onVideoSize;
    private final AtomicBoolean running;
    private final Surface surface;
    private Thread thread;
    private volatile int videoHeight;
    private volatile int videoWidth;

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final byte[] START_CODE = {0, 0, 0, 1};

    public VideoDecoder(Surface surface) {
        Intrinsics.checkNotNullParameter(surface, "surface");
        this.surface = surface;
        this.byteQueue = new LinkedBlockingQueue<>();
        this.running = new AtomicBoolean(false);
    }

    public final int getVideoWidth() {
        return this.videoWidth;
    }

    public final int getVideoHeight() {
        return this.videoHeight;
    }

    public final Function2<Integer, Integer, Unit> getOnVideoSize() {
        return this.onVideoSize;
    }

    public final void setOnVideoSize(Function2<? super Integer, ? super Integer, Unit> function2) {
        this.onVideoSize = function2;
    }

    public final void start() {
        if (this.running.compareAndSet(false, true)) {
            Thread thread = new Thread(new Runnable() { // from class: io.basco.djiaoa.VideoDecoder$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VideoDecoder.this.loop();
                }
            }, TAG);
            thread.setDaemon(true);
            thread.setPriority(4);
            thread.start();
            this.thread = thread;
        }
    }

    public final void feed(byte[] data) {
        Intrinsics.checkNotNullParameter(data, "data");
        if (!this.running.get() || data.length == 0) {
            return;
        }
        this.byteQueue.offer(data);
    }

    public final void close() {
        if (this.running.compareAndSet(true, false)) {
            Thread thread = this.thread;
            if (thread != null) {
                thread.interrupt();
            }
            this.thread = null;
            try {
                MediaCodec mediaCodec = this.codec;
                if (mediaCodec != null) {
                    mediaCodec.stop();
                }
            } catch (Throwable unused) {
            }
            try {
                MediaCodec mediaCodec2 = this.codec;
                if (mediaCodec2 != null) {
                    mediaCodec2.release();
                }
            } catch (Throwable unused2) {
            }
            this.codec = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void loop() {
        byte[] bArr;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr2 = null;
        byte[] bArr3 = null;
        boolean z = false;
        boolean z2 = false;
        while (this.running.get()) {
            try {
                bArr = this.byteQueue.poll(50L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException unused) {
                bArr = null;
            }
            if (bArr != null) {
                byteArrayOutputStream.write(bArr);
            }
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            Companion companion = INSTANCE;
            Intrinsics.checkNotNull(byteArray);
            Pair<List<byte[]>, byte[]> extractNalUnits$capacitor_dji_aoa_release = companion.extractNalUnits$capacitor_dji_aoa_release(byteArray);
            List<byte[]> component1 = extractNalUnits$capacitor_dji_aoa_release.component1();
            byte[] component2 = extractNalUnits$capacitor_dji_aoa_release.component2();
            byteArrayOutputStream.reset();
            byteArrayOutputStream.write(component2);
            for (byte[] bArr4 : component1) {
                if (bArr4.length != 0) {
                    int i = bArr4[0] & 31;
                    if (i == 1 || i == 5) {
                        if (!z && bArr2 != null && bArr3 != null) {
                            z = initCodec(bArr2, bArr3);
                        }
                        if (z) {
                            if (i == 5) {
                                z2 = true;
                            }
                            if (z2) {
                                queueNal(bArr4, i == 5);
                            }
                        }
                    } else if (i == 7) {
                        H264Sps.Dim parse = H264Sps.INSTANCE.parse(bArr4);
                        if (parse != null && (parse.getWidth() != this.videoWidth || parse.getHeight() != this.videoHeight)) {
                            this.videoWidth = parse.getWidth();
                            this.videoHeight = parse.getHeight();
                            try {
                                Function2<? super Integer, ? super Integer, Unit> function2 = this.onVideoSize;
                                if (function2 != null) {
                                    function2.invoke(Integer.valueOf(parse.getWidth()), Integer.valueOf(parse.getHeight()));
                                }
                            } catch (Throwable unused2) {
                            }
                        }
                        bArr2 = bArr4;
                    } else if (i == 8) {
                        bArr3 = bArr4;
                    } else if (z && z2) {
                        queueNal(bArr4, false);
                    }
                }
            }
            drainOutput();
        }
    }

    private final boolean initCodec(byte[] sps, byte[] pps) {
        try {
            MediaFormat createVideoFormat = MediaFormat.createVideoFormat("video/avc", 1920, 1080);
            Intrinsics.checkNotNullExpressionValue(createVideoFormat, "createVideoFormat(...)");
            Companion companion = INSTANCE;
            createVideoFormat.setByteBuffer("csd-0", ByteBuffer.wrap(companion.withStartCode(sps)));
            createVideoFormat.setByteBuffer("csd-1", ByteBuffer.wrap(companion.withStartCode(pps)));
            if (Build.VERSION.SDK_INT >= 30) {
                createVideoFormat.setInteger("low-latency", 1);
            }
            createVideoFormat.setInteger("priority", 1);
            MediaCodec createDecoderByType = MediaCodec.createDecoderByType("video/avc");
            Intrinsics.checkNotNullExpressionValue(createDecoderByType, "createDecoderByType(...)");
            createDecoderByType.configure(createVideoFormat, this.surface, (MediaCrypto) null, 0);
            createDecoderByType.start();
            this.codec = createDecoderByType;
            Log.i(TAG, "Decoder configured (SPS " + sps.length + "B, PPS " + pps.length + "B)");
            return true;
        } catch (Throwable th) {
            Log.e(TAG, "initCodec failed", th);
            return false;
        }
    }

    private final void queueNal(byte[] nal, boolean isKey) {
        int i;
        ByteBuffer byteBuffer;
        MediaCodec mediaCodec = this.codec;
        if (mediaCodec == null) {
            return;
        }
        try {
            i = mediaCodec.dequeueInputBuffer(10000L);
        } catch (Throwable unused) {
            i = -1;
        }
        if (i < 0) {
            return;
        }
        try {
            byteBuffer = mediaCodec.getInputBuffer(i);
        } catch (Throwable unused2) {
            byteBuffer = null;
        }
        if (byteBuffer == null) {
            return;
        }
        byteBuffer.clear();
        byte[] bArr = START_CODE;
        byteBuffer.put(bArr);
        byteBuffer.put(nal);
        try {
            mediaCodec.queueInputBuffer(i, 0, bArr.length + nal.length, System.nanoTime() / 1000, isKey ? 1 : 0);
        } catch (Throwable unused3) {
        }
    }

    private final void drainOutput() {
        MediaCodec mediaCodec = this.codec;
        if (mediaCodec == null) {
            return;
        }
        MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
        while (true) {
            try {
                int dequeueOutputBuffer = mediaCodec.dequeueOutputBuffer(bufferInfo, 0L);
                if (dequeueOutputBuffer < 0) {
                    return;
                } else {
                    mediaCodec.releaseOutputBuffer(dequeueOutputBuffer, true);
                }
            } catch (Throwable unused) {
                return;
            }
        }
    }

    /* compiled from: VideoDecoder.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\b\u0006\b\u0086\u0003\u0018\u00002\u00020\u0001:\u0001\u0013B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J'\u0010\f\u001a\u0014\u0012\n\u0012\b\u0012\u0004\u0012\u00020\t0\u000e\u0012\u0004\u0012\u00020\t0\r2\u0006\u0010\u000f\u001a\u00020\tH\u0000¢\u0006\u0002\b\u0010J\u0010\u0010\u0011\u001a\u00020\t2\u0006\u0010\u0012\u001a\u00020\tH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lio/basco/djiaoa/VideoDecoder$Companion;", "", "()V", "NAL_IDR", "", "NAL_PPS", "NAL_SLICE", "NAL_SPS", "START_CODE", "", "TAG", "", "extractNalUnits", "Lkotlin/Pair;", "", "data", "extractNalUnits$capacitor_dji_aoa_release", "withStartCode", "nal", "IntPair", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final byte[] withStartCode(byte[] nal) {
            byte[] bArr = new byte[nal.length + 4];
            bArr[3] = 1;
            System.arraycopy(nal, 0, bArr, 4, nal.length);
            return bArr;
        }

        public final Pair<List<byte[]>, byte[]> extractNalUnits$capacitor_dji_aoa_release(byte[] data) {
            int i;
            Intrinsics.checkNotNullParameter(data, "data");
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            int i2 = 0;
            int i3 = 0;
            while (i3 < data.length - 2) {
                if (data[i3] == 0 && data[i3 + 1] == 0) {
                    if (i3 < data.length - 3 && data[i3 + 2] == 0 && data[i3 + 3] == 1) {
                        i = i3 + 4;
                        arrayList2.add(new IntPair(i3, i));
                    } else if (data[i3 + 2] == 1) {
                        i = i3 + 3;
                        arrayList2.add(new IntPair(i3, i));
                    }
                    i3 = i;
                }
                i3++;
            }
            if (arrayList2.isEmpty()) {
                return new Pair<>(arrayList, data);
            }
            int size = arrayList2.size() - 1;
            while (i2 < size) {
                int after = ((IntPair) arrayList2.get(i2)).getAfter();
                i2++;
                int at = ((IntPair) arrayList2.get(i2)).getAt();
                if (at > after) {
                    arrayList.add(ArraysKt.copyOfRange(data, after, at));
                }
            }
            return new Pair<>(arrayList, ArraysKt.copyOfRange(data, ((IntPair) CollectionsKt.last(arrayList2)).getAt(), data.length));
        }

        /* compiled from: VideoDecoder.kt */
        @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\t\u0010\t\u001a\u00020\u0003HÆ\u0003J\t\u0010\n\u001a\u00020\u0003HÆ\u0003J\u001d\u0010\u000b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\f\u001a\u00020\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0010\u001a\u00020\u0011HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\u0007¨\u0006\u0012"}, d2 = {"Lio/basco/djiaoa/VideoDecoder$Companion$IntPair;", "", "at", "", "after", "(II)V", "getAfter", "()I", "getAt", "component1", "component2", "copy", "equals", "", "other", "hashCode", "toString", "", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
        private static final /* data */ class IntPair {
            private final int after;
            private final int at;

            public static /* synthetic */ IntPair copy$default(IntPair intPair, int i, int i2, int i3, Object obj) {
                if ((i3 & 1) != 0) {
                    i = intPair.at;
                }
                if ((i3 & 2) != 0) {
                    i2 = intPair.after;
                }
                return intPair.copy(i, i2);
            }

            /* renamed from: component1, reason: from getter */
            public final int getAt() {
                return this.at;
            }

            /* renamed from: component2, reason: from getter */
            public final int getAfter() {
                return this.after;
            }

            public final IntPair copy(int at, int after) {
                return new IntPair(at, after);
            }

            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                }
                if (!(other instanceof IntPair)) {
                    return false;
                }
                IntPair intPair = (IntPair) other;
                return this.at == intPair.at && this.after == intPair.after;
            }

            public int hashCode() {
                return (Integer.hashCode(this.at) * 31) + Integer.hashCode(this.after);
            }

            public String toString() {
                return "IntPair(at=" + this.at + ", after=" + this.after + ")";
            }

            public IntPair(int i, int i2) {
                this.at = i;
                this.after = i2;
            }

            public final int getAfter() {
                return this.after;
            }

            public final int getAt() {
                return this.at;
            }
        }
    }
}
