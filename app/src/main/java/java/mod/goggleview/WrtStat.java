package mod.goggleview;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.webrtc.MediaStreamTrack;
import org.webrtc.PeerConnection;
import org.webrtc.RTCStats;
import org.webrtc.RTCStatsCollectorCallback;
import org.webrtc.RTCStatsReport;

/* loaded from: classes2.dex */
public final class WrtStat implements RTCStatsCollectorCallback {
    static final ConcurrentHashMap M = new ConcurrentHashMap();
    private final PeerConnection pc;

    WrtStat(PeerConnection peerConnection) {
        this.pc = peerConnection;
    }

    public static String poll(ConcurrentHashMap concurrentHashMap) {
        ConcurrentHashMap concurrentHashMap2 = M;
        try {
            Iterator it = concurrentHashMap2.keySet().iterator();
            while (it.hasNext()) {
                if (!concurrentHashMap.containsValue(it.next())) {
                    it.remove();
                }
            }
            for (PeerConnection peerConnection : concurrentHashMap.values()) {
                peerConnection.getStats(new WrtStat(peerConnection));
            }
        } catch (Throwable unused) {
        }
        long j = 0;
        long j2 = 0;
        for (long[] jArr : concurrentHashMap2.values()) {
            j += jArr[0];
            j2 += jArr[1];
        }
        return j + "|" + j2 + "|" + concurrentHashMap.size();
    }

    @Override // org.webrtc.RTCStatsCollectorCallback
    public void onStatsDelivered(RTCStatsReport rTCStatsReport) {
        long j = 0;
        long j2 = 0;
        try {
            for (RTCStats rTCStats : rTCStatsReport.getStatsMap().values()) {
                if ("outbound-rtp".equals(rTCStats.getType())) {
                    Map<String, Object> members = rTCStats.getMembers();
                    if (MediaStreamTrack.VIDEO_TRACK_KIND.equals(members.get("kind"))) {
                        Object obj = members.get("bytesSent");
                        if (obj instanceof Number) {
                            j += ((Number) obj).longValue();
                        }
                        Object obj2 = members.get("framesEncoded");
                        if (obj2 instanceof Number) {
                            j2 += ((Number) obj2).longValue();
                        }
                    }
                }
            }
            M.put(this.pc, new long[]{j, j2});
        } catch (Throwable unused) {
        }
    }
}
