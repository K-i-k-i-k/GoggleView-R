package io.basco.djiaoa;

import io.basco.djiaoa.SignalingServer;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONObject;
import org.webrtc.DataChannel;
import org.webrtc.IceCandidate;
import org.webrtc.MediaStream;
import org.webrtc.PeerConnection;

/* compiled from: WebRtcBroadcaster.kt */
@Metadata(d1 = {"\u0000M\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u0016J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\u00020\u00032\u0006\u0010\n\u001a\u00020\u000bH\u0016J\u001d\u0010\f\u001a\u00020\u00032\u000e\u0010\r\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000b0\u000eH\u0016¢\u0006\u0002\u0010\u000fJ\u0010\u0010\u0010\u001a\u00020\u00032\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0010\u0010\u0013\u001a\u00020\u00032\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\u0010\u0010\u0016\u001a\u00020\u00032\u0006\u0010\u0011\u001a\u00020\u0017H\u0016J\u0010\u0010\u0018\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u0016J\b\u0010\u0019\u001a\u00020\u0003H\u0016J\u0010\u0010\u001a\u001a\u00020\u00032\u0006\u0010\u0011\u001a\u00020\u001bH\u0016¨\u0006\u001c"}, d2 = {"io/basco/djiaoa/WebRtcBroadcaster$createPeer$pc$1", "Lorg/webrtc/PeerConnection$Observer;", "onAddStream", "", "stream", "Lorg/webrtc/MediaStream;", "onDataChannel", "channel", "Lorg/webrtc/DataChannel;", "onIceCandidate", "candidate", "Lorg/webrtc/IceCandidate;", "onIceCandidatesRemoved", "candidates", "", "([Lorg/webrtc/IceCandidate;)V", "onIceConnectionChange", "state", "Lorg/webrtc/PeerConnection$IceConnectionState;", "onIceConnectionReceivingChange", "receiving", "", "onIceGatheringChange", "Lorg/webrtc/PeerConnection$IceGatheringState;", "onRemoveStream", "onRenegotiationNeeded", "onSignalingChange", "Lorg/webrtc/PeerConnection$SignalingState;", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
/* loaded from: classes4.dex */
public final class WebRtcBroadcaster$createPeer$pc$1 implements PeerConnection.Observer {
    final /* synthetic */ SignalingServer.ViewerSocket $socket;
    final /* synthetic */ WebRtcBroadcaster this$0;

    @Override // org.webrtc.PeerConnection.Observer
    public void onAddStream(MediaStream stream) {
        Intrinsics.checkNotNullParameter(stream, "stream");
    }

    @Override // org.webrtc.PeerConnection.Observer
    public void onDataChannel(DataChannel channel) {
        Intrinsics.checkNotNullParameter(channel, "channel");
    }

    @Override // org.webrtc.PeerConnection.Observer
    public void onIceCandidatesRemoved(IceCandidate[] candidates) {
        Intrinsics.checkNotNullParameter(candidates, "candidates");
    }

    @Override // org.webrtc.PeerConnection.Observer
    public void onIceConnectionReceivingChange(boolean receiving) {
    }

    @Override // org.webrtc.PeerConnection.Observer
    public void onIceGatheringChange(PeerConnection.IceGatheringState state) {
        Intrinsics.checkNotNullParameter(state, "state");
    }

    @Override // org.webrtc.PeerConnection.Observer
    public void onRemoveStream(MediaStream stream) {
        Intrinsics.checkNotNullParameter(stream, "stream");
    }

    @Override // org.webrtc.PeerConnection.Observer
    public void onRenegotiationNeeded() {
    }

    @Override // org.webrtc.PeerConnection.Observer
    public void onSignalingChange(PeerConnection.SignalingState state) {
        Intrinsics.checkNotNullParameter(state, "state");
    }

    WebRtcBroadcaster$createPeer$pc$1(SignalingServer.ViewerSocket viewerSocket, WebRtcBroadcaster webRtcBroadcaster) {
        this.$socket = viewerSocket;
        this.this$0 = webRtcBroadcaster;
    }

    @Override // org.webrtc.PeerConnection.Observer
    public void onIceCandidate(IceCandidate candidate) {
        Intrinsics.checkNotNullParameter(candidate, "candidate");
        JSONObject put = new JSONObject().put("type", "ice").put("candidate", candidate.sdp).put("sdpMid", candidate.sdpMid).put("sdpMLineIndex", candidate.sdpMLineIndex);
        SignalingServer.ViewerSocket viewerSocket = this.$socket;
        String jSONObject = put.toString();
        Intrinsics.checkNotNullExpressionValue(jSONObject, "toString(...)");
        viewerSocket.sendSafe(jSONObject);
    }

    @Override // org.webrtc.PeerConnection.Observer
    public void onIceConnectionChange(PeerConnection.IceConnectionState state) {
        ExecutorService executorService;
        Intrinsics.checkNotNullParameter(state, "state");
        if (state == PeerConnection.IceConnectionState.FAILED || state == PeerConnection.IceConnectionState.CLOSED) {
            executorService = this.this$0.exec;
            final WebRtcBroadcaster webRtcBroadcaster = this.this$0;
            final SignalingServer.ViewerSocket viewerSocket = this.$socket;
            executorService.execute(new Runnable() { // from class: io.basco.djiaoa.WebRtcBroadcaster$createPeer$pc$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    WebRtcBroadcaster$createPeer$pc$1.onIceConnectionChange$lambda$1(WebRtcBroadcaster.this, viewerSocket);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onIceConnectionChange$lambda$1(WebRtcBroadcaster this$0, SignalingServer.ViewerSocket socket) {
        ConcurrentHashMap concurrentHashMap;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(socket, "$socket");
        concurrentHashMap = this$0.peers;
        PeerConnection peerConnection = (PeerConnection) concurrentHashMap.remove(socket);
        if (peerConnection != null) {
            try {
                peerConnection.close();
            } catch (Throwable unused) {
            }
            socket.closeQuietly();
            this$0.emitState();
        }
    }
}
