package mod.goggleview;

import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.os.SystemClock;
import fi.iki.elonen.NanoHTTPD;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Random;
import kotlin.UByte;

/* loaded from: classes3.dex */
public final class WifiRx implements Runnable {
    private static WifiRx inst;
    private final MainActivity act;
    private int cBad;
    private int cDrop;
    private int cFrm;
    private int cIdr;
    private int cOth;
    private int cPkt;
    private int cPps;
    private int cProbe;
    private int cRaw;
    private int cReq;
    private int cSl;
    private int cSps;
    private DatagramPacket dp;
    private int[] fmTick;
    private long[] fmTime;
    private int gs;
    private boolean haveDel;
    private boolean haveSeq;
    private boolean haveSess;
    private int hi;
    private long lastAck;
    private int lastDel;
    private long lastForce;
    private long lastIdr;
    private long lastLog;
    private long lastProbe;
    private long lastStatus;
    private long lastVideo;
    private final int mode;
    private byte[] rbuf;
    private boolean receiving;
    private InetSocketAddress remote;
    private Random rnd;
    private volatile boolean run;
    private int[] sCnt;
    private byte[][][] sFr;
    private int[] sGot;
    private int[] sId;
    private long[] sTime;
    private long sessStart;
    private int session;
    private DatagramSocket sock;
    private int spsHash;
    private boolean spsSeen;
    private byte[] st;
    private int[] t1Tick;
    private int tick;
    private byte[] tier;

    public WifiRx(MainActivity mainActivity) {
        this(mainActivity, 0);
    }

    public WifiRx(MainActivity mainActivity, int i) {
        this.act = mainActivity;
        this.mode = i;
        if (i != 0) {
            return;
        }
        this.rbuf = new byte[4096];
        this.st = new byte[NanoHTTPD.HTTPSession.BUFSIZE];
        this.fmTick = new int[NanoHTTPD.HTTPSession.BUFSIZE];
        this.fmTime = new long[NanoHTTPD.HTTPSession.BUFSIZE];
        this.tier = new byte[NanoHTTPD.HTTPSession.BUFSIZE];
        this.t1Tick = new int[NanoHTTPD.HTTPSession.BUFSIZE];
        this.sId = new int[8];
        this.sCnt = new int[8];
        this.sGot = new int[8];
        this.sTime = new long[8];
        this.sFr = new byte[8][][];
    }

    private byte[] ack0() {
        byte[] bArr = new byte[34];
        bArr[0] = 34;
        bArr[1] = 128;
        int i = this.gs;
        bArr[2] = (byte) i;
        bArr[3] = (byte) (i >> 8);
        bArr[6] = 4;
        int i2 = this.hi << 3;
        byte b = (byte) i2;
        bArr[8] = b;
        bArr[10] = b;
        byte b2 = (byte) (i2 >> 8);
        bArr[9] = b2;
        bArr[11] = b2;
        bArr[7] = (byte) xor(bArr);
        return bArr;
    }

