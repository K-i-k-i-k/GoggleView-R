package io.basco.djiaoa;

import java.util.ArrayList;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: H264Sps.kt */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\bÆ\u0002\u0018\u00002\u00020\u0001:\u0002\u0010\u0011B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0005\u001a\u00020\u0006J\u0018\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0002J\u0018\u0010\r\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u00062\u0006\u0010\u000f\u001a\u00020\fH\u0002¨\u0006\u0012"}, d2 = {"Lio/basco/djiaoa/H264Sps;", "", "()V", "parse", "Lio/basco/djiaoa/H264Sps$Dim;", "sps", "", "skipScalingList", "", "r", "Lio/basco/djiaoa/H264Sps$BitReader;", "size", "", "unescape", "data", "from", "BitReader", "Dim", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
/* loaded from: classes4.dex */
public final class H264Sps {
    public static final H264Sps INSTANCE = new H264Sps();

    private H264Sps() {
    }

    /* compiled from: H264Sps.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\t\u0010\t\u001a\u00020\u0003HÆ\u0003J\t\u0010\n\u001a\u00020\u0003HÆ\u0003J\u001d\u0010\u000b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\f\u001a\u00020\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0010\u001a\u00020\u0011HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\u0007¨\u0006\u0012"}, d2 = {"Lio/basco/djiaoa/H264Sps$Dim;", "", "width", "", "height", "(II)V", "getHeight", "()I", "getWidth", "component1", "component2", "copy", "equals", "", "other", "hashCode", "toString", "", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Dim {
        private final int height;
        private final int width;

        public static /* synthetic */ Dim copy$default(Dim dim, int i, int i2, int i3, Object obj) {
            if ((i3 & 1) != 0) {
                i = dim.width;
            }
            if ((i3 & 2) != 0) {
                i2 = dim.height;
            }
            return dim.copy(i, i2);
        }

        /* renamed from: component1, reason: from getter */
        public final int getWidth() {
            return this.width;
        }

        /* renamed from: component2, reason: from getter */
        public final int getHeight() {
            return this.height;
        }

        public final Dim copy(int width, int height) {
            return new Dim(width, height);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Dim)) {
                return false;
            }
            Dim dim = (Dim) other;
            return this.width == dim.width && this.height == dim.height;
        }

        public int hashCode() {
            return (Integer.hashCode(this.width) * 31) + Integer.hashCode(this.height);
        }

        public String toString() {
            return "Dim(width=" + this.width + ", height=" + this.height + ")";
        }

        public Dim(int i, int i2) {
            this.width = i;
            this.height = i2;
        }

        public final int getHeight() {
            return this.height;
        }

        public final int getWidth() {
            return this.width;
        }
    }

    public final Dim parse(byte[] sps) {
        int i;
        int i2;
        int i3;
        Intrinsics.checkNotNullParameter(sps, "sps");
        if (sps.length < 4) {
            return null;
        }
        BitReader bitReader = new BitReader(unescape(sps, 1));
        int i4 = 8;
        try {
            int u = bitReader.u(8);
            bitReader.u(8);
            bitReader.u(8);
            bitReader.ue();
            int i5 = 0;
            if (ArraysKt.contains(new int[]{100, 110, 122, 244, 44, 83, 86, 118, 128, 138, 139, 134, 135}, u)) {
                int ue = bitReader.ue();
                if (ue == 3) {
                    bitReader.u(1);
                }
                bitReader.ue();
                bitReader.ue();
                bitReader.u(1);
                if (bitReader.u(1) == 1) {
                    if (ue == 3) {
                        i4 = 12;
                    }
                    int i6 = 0;
                    while (i6 < i4) {
                        if (bitReader.u(1) == 1) {
                            skipScalingList(bitReader, i6 < 6 ? 16 : 64);
                        }
                        i6++;
                    }
                }
            }
            bitReader.ue();
            int ue2 = bitReader.ue();
            if (ue2 == 0) {
                bitReader.ue();
            } else if (ue2 == 1) {
                bitReader.u(1);
                bitReader.se();
                bitReader.se();
                int ue3 = bitReader.ue();
                for (int i7 = 0; i7 < ue3; i7++) {
                    bitReader.se();
                }
            }
            bitReader.ue();
            bitReader.u(1);
            int ue4 = bitReader.ue() + 1;
            int ue5 = bitReader.ue() + 1;
            int u2 = bitReader.u(1);
            if (u2 == 0) {
                bitReader.u(1);
            }
            bitReader.u(1);
            if (bitReader.u(1) == 1) {
                i5 = bitReader.ue();
                i = bitReader.ue();
                i3 = bitReader.ue();
                i2 = bitReader.ue();
            } else {
                i = 0;
                i2 = 0;
                i3 = 0;
            }
            int i8 = 2 - u2;
            int i9 = (ue4 * 16) - ((i5 + i) * 2);
            int i10 = ((ue5 * 16) * i8) - ((i3 + i2) * (i8 * 2));
            if (i9 > 0 && i10 > 0) {
                return new Dim(i9, i10);
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    private final void skipScalingList(BitReader r, int size) {
        int i = 8;
        int i2 = 8;
        for (int i3 = 0; i3 < size; i3++) {
            if (i != 0) {
                i = ((r.se() + i2) + 256) % 256;
            }
            if (i != 0) {
                i2 = i;
            }
        }
    }

    private final byte[] unescape(byte[] data, int from) {
        ArrayList arrayList = new ArrayList(data.length - from);
        while (true) {
            int i = 0;
            while (from < data.length) {
                byte b = data[from];
                if (i < 2 || b != 3) {
                    arrayList.add(Byte.valueOf(b));
                    i = b == 0 ? i + 1 : 0;
                    from++;
                }
            }
            return CollectionsKt.toByteArray(arrayList);
            from++;
        }
    }

    /* compiled from: H264Sps.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0007\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\b\u001a\u00020\u0006H\u0002J\u0006\u0010\t\u001a\u00020\u0006J\u000e\u0010\n\u001a\u00020\u00062\u0006\u0010\u000b\u001a\u00020\u0006J\u0006\u0010\f\u001a\u00020\u0006R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lio/basco/djiaoa/H264Sps$BitReader;", "", "data", "", "([B)V", "bitPos", "", "bytePos", "bit", "se", "u", "n", "ue", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class BitReader {
        private int bitPos;
        private int bytePos;
        private final byte[] data;

        public BitReader(byte[] data) {
            Intrinsics.checkNotNullParameter(data, "data");
            this.data = data;
        }

        public final int u(int n) {
            int i = 0;
            for (int i2 = 0; i2 < n; i2++) {
                i = (i << 1) | bit();
            }
            return i;
        }

        public final int ue() {
            int i = 0;
            while (bit() == 0) {
                i++;
            }
            if (i == 0) {
                return 0;
            }
            int i2 = 1;
            for (int i3 = 0; i3 < i; i3++) {
                i2 = (i2 << 1) | bit();
            }
            return i2 - 1;
        }

        public final int se() {
            int ue = ue();
            return (ue % 2 == 0 ? -1 : 1) * ((ue + 1) / 2);
        }

        private final int bit() {
            int i = this.bytePos;
            byte[] bArr = this.data;
            if (i >= bArr.length) {
                throw new IndexOutOfBoundsException("SPS bit overrun");
            }
            byte b = bArr[i];
            int i2 = this.bitPos;
            int i3 = (b >>> (7 - i2)) & 1;
            int i4 = i2 + 1;
            this.bitPos = i4;
            if (i4 == 8) {
                this.bitPos = 0;
                this.bytePos = i + 1;
            }
            return i3;
        }
    }
}
