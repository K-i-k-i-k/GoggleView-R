package mod.goggleview;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaCodec;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.webkit.WebView;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes3.dex */
public final class GvRec {
    private static final int K_KEY = 1;
    private static final int K_NON = 0;
    private static final int K_PPS = 3;
    private static final int K_SPS = 2;
    private static final int MAX_PENDING = 12582912;
    private static final String TAG = "GVrec";
    private static final long WINDOW_US = 28000000;
    private static volatile boolean active;
    private static volatile Context ctx;
    public static volatile long cutUs;
    private static Dialog dlg;
    private static HandlerThread ht;
    public static volatile boolean kept;
    private static volatile long lastCheck;
    private static volatile long lastFeed;
    public static volatile boolean mapExp;
    private static DataOutputStream out;
    public static volatile boolean pin;
    private static byte[] pps;
    private static volatile long rblDone;
    private static boolean rblStarted;
    private static long segStartUs;
    private static int seqCounter;
    private static byte[] sps;
    private static volatile WebView web;
    private static Handler wh;
    private static final AtomicInteger pending = new AtomicInteger();
    private static int cur = -1;
    private static final int[] seq = new int[2];

    public static void clearCut() {
        cutUs = 0L;
    }

    public static Context ctxPub() {
        return ctx;
    }

    public static void exportLast(Context context) {
        if (context != null) {
            try {
                File clipFile = clipFile(context);
                if (!clipFile.exists() || clipFile.length() <= 0) {
                    return;
                }
                long lastModified = clipFile.lastModified();
                SharedPreferences rblPrefs = rblPrefs(context);
                if (rblPrefs.getLong("rbl_exp", 0L) != lastModified) {
                    RepPop.export(context, clipFile, lastModified);
                    rblPrefs.edit().putLong("rbl_exp", lastModified).apply();
                }
            } catch (Throwable unused) {
            }
        }
    }

    public static void keep() {
        kept = has();
    }

    public static String labelRbl(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append("Replay Before Loss");
        if (rblOn(context)) {
            sb.append(' ');
            sb.append((char) 9745);
        }
        return sb.toString();
    }

    public static boolean live() {
        long j = lastFeed;
        return (j == 0 || GvScene.standby || SystemClock.elapsedRealtime() - j >= 3000) ? false : true;
    }

    public static void onMap(String str) {
        if (str == null || str.length() == 0) {
            mapExp = false;
            pin = false;
            discard();
            return;
        }
        pin = false;
        if (kept && has() && ctx != null) {
            kept = false;
            handler().post(new GvRecExp(ctx));
        } else {
            kept = false;
            mapExp = true;
            save();
        }
        pin = true;
    }

    public static void purgeOnExit(Context context) {
        ctx = null;
        web = null;
        kept = false;
        try {
            DataOutputStream dataOutputStream = out;
            if (dataOutputStream != null) {
                dataOutputStream.close();
            }
        } catch (Throwable th) {
        }
        out = null;
        try {
            handler().removeCallbacksAndMessages(null);
            rblStarted = false;
        } catch (Throwable th2) {
        }
        boolean z = false;
        try {
            String string = context.getSharedPreferences("goggleview_prefs", 0).getString("saved_map", "");
            if (string != null && string.length() > 0) {
                z = true;
            }
            File[] listFiles = new File(context.getFilesDir(), "gvrec").listFiles();
            if (listFiles != null) {
                for (File file : listFiles) {
                    if (!z || !file.getName().equals("clip.mp4")) {
                        file.delete();
                    }
                }
            }
        } catch (Throwable th3) {
        }
    }

