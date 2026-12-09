package io.basco.djiaoa;

import io.basco.djiaoa.SignalingServer;
import io.basco.djiaoa.WebRtcBroadcaster;
import java.util.concurrent.ExecutorService;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONObject;
import org.webrtc.PeerConnection;
import org.webrtc.SessionDescription;

/* compiled from: WebRtcBroadcaster.kt */
@Metadata(d1 = {"\u0000\u0017\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u0016¨\u0006\u0006"}, d2 = {"io/basco/djiaoa/WebRtcBroadcaster$createPeer$1", "Lio/basco/djiaoa/WebRtcBroadcaster$SdpObserverAdapter;", "onCreateSuccess", "", "desc", "Lorg/webrtc/SessionDescription;", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
/* loaded from: classes4.dex */
public final class WebRtcBroadcaster$createPeer$1 extends WebRtcBroadcaster.SdpObserverAdapter {
    final /* synthetic */ PeerConnection $pc;
    final /* synthetic */ SignalingServer.ViewerSocket $socket;
    final /* synthetic */ WebRtcBroadcaster this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    WebRtcBroadcaster$createPeer$1(WebRtcBroadcaster webRtcBroadcaster, PeerConnection peerConnection, SignalingServer.ViewerSocket viewerSocket) {
        super("createOffer");
        this.this$0 = webRtcBroadcaster;
        this.$pc = peerConnection;
        this.$socket = viewerSocket;
    }

    @Override // io.basco.djiaoa.WebRtcBroadcaster.SdpObserverAdapter, org.webrtc.SdpObserver
    public void onCreateSuccess(final SessionDescription desc) {
        ExecutorService executorService;
        Intrinsics.checkNotNullParameter(desc, "desc");
        executorService = this.this$0.exec;
        final PeerConnection peerConnection = this.$pc;
        final SignalingServer.ViewerSocket viewerSocket = this.$socket;
        executorService.execute(new Runnable() { // from class: io.basco.djiaoa.WebRtcBroadcaster$createPeer$1$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                WebRtcBroadcaster$createPeer$1.onCreateSuccess$lambda$0(PeerConnection.this, desc, viewerSocket);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateSuccess$lambda$0(PeerConnection pc, SessionDescription desc, SignalingServer.ViewerSocket socket) {
        Intrinsics.checkNotNullParameter(pc, "$pc");
        Intrinsics.checkNotNullParameter(desc, "$desc");
        Intrinsics.checkNotNullParameter(socket, "$socket");
        pc.setLocalDescription(new WebRtcBroadcaster.SdpObserverAdapter() { // from class: io.basco.djiaoa.WebRtcBroadcaster$createPeer$1$onCreateSuccess$1$1
        }, desc);
        String jSONObject = new JSONObject().put("type", "offer").put("sdp", desc.description).toString();
        Intrinsics.checkNotNullExpressionValue(jSONObject, "toString(...)");
        socket.sendSafe(jSONObject);
    }
}