    /* JADX WARN: Type inference failed for: r9v0 */
    /* JADX WARN: Type inference failed for: r9v2, types: [int] */
    private byte[] ackMap(int i) {
        int i2 = i + 1;
        if (i2 < 32) {
            i2 = 32;
        }
        if (i2 > 98) {
            i2 = 98;
        }
        int newK = i2 - newK();
        if (newK < 64) {
            newK = 64;
        }
        if (newK > 98) {
            newK = 98;
        }
        int i3 = newK <= i2 ? newK : i2;
        int i4 = this.hi - i2;
        byte[] bArr = new byte[i3];
        byte[] bArr2 = new byte[i3];
        byte[] bArr3 = this.st;
        int i5 = this.tick;
        for (int i6 = 0; i6 < i3; i6++) {
            int i7 = (i4 + i6 + 1) & 8191;
            byte b = bArr3[i7];
            if (b == 1) {
                bArr2[i6] = 3;
            } else if (b == 2 && (i2 - i6) - 1 >= 4 && i5 - this.fmTick[i7] >= 1) {
                byte b2 = this.tier[i7];
                if (b2 < 2) {
                    if (b2 != 1) {
                        bArr[i6] = 1;
                    } else if (i5 - this.t1Tick[i7] < 2) {
                        bArr[i6] = 1;
                    }
                }
                bArr[i6] = 2;
            }
        }
        int i8 = 0;
        byte b3 = 2;
        do {
            for (int i9 = 0; i9 < i3 && i8 < 24; i9++) {
                if (bArr[i9] == b3) {
                    bArr2[i9] = b3;
                    i8++;
                    int i10 = (i4 + i9 + 1) & 8191;
                    byte[] bArr4 = this.tier;
                    if (b3 != 1) {
                        bArr4[i10] = b3;
                    } else if (bArr4[i10] == 0) {
                        bArr4[i10] = 1;
                        this.t1Tick[i10] = this.tick;
                    }
                }
            }
            b3--;
        } while (b3 > 0);
        this.cReq += i8;
        byte[] bArr5 = new byte[((i3 + 3) >> 2) + 34];
        for (int i11 = 0; i11 < i3; i11++) {
            int i12 = (i11 >> 2) + 16;
            bArr5[i12] = ((bArr2[i11] & 3) << ((i11 & 3) << 1)) | bArr5[i12];
        }
        int length = bArr5.length | 32768;
        bArr5[0] = (byte) length;
        bArr5[1] = (byte) (length >> 8);
        int i13 = this.gs;
        bArr5[2] = (byte) i13;
        bArr5[3] = (byte) (i13 >> 8);
        bArr5[6] = 4;
        int i14 = i4 << 3;
        bArr5[8] = (byte) i14;
        bArr5[9] = (byte) (i14 >> 8);
        int i15 = this.hi << 3;
        bArr5[10] = (byte) i15;
        bArr5[11] = (byte) (i15 >> 8);
        bArr5[12] = (byte) i3;
        bArr5[14] = 1;
        bArr5[7] = (byte) xor(bArr5);
        return bArr5;
    }

    private boolean anyComplete() {
        int[] iArr = this.sId;
        int[] iArr2 = this.sGot;
        int[] iArr3 = this.sCnt;
        for (int i = 0; i < 8; i++) {
            if (iArr[i] >= 0 && iArr2[i] == iArr3[i]) {
                return true;
            }
        }
        return false;
    }

    private void closeSock() {
        DatagramSocket datagramSocket = this.sock;
        this.sock = null;
        if (datagramSocket != null) {
            try {
                datagramSocket.close();
            } catch (Throwable unused) {
            }
        }
    }

    private void deliverSlot(int i) {
        byte[][] bArr = this.sFr[i];
        int i2 = this.sCnt[i];
        int i3 = 0;
        for (int i4 = 0; i4 < i2; i4++) {
            i3 += bArr[i4].length;
        }
        byte[] bArr2 = new byte[i3];
        int i5 = 0;
        for (int i6 = 0; i6 < i2; i6++) {
            byte[] bArr3 = bArr[i6];
            int length = bArr3.length;
            System.arraycopy(bArr3, 0, bArr2, i5, length);
            i5 += length;
        }
        int[] iArr = this.sId;
        this.lastDel = iArr[i];
        iArr[i] = -1;
        this.cFrm++;
        scan(bArr2, i3);
        this.act.wifiFeed(bArr2, i3);
        long elapsedRealtime = SystemClock.elapsedRealtime();
        this.lastVideo = elapsedRealtime;
        if (this.receiving) {
            return;
        }
        this.receiving = true;
        this.lastStatus = elapsedRealtime;
        post(1);
    }

    private void dropSlot(int i) {
        int[] iArr = this.sId;
        this.lastDel = iArr[i];
        iArr[i] = -1;
        this.cDrop++;
    }

    private void expire() {
        this.tick++;
        long elapsedRealtime = SystemClock.elapsedRealtime();
        int i = this.hi;
        byte[] bArr = this.st;
        long[] jArr = this.fmTime;
        long expireMs = WifiTune.expireMs();
        for (int i2 = 0; i2 < 200; i2++) {
            int i3 = (i - i2) & 8191;
            if (bArr[i3] == 2 && elapsedRealtime - jArr[i3] > expireMs) {
                bArr[i3] = 3;
            }
        }
    }