    public static void rbl() {
        RblDl.tick();
        try {
            Context context = ctx;
            if (context != null) {
                rblOn(context);
                if (1 == 0) {
                    GvScene.reset();
                } else {
                    GvScene.sample();
                    if (!GvScene.standby) {
                        long j = lastFeed;
                        if (j != 0 && j != rblDone && SystemClock.elapsedRealtime() - j > 3000) {
                            rblDone = j;
                            save();
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
        handler().postDelayed(new GvRbl(), 500L);
    }

    public static boolean rblOn(Context context) {
        return rblPrefs(context).getBoolean("rbl_on", false);
    }

    private static SharedPreferences rblPrefs(Context context) {
        return context.getSharedPreferences("goggleview_prefs", 0);
    }

    public static void toggleRbl(Context context) {
        SharedPreferences rblPrefs = rblPrefs(context);
        boolean z = !rblOn(context);
        rblPrefs.edit().putBoolean("rbl_on", z).apply();
        rblDone = lastFeed;
        if (z) {
        }
        if (rblOn(context)) {
            handler().post(new GvRecExp(context));
            RblDl.showInfo(context);
        }
    }

    public static void unpin() {
        pin = false;
        mapExp = false;
    }

    private GvRec() {
    }

    public static void attach(Context context, WebView webView) {
        ctx = context;
        web = webView;
        lastCheck = 0L;
        if (!rblStarted) {
            rblStarted = true;
            rbl();
        }
    }

    private static synchronized Handler handler() {
        Handler handler;
        synchronized (GvRec.class) {
            if (wh == null) {
                ht = new HandlerThread("gvrec");
                ht.start();
                wh = new Handler(ht.getLooper());
            }
            handler = wh;
        }
        return handler;
    }

    private static File dir(Context context) {
        File file = new File(context.getFilesDir(), "gvrec");
        if (!file.exists()) {
            file.mkdirs();
        }
        return file;
    }

    private static File segFile(Context context, int i) {
        return new File(dir(context), "seg" + i + ".bin");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static File clipFile(Context context) {
        return new File(dir(context), "clip.mp4");
    }

    public static void feed(byte[] bArr) {
        final Context context;
        if (bArr != null && bArr.length >= 5 && (context = ctx) != null) {
            long elapsedRealtime = SystemClock.elapsedRealtime();
            lastFeed = elapsedRealtime;
            if (elapsedRealtime - lastCheck > 500) {
                lastCheck = elapsedRealtime;
                try {
                    SharedPreferences sharedPreferences = context.getSharedPreferences("goggleview_prefs", 0);
                    if (!sharedPreferences.getBoolean("map_on", false)) {
                        sharedPreferences.getBoolean("rbl_on", false);
                    }
                } catch (Throwable th) {
                }
                if (true != active) {
                    active = true;
                    handler().post(new Runnable() { // from class: mod.goggleview.GvRec.1
                        @Override // java.lang.Runnable
                        public void run() {
                            GvRec.reset(context);
                        }
                    });
                }
            }
            if (active && !GvScene.standby && RblDl.allow() && pending.get() <= MAX_PENDING) {
                final byte[] bArr2 = (byte[]) bArr.clone();
                final long elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos() / 1000;
                pending.addAndGet(bArr2.length);
                handler().post(new Runnable() { // from class: mod.goggleview.GvRec.2
                    @Override // java.lang.Runnable
                    public void run() {
                        GvRec.pending.addAndGet(-bArr2.length);
                        try {
                            GvRec.handle(context, bArr2, elapsedRealtimeNanos);
                        } catch (Throwable th2) {
                            Log.w(GvRec.TAG, "handle: " + th2);
                        }
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void reset(Context context) {
        try {
            if (out != null) {
                out.close();
            }
        } catch (Throwable th) {
        }
        out = null;
        cur = -1;
        seq[0] = 0;
        seq[1] = 0;
        seqCounter = 0;
        sps = null;
        pps = null;
        try {
            segFile(context, 0).delete();
            segFile(context, 1).delete();
        } catch (Throwable th2) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handle(Context context, byte[] bArr, long j) throws Exception {
        int length = bArr.length;
        ArrayList arrayList = new ArrayList();
        int i = -1;
        int i2 = 0;
        while (i2 + 2 < length) {
            if (bArr[i2] == 0 && bArr[i2 + 1] == 0 && bArr[i2 + 2] == 1) {
                if (i >= 0) {
                    arrayList.add(new int[]{i, i2});
                }
                i = i2 + 3;
                i2 += 3;
            } else {
                i2++;
            }
        }
        if (i >= 0) {
            arrayList.add(new int[]{i, length});
        } else {
            arrayList.add(new int[]{0, length});
        }
        for (int i3 = 0; i3 < arrayList.size(); i3++) {
            int i4 = ((int[]) arrayList.get(i3))[0];
            int i5 = ((int[]) arrayList.get(i3))[1];
            while (i5 > i4 && bArr[i5 - 1] == 0) {
                i5--;
            }
            if (i5 - i4 >= 2) {
                int i6 = bArr[i4] & 31;
                byte[] bArr2 = new byte[(i5 - i4) + 4];
                bArr2[3] = 1;
                System.arraycopy(bArr, i4, bArr2, 4, i5 - i4);
                onNal(context, i6, bArr2, j);
            }
        }
    }

    private static void onNal(Context context, int i, byte[] bArr, long j) throws Exception {
        if (i == 7) {
            sps = bArr;
            return;
        }
        if (i == 8) {
            pps = bArr;
            return;
        }
        if (i == 1 || i == 5) {
            boolean z = i == 5;
            if (out == null) {
                if (z && sps != null && pps != null) {
                    startSeg(context, j);
                } else {
                    return;
                }
            } else if (z && j - segStartUs >= WINDOW_US && sps != null && pps != null) {
                startSeg(context, j);
            }
            entry(z ? 1 : 0, j, bArr);
        }
    }

    private static void startSeg(Context context, long j) throws Exception {
        if (out != null) {
            out.flush();
            out.close();
            out = null;
        }
        cur = cur < 0 ? 0 : 1 - cur;
        out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(segFile(context, cur), false), 65536));
        int[] iArr = seq;
        int i = cur;
        int i2 = seqCounter + 1;
        seqCounter = i2;
        iArr[i] = i2;
        segStartUs = j;
        entry(2, j, sps);
        entry(3, j, pps);
    }

    private static void entry(int i, long j, byte[] bArr) throws Exception {
        out.writeByte(i);
        out.writeLong(j);
        out.writeInt(bArr.length);
        out.write(bArr);
    }

    public static boolean has() {
        Context context = ctx;
        if (context == null) {
            return false;
        }
        try {
            return clipFile(context).length() > 0;
        } catch (Throwable th) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void notifyJs() {
        final WebView webView = web;
        if (webView != null) {
            webView.post(new Runnable() { // from class: mod.goggleview.GvRec.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        webView.evaluateJavascript("window.gvClip&&window.gvClip()", null);
                    } catch (Throwable th) {
                    }
                }
            });
        }
    }

    public static void discard() {
        final Context context = ctx;
        if (context != null) {
            handler().post(new Runnable() { // from class: mod.goggleview.GvRec.4
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Context context2 = context;
                        GvRec.reset(context2);
                        GvRec.clipFile(context2).delete();
                        RepPop.cleanup(context2);
                        RepPop.wipe(context2);
                    } catch (Throwable th) {
                    }
                    GvRec.notifyJs();
                }
            });
        }
    }

    public static void save() {
        if (pin) {
            clearCut();
            return;
        }
        final Context context = ctx;
        if (context != null) {
            handler().post(new Runnable() { // from class: mod.goggleview.GvRec.5
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Context context2 = context;
                        System.currentTimeMillis();
                        GvRec.doSave(context2);
                        if (GvRec.rblOn(context2) || GvRec.mapExp) {
                            GvRec.exportLast(context2);
                        }
                    } catch (Throwable th) {
                        Log.w(GvRec.TAG, "save failed: " + th);
                    }
                    GvRec.mapExp = false;
                    GvRec.clearCut();
                    GvRec.notifyJs();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Finally extract failed */
    public static void doSave(Context context) throws Exception {
        int addTrack;
        int i;
        byte[] readBytes;
        int i2;
        if (out != null) {
            out.flush();
        }
        ArrayList arrayList = new ArrayList();
        for (int i3 = 0; i3 < 2; i3++) {
            if (seq[i3] > 0 && segFile(context, i3).length() > 0) {
                arrayList.add(Integer.valueOf(i3));
            }
        }
        if (arrayList.size() == 2 && seq[((Integer) arrayList.get(0)).intValue()] > seq[((Integer) arrayList.get(1)).intValue()]) {
            int intValue = ((Integer) arrayList.get(0)).intValue();
            arrayList.set(0, (Integer) arrayList.get(1));
            arrayList.set(1, Integer.valueOf(intValue));
        }
        if (arrayList.isEmpty()) {
            return;
        }
        RandomAccessFile[] randomAccessFileArr = new RandomAccessFile[2];
        try {
            ArrayList arrayList2 = new ArrayList();
            for (int i4 = 0; i4 < arrayList.size(); i4++) {
                int intValue2 = ((Integer) arrayList.get(i4)).intValue();
                randomAccessFileArr[intValue2] = new RandomAccessFile(segFile(context, intValue2), "r");
                long length = randomAccessFileArr[intValue2].length();
                long j = 0;
                while (13 + j <= length) {
                    randomAccessFileArr[intValue2].seek(j);
                    int readUnsignedByte = randomAccessFileArr[intValue2].readUnsignedByte();
                    long readLong = randomAccessFileArr[intValue2].readLong();
                    int readInt = randomAccessFileArr[intValue2].readInt();
                    if (readInt > 0 && 13 + j + readInt <= length) {
                        arrayList2.add(new long[]{intValue2, 13 + j, readInt, readLong, readUnsignedByte});
                        j += readInt + 13;
                    }
                }
            }
            long j2 = -1;
            int i5 = 0;
            while (i5 < arrayList2.size()) {
                long j3 = ((long[]) arrayList2.get(i5))[4];
                long j4 = (j3 == 0 || j3 == 1) ? ((long[]) arrayList2.get(i5))[3] : j2;
                i5++;
                j2 = j4;
            }
            if (j2 < 0) {
                for (int i6 = 0; i6 < 2; i6++) {
                    if (randomAccessFileArr[i6] != null) {
                        try {
                            randomAccessFileArr[i6].close();
                        } catch (Throwable th) {
                        }
                    }
                }
                return;
            }
            long j5 = cutUs;
            if (j5 > 0 && j5 < j2) {
                j2 = j5;
            }
            long j6 = j2 - WINDOW_US;
            int i7 = -1;
            int i8 = -1;
            int i9 = 0;
            while (i9 < arrayList2.size()) {
                long[] jArr = (long[]) arrayList2.get(i9);
                if (jArr[4] != 1) {
                    i2 = i8;
                } else if (jArr[3] <= j6) {
                    i2 = i8;
                    i7 = i9;
                } else {
                    i2 = i8 < 0 ? i9 : i8;
                }
                i9++;
                i8 = i2;
            }
            if (i7 < 0 && i8 < 0) {
                for (int i10 = 0; i10 < 2; i10++) {
                    if (randomAccessFileArr[i10] != null) {
                        try {
                            randomAccessFileArr[i10].close();
                        } catch (Throwable th2) {
                        }
                    }
                }
                return;
            }
            if (i7 < 0) {
                i7 = i8;
            } else if (i8 >= 0) {
                long j7 = j6 - ((long[]) arrayList2.get(i7))[3];
                long j8 = ((long[]) arrayList2.get(i8))[3] - j6;
                if (1 >= 0) {
                    i7 = i8;
                }
            }
            byte[] bArr = null;
            byte[] bArr2 = null;
            int i11 = i7;
            while (i11 >= 0 && (bArr == null || bArr2 == null)) {
                long[] jArr2 = (long[]) arrayList2.get(i11);
                if (jArr2[4] == 2 && bArr == null) {
                    bArr = readBytes(randomAccessFileArr, jArr2);
                    readBytes = bArr2;
                } else {
                    readBytes = (jArr2[4] == 3 && bArr2 == null) ? readBytes(randomAccessFileArr, jArr2) : bArr2;
                }
                i11--;
                bArr2 = readBytes;
            }
            if (bArr == null || bArr2 == null) {
                for (int i12 = 0; i12 < 2; i12++) {
                    if (randomAccessFileArr[i12] != null) {
                        try {
                            randomAccessFileArr[i12].close();
                        } catch (Throwable th3) {
                        }
                    }
                }
                return;
            }
            int[] parseSps = parseSps(bArr);
            int i13 = parseSps != null ? parseSps[0] : 1280;
            int i14 = parseSps != null ? parseSps[1] : 720;
            File file = new File(dir(context), "clip_tmp.mp4");
            file.delete();
            MediaFormat createVideoFormat = MediaFormat.createVideoFormat("video/avc", i13, i14);
            createVideoFormat.setByteBuffer("csd-0", ByteBuffer.wrap(bArr));
            createVideoFormat.setByteBuffer("csd-1", ByteBuffer.wrap(bArr2));
            MediaMuxer mediaMuxer = new MediaMuxer(file.getAbsolutePath(), 0);
            boolean z = false;
            int i15 = 0;
            try {
                addTrack = mediaMuxer.addTrack(createVideoFormat);
                mediaMuxer.start();
            } catch (Throwable th4) {
                th = th4;
            }
            try {
                long j9 = ((long[]) arrayList2.get(i7))[3];
                long j10 = -1;
                MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
                int i16 = i7;
                while (i16 < arrayList2.size()) {
                    long[] jArr3 = (long[]) arrayList2.get(i16);
                    long j11 = cutUs;
                    if (j11 <= 0 || jArr3[3] < j11) {
                        if (jArr3[4] == 0 || jArr3[4] == 1) {
                            byte[] readBytes2 = readBytes(randomAccessFileArr, jArr3);
                            long j12 = jArr3[3] - j9;
                            if (j12 <= 27950000) {
                                j10 = j12 <= j10 ? j10 + 1 : j12;
                                bufferInfo.set(0, readBytes2.length, j10, jArr3[4] == 1 ? 1 : 0);
                                mediaMuxer.writeSampleData(addTrack, ByteBuffer.wrap(readBytes2), bufferInfo);
                                i = i15 + 1;
                            }
                        } else {
                            i = i15;
                        }
                        i16++;
                        i15 = i;
                    }
                }
                try {
                    mediaMuxer.stop();
                } catch (Throwable th5) {
                    Log.w(TAG, "mux stop: " + th5);
                }
                try {
                    mediaMuxer.release();
                } catch (Throwable th6) {
                }
                if (i15 <= 0 || file.length() <= 0) {
                    file.delete();
                } else {
                    File clipFile = clipFile(context);
                    clipFile.delete();
                    file.renameTo(clipFile);
                    Log.w(TAG, "clip saved frames=" + i15 + " " + i13 + "x" + i14);
                }
                for (int i17 = 0; i17 < 2; i17++) {
                    if (randomAccessFileArr[i17] != null) {
                        try {
                            randomAccessFileArr[i17].close();
                        } catch (Throwable th7) {
                        }
                    }
                }
            } catch (Throwable th8) {
                th = th8;
                z = true;
                if (z) {
                    try {
                        mediaMuxer.stop();
                    } catch (Throwable th9) {
                        Log.w(TAG, "mux stop: " + th9);
                    }
                }
                try {
                    mediaMuxer.release();
                } catch (Throwable th10) {
                }
                throw th;
            }
        } catch (Throwable th11) {
            for (int i18 = 0; i18 < 2; i18++) {
                if (randomAccessFileArr[i18] != null) {
                    try {
                        randomAccessFileArr[i18].close();
                    } catch (Throwable th12) {
                    }
                }
            }
            throw th11;
        }
    }

    private static byte[] readBytes(RandomAccessFile[] randomAccessFileArr, long[] jArr) throws Exception {
        RandomAccessFile randomAccessFile = randomAccessFileArr[(int) jArr[0]];
        byte[] bArr = new byte[(int) jArr[2]];
        randomAccessFile.seek(jArr[1]);
        randomAccessFile.readFully(bArr);
        return bArr;
    }

    private static final class Bits {
        final byte[] d;
        int p;

        Bits(byte[] bArr) {
            this.d = bArr;
        }

        int u1() {
            int i = this.p >> 3;
            if (i >= this.d.length) {
                throw new RuntimeException("eof");
            }
            int i2 = (this.d[i] >> (7 - (this.p & 7))) & 1;
            this.p++;
            return i2;
        }

        int u(int i) {
            int i2 = 0;
            int i3 = 0;
            while (i2 < i) {
                i2++;
                i3 = (i3 << 1) | u1();
            }
            return i3;
        }

        int ue() {
            int i = 0;
            while (u1() == 0) {
                i++;
                if (i > 31) {
                    throw new RuntimeException("ue");
                }
            }
            if (i == 0) {
                return 0;
            }
            return (int) (u(i) + ((1 << i) - 1));
        }

        int se() {
            int ue = ue();
            int i = (ue + 1) >> 1;
            return (ue & 1) == 1 ? i : -i;
        }
    }

    private static void skipScaling(Bits bits, int i) {
        int i2 = 8;
        int i3 = 8;
        for (int i4 = 0; i4 < i; i4++) {
            if (i2 != 0) {
                i2 = ((bits.se() + i3) + 256) % 256;
            }
            if (i2 != 0) {
                i3 = i2;
            }
        }
    }

    static int[] parseSps(byte[] bArr) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        try {
            byte[] bArr2 = new byte[bArr.length - 5];
            int i7 = 5;
            int i8 = 0;
            int i9 = 0;
            while (i7 < bArr.length) {
                byte b = bArr[i7];
                if (i8 < 2 || b != 3) {
                    int i10 = i9 + 1;
                    bArr2[i9] = b;
                    i6 = b == 0 ? i8 + 1 : 0;
                    i9 = i10;
                } else {
                    i6 = 0;
                }
                i7++;
                i8 = i6;
            }
            byte[] bArr3 = new byte[i9];
            System.arraycopy(bArr2, 0, bArr3, 0, i9);
            Bits bits = new Bits(bArr3);
            int u = bits.u(8);
            bits.u(8);
            bits.u(8);
            bits.ue();
            if (u == 100 || u == 110 || u == 122 || u == 244 || u == 44 || u == 83 || u == 86 || u == 118 || u == 128 || u == 138 || u == 139 || u == 134 || u == 135) {
                int ue = bits.ue();
                if (ue == 3) {
                    bits.u1();
                }
                bits.ue();
                bits.ue();
                bits.u1();
                if (bits.u1() == 1) {
                    int i11 = ue != 3 ? 8 : 12;
                    int i12 = 0;
                    while (i12 < i11) {
                        if (bits.u1() == 1) {
                            skipScaling(bits, i12 < 6 ? 16 : 64);
                        }
                        i12++;
                    }
                }
                i = ue;
            } else {
                i = 1;
            }
            bits.ue();
            int ue2 = bits.ue();
            if (ue2 == 0) {
                bits.ue();
            } else if (ue2 == 1) {
                bits.u1();
                bits.se();
                bits.se();
                int ue3 = bits.ue();
                for (int i13 = 0; i13 < ue3; i13++) {
                    bits.se();
                }
            }
            bits.ue();
            bits.u1();
            int ue4 = bits.ue() + 1;
            int ue5 = bits.ue() + 1;
            int u1 = bits.u1();
            if (u1 == 0) {
                bits.u1();
            }
            bits.u1();
            if (bits.u1() == 1) {
                i5 = bits.ue();
                i4 = bits.ue();
                int ue6 = bits.ue();
                i2 = bits.ue();
                i3 = ue6;
            } else {
                i2 = 0;
                i3 = 0;
                i4 = 0;
                i5 = 0;
            }
            int i14 = (ue4 * 16) - (((i == 1 || i == 2) ? 2 : 1) * (i4 + i5));
            int i15 = (((2 - u1) * ue5) * 16) - (((i == 1 ? 2 : 1) * (2 - u1)) * (i2 + i3));
            if (i14 < 16 || i15 < 16 || i14 > 8192 || i15 > 8192) {
                return null;
            }
            return new int[]{i14, i15};
        } catch (Throwable th) {
            return null;
        }
    }

    private static int dp(Context context, int i) {
        return (int) ((i * context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static void replay() {
        final Context context = ctx;
        if (context instanceof Activity) {
            new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: mod.goggleview.GvRec.6
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        GvRec.show((Activity) context);
                    } catch (Throwable th) {
                        Log.w(GvRec.TAG, "replay: " + th);
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void show(Activity activity) {
        File clipFile = clipFile(activity);
        if (clipFile.exists() && clipFile.length() != 0) {
            if (dlg != null) {
                try {
                    dlg.dismiss();
                } catch (Throwable th) {
                }
                dlg = null;
            }
            dlg = RepPop.make(activity, clipFile);
        }
    }
}