    private int findSlot(int i) {
        int[] iArr = this.sId;
        for (int i2 = 0; i2 < 8; i2++) {
            if (iArr[i2] == i) {
                return i2;
            }
        }
        return -1;
    }

    private int freeSlot() {
        int[] iArr = this.sId;
        for (int i = 0; i < 8; i++) {
            if (iArr[i] < 0) {
                return i;
            }
        }
        return -1;
    }

    public static String liveStat() {
        WifiRx wifiRx = inst;
        if (wifiRx == null) {
            return "No Wi-Fi link yet";
        }
        int i = wifiRx.cFrm;
        int i2 = wifiRx.cDrop;
        int i3 = wifiRx.cReq;
        int i4 = i + i2;
        if (i4 == 0) {
            i4 = 1;
        }
        int i5 = (i2 * 1000) / i4;
        return "Dropped " + i2 + " frames (" + (i5 / 10) + "." + (i5 % 10) + "%), resend requests " + i3;
    }

    private void logFirst(int i) {
        StringBuilder sb = new StringBuilder();
        sb.append("Wi-Fi first datagram len=");
        sb.append(i);
        sb.append(" hdr=");
        byte[] bArr = this.rbuf;
        if (i > 24) {
            i = 24;
        }
        for (int i2 = 0; i2 < i; i2++) {
            sb.append(Integer.toHexString(bArr[i2] & UByte.MAX_VALUE));
            sb.append(" ");
        }
        GvMap.log(sb.toString());
    }

    private void logStats() {
        GvMap.log("Wi-Fi stats raw=" + this.cRaw + " bad=" + this.cBad + " pkt=" + this.cPkt + " frames=" + this.cFrm + " dropped=" + this.cDrop + " rtxReq=" + this.cReq + " probes=" + this.cProbe + " nalSps=" + this.cSps + " nalPps=" + this.cPps + " nalIdr=" + this.cIdr + " nalSlice=" + this.cSl + " nalOther=" + this.cOth);
        GvMap.log(this.act.wifiDec());
    }

    private void loop() {
        this.rnd = new Random();
        resetState();
        while (this.run) {
            try {
                if (this.sock != null || open()) {
                    long elapsedRealtime = SystemClock.elapsedRealtime();
                    if (this.receiving) {
                        if (elapsedRealtime - this.lastVideo > 3000) {
                            post(2);
                            resetState();
                        }
                    } else if (elapsedRealtime - this.lastProbe >= 1000) {
                        sendProbe();
                        this.lastProbe = elapsedRealtime;
                        if (elapsedRealtime - this.sessStart >= 5000) {
                            newSession();
                        }
                    }
                    recvOnce();
                    pump();
                    long elapsedRealtime2 = SystemClock.elapsedRealtime();
                    if (this.haveSess && elapsedRealtime2 - this.lastAck >= WifiTune.ackMs()) {
                        sendAck();
                        this.lastAck = elapsedRealtime2;
                    }
                    if (elapsedRealtime2 - this.lastLog >= 2000) {
                        this.lastLog = elapsedRealtime2;
                        logStats();
                    }
                    if (this.receiving && elapsedRealtime2 - this.lastStatus >= 1000) {
                        post(1);
                        this.lastStatus = elapsedRealtime2;
                    }
                } else {
                    nap();
                }
            } catch (Throwable th) {
                if (!this.run) {
                    break;
                }
                GvMap.log("Wi-Fi: error " + th);
                if (this.receiving) {
                    post(2);
                }
                resetState();
                nap();
            }
        }
        closeSock();
    }

    private void markGap(int i) {
        int i2 = this.hi;
        byte[] bArr = this.st;
        int[] iArr = this.fmTick;
        long[] jArr = this.fmTime;
        byte[] bArr2 = this.tier;
        int i3 = this.tick;
        long elapsedRealtime = SystemClock.elapsedRealtime();
        for (int i4 = 1; i4 < i; i4++) {
            if ((i - i4) - 1 < 200) {
                int i5 = (i2 + i4) & 8191;
                bArr[i5] = 2;
                iArr[i5] = i3;
                jArr[i5] = elapsedRealtime;
                bArr2[i5] = 0;
            }
        }
    }

    private void nap() {
        try {
            Thread.sleep(1000L);
        } catch (Throwable unused) {
        }
    }

    private int newK() {
        int i = this.hi;
        byte[] bArr = this.st;
        for (int i2 = 0; i2 < 200; i2++) {
            if (bArr[(i - i2) & 8191] == 2) {
                return i2;
            }
        }
        return 0;
    }

    private void newSession() {
        this.session = (this.rnd.nextInt() & 65535) | 1;
        this.sessStart = SystemClock.elapsedRealtime();
    }

    private int newSlot(int i, int i2) {
        int freeSlot = freeSlot();
        if (freeSlot < 0) {
            freeSlot = oldestSlot();
            dropSlot(freeSlot);
        }
        this.sId[freeSlot] = i;
        this.sCnt[freeSlot] = i2;
        this.sGot[freeSlot] = 0;
        this.sTime[freeSlot] = SystemClock.elapsedRealtime();
        byte[][][] bArr = this.sFr;
        byte[][] bArr2 = bArr[freeSlot];
        if (bArr2 == null) {
            bArr[freeSlot] = new byte[128][];
        } else {
            Arrays.fill(bArr2, (Object) null);
        }
        return freeSlot;
    }

    private int oldK() {
        int i = this.hi;
        byte[] bArr = this.st;
        for (int i2 = 199; i2 >= 0; i2--) {
            if (bArr[(i - i2) & 8191] == 2) {
                return i2;
            }
        }
        return -1;
    }

    private int oldestSlot() {
        int ordOf;
        int[] iArr = this.sId;
        int i = 256;
        int i2 = -1;
        for (int i3 = 0; i3 < 8; i3++) {
            int i4 = iArr[i3];
            if (i4 >= 0 && (ordOf = ordOf(i4)) < i) {
                i = ordOf;
                i2 = i3;
            }
        }
        return i2;
    }

    private void onPacket(int i) {
        int i2 = this.cRaw + 1;
        this.cRaw = i2;
        if (i2 == 1) {
            logFirst(i);
        }
        if (i >= 8) {
            byte[] bArr = this.rbuf;
            if (this.dp.getAddress().equals(this.remote.getAddress()) && (((bArr[0] & UByte.MAX_VALUE) | ((bArr[1] & UByte.MAX_VALUE) << 8)) & 32767) == i && xor(bArr) == (bArr[7] & UByte.MAX_VALUE)) {
                if ((bArr[6] & UByte.MAX_VALUE) == 2) {
                    this.gs = (bArr[2] & UByte.MAX_VALUE) | ((bArr[3] & UByte.MAX_VALUE) << 8);
                    this.haveSess = true;
                    this.cPkt++;
                    track((((bArr[4] & UByte.MAX_VALUE) | ((bArr[5] & UByte.MAX_VALUE) << 8)) >>> 3) & 8191);
                    onVideo(i);
                    return;
                }
                return;
            }
        }
        this.cBad++;
    }

    private void onVideo(int i) {
        if (i >= 20) {
            byte[] bArr = this.rbuf;
            int i2 = bArr[16] & UByte.MAX_VALUE;
            int i3 = bArr[17] & UByte.MAX_VALUE;
            int i4 = i3 & 127;
            int i5 = i3 >>> 7;
            int i6 = bArr[18] & UByte.MAX_VALUE;
            int i7 = ((((bArr[19] & UByte.MAX_VALUE) << 8) | i6) << 1) | i5;
            if (i4 > 0) {
                if (i7 >= i4) {
                    i7 = ((i6 & 31) << 1) | i5;
                }
                if (i7 < 0 || i7 >= i4) {
                    return;
                }
                if (!this.haveDel) {
                    this.lastDel = (i2 - 1) & 255;
                    this.haveDel = true;
                }
                if (ordOf(i2) < 128) {
                    int findSlot = findSlot(i2);
                    if (findSlot < 0) {
                        findSlot = newSlot(i2, i4);
                    } else if (this.sCnt[findSlot] != i4) {
                        return;
                    }
                    byte[][] bArr2 = this.sFr[findSlot];
                    if (bArr2[i7] == null) {
                        bArr2[i7] = Arrays.copyOfRange(bArr, 20, i);
                        int[] iArr = this.sGot;
                        iArr[findSlot] = iArr[findSlot] + 1;
                    }
                    pump();
                }
            }
        }
    }

    private boolean open() {
        Network[] allNetworks;
        ConnectivityManager connectivityManager = (ConnectivityManager) this.act.getSystemService("connectivity");
        if (connectivityManager == null || (allNetworks = connectivityManager.getAllNetworks()) == null) {
            return false;
        }
        int length = allNetworks.length;
        int i = 0;
        while (i < length) {
            Network network = allNetworks[i];
            i++;
            LinkProperties linkProperties = connectivityManager.getLinkProperties(network);
            if (linkProperties != null) {
                Iterator<LinkAddress> it = linkProperties.getLinkAddresses().iterator();
                while (it.hasNext()) {
                    InetAddress address = it.next().getAddress();
                    if (address instanceof Inet4Address) {
                        String hostAddress = address.getHostAddress();
                        if (hostAddress.startsWith("192.168.2.") && !hostAddress.equals("192.168.2.1")) {
                            DatagramSocket datagramSocket = new DatagramSocket((SocketAddress) null);
                            datagramSocket.setReuseAddress(true);
                            network.bindSocket(datagramSocket);
                            datagramSocket.setReceiveBufferSize(WifiTune.bufBytes());
                            datagramSocket.bind(new InetSocketAddress(address, 12346));
                            datagramSocket.setSoTimeout(20);
                            this.remote = new InetSocketAddress(InetAddress.getByName("192.168.2.1"), 9003);
                            this.dp = new DatagramPacket(this.rbuf, 4096);
                            this.sock = datagramSocket;
                            GvMap.log("Wi-Fi: goggles socket bound " + address);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private int ordOf(int i) {
        return ((i - this.lastDel) - 1) & 255;
    }

    private void post(int i) {
        MainActivity mainActivity = this.act;
        mainActivity.wifiPost(new WifiRx(mainActivity, i));
    }

    private void pump() {
        while (true) {
            long elapsedRealtime = SystemClock.elapsedRealtime();
            int oldestSlot = oldestSlot();
            if (oldestSlot < 0) {
                return;
            }
            if (this.sGot[oldestSlot] == this.sCnt[oldestSlot]) {
                deliverSlot(oldestSlot);
            } else {
                long j = elapsedRealtime - this.sTime[oldestSlot];
                if (j <= 300 && (j <= WifiTune.frameWaitMs() || !anyComplete())) {
                    return;
                } else {
                    dropSlot(oldestSlot);
                }
            }
        }
    }

    private void recvOnce() {
        try {
            DatagramSocket datagramSocket = this.sock;
            if (datagramSocket != null) {
                DatagramPacket datagramPacket = this.dp;
                datagramPacket.setLength(4096);
                datagramSocket.receive(datagramPacket);
                onPacket(datagramPacket.getLength());
            }
        } catch (SocketTimeoutException unused) {
        }
    }

    private void resetState() {
        closeSock();
        this.receiving = false;
        this.haveSess = false;
        this.haveSeq = false;
        this.haveDel = false;
        this.hi = 0;
        this.tick = 0;
        this.lastDel = 0;
        this.cRaw = 0;
        this.spsSeen = false;
        this.spsHash = 0;
        this.lastIdr = 0L;
        this.lastForce = 0L;
        this.lastProbe = 0L;
        this.lastAck = 0L;
        Arrays.fill(this.st, (byte) 0);
        Arrays.fill(this.sId, -1);
        newSession();
    }

    private void scan(byte[] bArr, int i) {
        long elapsedRealtime = SystemClock.elapsedRealtime();
        int i2 = 0;
        int i3 = i - 4;
        while (i2 < i3) {
            if (bArr[i2] == 0 && bArr[i2 + 1] == 0 && bArr[i2 + 2] == 1) {
                int i4 = i2 + 3;
                int i5 = bArr[i4] & 31;
                if (i5 == 5) {
                    this.cIdr++;
                    this.lastIdr = elapsedRealtime;
                } else if (i5 == 7) {
                    this.cSps++;
                    this.spsSeen = true;
                    if (this.lastIdr == 0) {
                        this.lastIdr = elapsedRealtime;
                    }
                    spsCheck(bArr, i4, i);
                } else if (i5 == 8) {
                    this.cPps++;
                } else if (i5 == 1) {
                    this.cSl++;
                } else {
                    this.cOth++;
                }
                i2 += 3;
            } else {
                i2++;
            }
        }
        if (!this.spsSeen || elapsedRealtime - this.lastIdr <= 1500 || elapsedRealtime - this.lastForce <= 500) {
            return;
        }
        this.lastForce = elapsedRealtime;
        this.act.wifiForce();
    }

    private void sendAck() {
        expire();
        int oldK = oldK();
        tx(oldK >= 0 ? ackMap(oldK) : ack0());
    }

    private void sendProbe() {
        this.cProbe++;
        byte[] bArr = {48, Byte.MIN_VALUE, 58, -35, 0, 0, 0, 87, -48, -23, 100, 0, 100, 0, -64, 5, 20, 0, 0, 10, 0, 100, 0, 100, 0, -64, 5, 20, 0, 0, 100, 0, 20, 0, 100, 0, -64, 5, 20, 0, 0, 100, 0, 1, 1, 4, 10, 2};
        int i = this.session;
        bArr[2] = (byte) i;
        bArr[3] = (byte) (i >> 8);
        bArr[7] = (byte) xor(bArr);
        tx(bArr);
    }

    public static void shutdown() {
        WifiRx wifiRx = inst;
        if (wifiRx != null) {
            wifiRx.run = false;
            wifiRx.closeSock();
            inst = null;
        }
    }

    private void spsCheck(byte[] bArr, int i, int i2) {
        int i3 = 0;
        for (int i4 = 0; i4 < 40; i4++) {
            int i5 = i + i4;
            if (i5 >= i2) {
                break;
            }
            i3 = (i3 * 31) + bArr[i5];
        }
        if (i3 != this.spsHash) {
            this.spsHash = i3;
            StringBuilder sb = new StringBuilder();
            sb.append("Wi-Fi SPS changed hash=");
            sb.append(i3);
            sb.append(" hex=");
            for (int i6 = 0; i6 < 24; i6++) {
                int i7 = i + i6;
                if (i7 >= i2) {
                    break;
                }
                sb.append(Integer.toHexString(bArr[i7] & UByte.MAX_VALUE));
                sb.append(" ");
            }
            GvMap.log(sb.toString());
        }
    }

    private void track(int i) {
        if (!this.haveSeq) {
            this.hi = i;
            this.haveSeq = true;
            this.st[i] = 1;
            return;
        }
        int i2 = this.hi;
        int i3 = (i - i2) & 8191;
        byte[] bArr = this.st;
        if (i3 == 0) {
            bArr[i] = 1;
            return;
        }
        if (i3 < 4096) {
            markGap(i3);
            bArr[i] = 1;
            this.hi = i;
        } else if (((i2 - i) & 8191) < 200) {
            bArr[i] = 1;
        }
    }

    private void tx(byte[] bArr) {
        DatagramSocket datagramSocket = this.sock;
        if (datagramSocket != null) {
            datagramSocket.send(new DatagramPacket(bArr, bArr.length, this.remote));
        }
    }

    private static int xor(byte[] bArr) {
        int i = 0;
        for (int i2 = 0; i2 < 7; i2++) {
            i ^= bArr[i2] & UByte.MAX_VALUE;
        }
        return i & 255;
    }

    @Override // java.lang.Runnable
    public void run() {
        int i = this.mode;
        if (i != 0) {
            this.act.wifiUi(i);
            return;
        }
        WifiBoost.up(this.act);
        loop();
        WifiBoost.down();
    }

    public void start() {
        inst = this;
        this.run = true;
        Thread thread = new Thread(this, "wifi-rx");
        thread.setDaemon(true);
        thread.start();
    }
}
