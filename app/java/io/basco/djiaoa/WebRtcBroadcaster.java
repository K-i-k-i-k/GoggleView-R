package io.basco.djiaoa;

import android.content.Context;
import android.util.Log;
import fi.iki.elonen.NanoHTTPD;
import io.basco.djiaoa.SignalingServer;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import mod.goggleview.WebRtcGlue;
import org.json.JSONObject;
import org.webrtc.DefaultVideoDecoderFactory;
import org.webrtc.DefaultVideoEncoderFactory;
import org.webrtc.EglBase;
import org.webrtc.IceCandidate;
import org.webrtc.Logging;
import org.webrtc.MediaConstraints;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.SdpObserver;
import org.webrtc.SessionDescription;
import org.webrtc.VideoSource;
import org.webrtc.VideoTrack;

/* compiled from: WebRtcBroadcaster.kt */
@Metadata(d1 = {"\u0000p\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\u0010\u000e\n\u0002\u0010\b\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\u0010\u0012\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0013\u0018\u0000 :2\u00020\u0001:\u0002:;B/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012 \u0010\u0004\u001a\u001c\u0012\u0004\u0012\u00020\u0006\u0012\u0006\u0012\u0004\u0018\u00010\u0007\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0005¢\u0006\u0002\u0010\nJ\u0014\u0010-\u001a\u00020\t2\n\u0010.\u001a\u00060\u0016R\u00020\u0017H\u0002J\b\u0010/\u001a\u00020\tH\u0002J\u001c\u00100\u001a\u00020\t2\n\u0010.\u001a\u00060\u0016R\u00020\u00172\u0006\u00101\u001a\u00020\u0007H\u0002J\u0014\u00102\u001a\u00020\t2\n\u0010.\u001a\u00060\u0016R\u00020\u0017H\u0016J\u001c\u00103\u001a\u00020\t2\n\u0010.\u001a\u00060\u0016R\u00020\u00172\u0006\u00101\u001a\u00020\u0007H\u0016J\u0014\u00104\u001a\u00020\u00062\n\u0010.\u001a\u00060\u0016R\u00020\u0017H\u0016J\n\u00105\u001a\u0004\u0018\u00010\u0007H\u0002J\u0010\u00106\u001a\u00020\u00072\b\b\u0002\u00107\u001a\u00020\bJ\u0006\u00108\u001a\u00020\tJ\b\u00109\u001a\u00020\tH\u0002R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u000f\u001a\n \u0011*\u0004\u0018\u00010\u00100\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R(\u0010\u0004\u001a\u001c\u0012\u0004\u0012\u00020\u0006\u0012\u0006\u0012\u0004\u0018\u00010\u0007\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u0014\u001a\u0012\u0012\b\u0012\u00060\u0016R\u00020\u0017\u0012\u0004\u0012\u00020\u00180\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u001a\u001a\u00020\u00062\u0006\u0010\u0019\u001a\u00020\u0006@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0010\u0010\u001d\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u001d\u0010\u001e\u001a\u000e\u0012\u0004\u0012\u00020 \u0012\u0004\u0012\u00020\t0\u001f¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R\"\u0010#\u001a\u0004\u0018\u00010\u00072\b\u0010\u0019\u001a\u0004\u0018\u00010\u0007@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0010\u0010&\u001a\u0004\u0018\u00010'X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010(\u001a\u0004\u0018\u00010)X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010*\u001a\u00020\b8F¢\u0006\u0006\u001a\u0004\b+\u0010,¨\u0006<"}, d2 = {"Lio/basco/djiaoa/WebRtcBroadcaster;", "Lio/basco/djiaoa/SignalingServer$Handler;", "context", "Landroid/content/Context;", "onState", "Lkotlin/Function3;", "", "", "", "", "(Landroid/content/Context;Lkotlin/jvm/functions/Function3;)V", "capturer", "Lio/basco/djiaoa/WebRtcDecodeCapturer;", "eglBase", "Lorg/webrtc/EglBase;", "exec", "Ljava/util/concurrent/ExecutorService;", "kotlin.jvm.PlatformType", "factory", "Lorg/webrtc/PeerConnectionFactory;", "peers", "Ljava/util/concurrent/ConcurrentHashMap;", "Lio/basco/djiaoa/SignalingServer$ViewerSocket;", "Lio/basco/djiaoa/SignalingServer;", "Lorg/webrtc/PeerConnection;", "<set-?>", "running", "getRunning", "()Z", "server", "sink", "Lkotlin/Function1;", "", "getSink", "()Lkotlin/jvm/functions/Function1;", "url", "getUrl", "()Ljava/lang/String;", "videoSource", "Lorg/webrtc/VideoSource;", "videoTrack", "Lorg/webrtc/VideoTrack;", "viewers", "getViewers", "()I", "createPeer", "socket", "emitState", "handleMessage", "text", "onViewerClosed", "onViewerMessage", "onViewerOpen", "pickLanIp", "start", "port", "stop", "teardown", "Companion", "SdpObserverAdapter", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
/* loaded from: classes4.dex */
public final class WebRtcBroadcaster implements SignalingServer.Handler {
    public static final int DEFAULT_PORT = 8888;
    public static final int MAX_VIEWERS = 3;
    private static final String TAG = "WebRtcBroadcaster";
    private static final String VIEWER_ASSET = "webrtc-viewer.html";
    private WebRtcDecodeCapturer capturer;
    private final Context context;
    private EglBase eglBase;
    private final ExecutorService exec;
    private PeerConnectionFactory factory;
    private final Function3<Boolean, String, Integer, Unit> onState;
    private final ConcurrentHashMap<SignalingServer.ViewerSocket, PeerConnection> peers;
    private volatile boolean running;
    private SignalingServer server;
    private final Function1<byte[], Unit> sink;
    private volatile String url;
    private VideoSource videoSource;
    private VideoTrack videoTrack;

    /* JADX WARN: Multi-variable type inference failed */
    public WebRtcBroadcaster(Context context, Function3<? super Boolean, ? super String, ? super Integer, Unit> onState) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(onState, "onState");
        this.context = context;
        this.onState = onState;
        this.exec = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: io.basco.djiaoa.WebRtcBroadcaster$$ExternalSyntheticLambda1
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                Thread exec$lambda$1;
                exec$lambda$1 = WebRtcBroadcaster.exec$lambda$1(runnable);
                return exec$lambda$1;
            }
        });
        this.peers = new ConcurrentHashMap<>();
        this.sink = new Function1<byte[], Unit>() { // from class: io.basco.djiaoa.WebRtcBroadcaster$sink$1
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(byte[] bArr) {
                invoke2(bArr);
                return Unit.INSTANCE;
            }

            /* renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(byte[] bArr) {
                WebRtcDecodeCapturer webRtcDecodeCapturer;
                WebRtcBroadcaster webRtcBroadcaster = WebRtcBroadcaster.this;
                if (webRtcBroadcaster.getViewers() > 0) {
                    webRtcDecodeCapturer = webRtcBroadcaster.capturer;
                    webRtcDecodeCapturer.getSink().invoke(bArr);
                }
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Thread exec$lambda$1(Runnable runnable) {
        Thread thread = new Thread(runnable, "WebRtcSignaling");
        thread.setDaemon(true);
        return thread;
    }

    public final String getUrl() {
        return this.url;
    }

    public final boolean getRunning() {
        return this.running;
    }

    public final int getViewers() {
        return this.peers.size();
    }

    public final Function1<byte[], Unit> getSink() {
        return this.sink;
    }

    public static /* synthetic */ String start$default(WebRtcBroadcaster webRtcBroadcaster, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = DEFAULT_PORT;
        }
        return webRtcBroadcaster.start(i);
    }

    public final synchronized String start(int port) {
        if (this.running) {
            String str = this.url;
            Intrinsics.checkNotNull(str);
            return str;
        }
        PeerConnectionFactory.initialize(PeerConnectionFactory.InitializationOptions.builder(this.context.getApplicationContext()).createInitializationOptions());
        Logging.enableLogToDebugOutput(Logging.Severity.LS_INFO);
        EglBase create = EglBase.create();
        this.eglBase = create;
        PeerConnectionFactory.Builder videoDecoderFactory = PeerConnectionFactory.builder().setVideoEncoderFactory(new DefaultVideoEncoderFactory(create.getEglBaseContext(), true, false)).setVideoDecoderFactory(new DefaultVideoDecoderFactory(create.getEglBaseContext()));
        PeerConnectionFactory.Options options = new PeerConnectionFactory.Options();
        options.disableNetworkMonitor = true;
        options.networkIgnoreMask = 0;
        PeerConnectionFactory createPeerConnectionFactory = videoDecoderFactory.setOptions(options).createPeerConnectionFactory();
        this.factory = createPeerConnectionFactory;
        VideoSource createVideoSource = createPeerConnectionFactory.createVideoSource(false);
        this.videoSource = createVideoSource;
        this.videoTrack = createPeerConnectionFactory.createVideoTrack("fpv-video", createVideoSource);
        EglBase.Context eglBaseContext = create.getEglBaseContext();
        Intrinsics.checkNotNullExpressionValue(eglBaseContext, "getEglBaseContext(...)");
        Intrinsics.checkNotNull(createVideoSource);
        WebRtcDecodeCapturer webRtcDecodeCapturer = new WebRtcDecodeCapturer(eglBaseContext, createVideoSource);
        webRtcDecodeCapturer.start();
        this.capturer = webRtcDecodeCapturer;
        InputStream open = this.context.getAssets().open(VIEWER_ASSET);
        Intrinsics.checkNotNullExpressionValue(open, "open(...)");
        Reader inputStreamReader = new InputStreamReader(open, Charsets.UTF_8);
        BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, NanoHTTPD.HTTPSession.BUFSIZE);
        try {
            String readText = TextStreamsKt.readText(bufferedReader);
            CloseableKt.closeFinally(bufferedReader, null);
            SignalingServer signalingServer = new SignalingServer(port, readText, this);
            try {
                signalingServer.startServer();
                this.server = signalingServer;
                String pickLanIp = pickLanIp();
                if (pickLanIp == null) {
                    WebRtcBroadcaster webRtcBroadcaster = this;
                    teardown();
                    throw new IllegalStateException("no LAN IPv4 address — is WiFi/hotspot on?");
                }
                this.url = "http://" + pickLanIp + ":" + port + "/";
                this.running = true;
                emitState();
                Log.i(TAG, "broadcast up at " + this.url);
                String str2 = this.url;
                Intrinsics.checkNotNull(str2);
                return str2;
            } catch (Throwable th) {
                teardown();
                throw new IllegalStateException("signaling server failed to bind :" + port + " — " + th.getMessage(), th);
            }
        } finally {
        }
    }

    public final synchronized void stop() {
        if (this.running || this.server != null) {
            this.running = false;
            teardown();
            emitState();
        }
    }

    private final void teardown() {
        for (Map.Entry<SignalingServer.ViewerSocket, PeerConnection> entry : this.peers.entrySet()) {
            SignalingServer.ViewerSocket key = entry.getKey();
            try {
                entry.getValue().close();
            } catch (Throwable unused) {
            }
            key.closeQuietly();
        }
        this.peers.clear();
        try {
            SignalingServer signalingServer = this.server;
            if (signalingServer != null) {
                signalingServer.stopServer();
            }
        } catch (Throwable unused2) {
        }
        this.server = null;
        WebRtcDecodeCapturer webRtcDecodeCapturer = this.capturer;
        if (webRtcDecodeCapturer != null) {
            webRtcDecodeCapturer.stop();
        }
        this.capturer = null;
        VideoTrack videoTrack = this.videoTrack;
        if (videoTrack != null) {
            videoTrack.dispose();
        }
        this.videoTrack = null;
        try {
            VideoSource videoSource = this.videoSource;
            if (videoSource != null) {
                videoSource.dispose();
            }
        } catch (Throwable unused3) {
        }
        this.videoSource = null;
        try {
            PeerConnectionFactory peerConnectionFactory = this.factory;
            if (peerConnectionFactory != null) {
                peerConnectionFactory.dispose();
            }
        } catch (Throwable unused4) {
        }
        this.factory = null;
        try {
            EglBase eglBase = this.eglBase;
            if (eglBase != null) {
                eglBase.release();
            }
        } catch (Throwable unused5) {
        }
        this.eglBase = null;
        this.url = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void emitState() {
        try {
            this.onState.invoke(Boolean.valueOf(this.running), this.url, Integer.valueOf(this.peers.size()));
        } catch (Throwable unused) {
        }
    }

    @Override // io.basco.djiaoa.SignalingServer.Handler
    public boolean onViewerOpen(final SignalingServer.ViewerSocket socket) {
        Intrinsics.checkNotNullParameter(socket, "socket");
        if (!this.running) {
            return false;
        }
        if (this.peers.size() >= 1) {
            Log.i(TAG, "viewer rejected — cap of 1 reached");
            return false;
        }
        this.exec.execute(new Runnable() { // from class: io.basco.djiaoa.WebRtcBroadcaster$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                WebRtcBroadcaster.onViewerOpen$lambda$5(WebRtcBroadcaster.this, socket);
            }
        });
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onViewerOpen$lambda$5(WebRtcBroadcaster this$0, SignalingServer.ViewerSocket socket) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(socket, "$socket");
        this$0.createPeer(socket);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onViewerMessage$lambda$6(WebRtcBroadcaster this$0, SignalingServer.ViewerSocket socket, String text) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(socket, "$socket");
        Intrinsics.checkNotNullParameter(text, "$text");
        this$0.handleMessage(socket, text);
    }

    @Override // io.basco.djiaoa.SignalingServer.Handler
    public void onViewerMessage(final SignalingServer.ViewerSocket socket, final String text) {
        Intrinsics.checkNotNullParameter(socket, "socket");
        Intrinsics.checkNotNullParameter(text, "text");
        this.exec.execute(new Runnable() { // from class: io.basco.djiaoa.WebRtcBroadcaster$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                WebRtcBroadcaster.onViewerMessage$lambda$6(WebRtcBroadcaster.this, socket, text);
            }
        });
    }

    @Override // io.basco.djiaoa.SignalingServer.Handler
    public void onViewerClosed(final SignalingServer.ViewerSocket socket) {
        Intrinsics.checkNotNullParameter(socket, "socket");
        this.exec.execute(new Runnable() { // from class: io.basco.djiaoa.WebRtcBroadcaster$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                WebRtcBroadcaster.onViewerClosed$lambda$8(WebRtcBroadcaster.this, socket);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onViewerClosed$lambda$8(WebRtcBroadcaster this$0, SignalingServer.ViewerSocket socket) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(socket, "$socket");
        PeerConnection remove = this$0.peers.remove(socket);
        if (remove != null) {
            try {
                remove.close();
            } catch (Throwable unused) {
            }
            Log.i(TAG, "viewer left (" + this$0.peers.size() + " remain)");
            this$0.emitState();
        }
    }

    private final void createPeer(SignalingServer.ViewerSocket socket) {
        VideoTrack videoTrack;
        PeerConnectionFactory peerConnectionFactory = this.factory;
        if (peerConnectionFactory == null || (videoTrack = this.videoTrack) == null) {
            return;
        }
        PeerConnection.RTCConfiguration rTCConfiguration = new PeerConnection.RTCConfiguration(CollectionsKt.emptyList());
        rTCConfiguration.sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN;
        PeerConnection createPeerConnection = peerConnectionFactory.createPeerConnection(rTCConfiguration, new WebRtcBroadcaster$createPeer$pc$1(socket, this));
        if (createPeerConnection == null) {
            Log.e(TAG, "createPeerConnection returned null");
            socket.closeQuietly();
        } else {
            WebRtcGlue.tune(createPeerConnection.addTrack(videoTrack, CollectionsKt.listOf("fpv-stream")));
            this.peers.put(socket, createPeerConnection);
            emitState();
            createPeerConnection.createOffer(new WebRtcBroadcaster$createPeer$1(this, createPeerConnection, socket), new MediaConstraints());
        }
    }

    private final void handleMessage(SignalingServer.ViewerSocket socket, String text) {
        PeerConnection peerConnection = this.peers.get(socket);
        if (peerConnection == null) {
            return;
        }
        try {
            JSONObject jSONObject = new JSONObject(text);
            String optString = jSONObject.optString("type");
            if (Intrinsics.areEqual(optString, "answer")) {
                peerConnection.setRemoteDescription(new SdpObserverAdapter() { // from class: io.basco.djiaoa.WebRtcBroadcaster$handleMessage$1
                }, new SessionDescription(SessionDescription.Type.ANSWER, jSONObject.getString("sdp")));
            } else if (Intrinsics.areEqual(optString, "ice")) {
                peerConnection.addIceCandidate(new IceCandidate(jSONObject.optString("sdpMid", null), jSONObject.optInt("sdpMLineIndex", 0), jSONObject.getString("candidate")));
            }
        } catch (Throwable th) {
            Log.w(TAG, "bad signaling message: " + th.getMessage());
        }
    }

    private final String pickLanIp() {
        Object obj;
        String hostAddress;
        ArrayList arrayList = new ArrayList();
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            Intrinsics.checkNotNullExpressionValue(networkInterfaces, "getNetworkInterfaces(...)");
            Iterator it = CollectionsKt.iterator(networkInterfaces);
            while (it.hasNext()) {
                NetworkInterface networkInterface = (NetworkInterface) it.next();
                if (networkInterface.isUp() && !networkInterface.isLoopback()) {
                    Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();
                    Intrinsics.checkNotNullExpressionValue(inetAddresses, "getInetAddresses(...)");
                    Iterator it2 = CollectionsKt.iterator(inetAddresses);
                    while (it2.hasNext()) {
                        InetAddress inetAddress = (InetAddress) it2.next();
                        if (!inetAddress.isLoopbackAddress() && (hostAddress = inetAddress.getHostAddress()) != null) {
                            if (new Regex("\\d+\\.\\d+\\.\\d+\\.\\d+").matches(hostAddress)) {
                                arrayList.add(TuplesKt.to(networkInterface.getName(), hostAddress));
                            }
                        }
                    }
                }
            }
        } catch (Throwable th) {
            Log.w(TAG, "interface enumeration failed: " + th.getMessage());
        }
        Iterator it3 = arrayList.iterator();
        while (true) {
            if (!it3.hasNext()) {
                obj = null;
                break;
            }
            obj = it3.next();
            String str = (String) ((Pair) obj).component1();
            if (StringsKt.startsWith$default(str, "wlan", false, 2, null) || StringsKt.startsWith$default(str, "ap", false, 2, null) || StringsKt.startsWith$default(str, "swlan", false, 2, null)) {
                break;
            }
        }
        Pair pair = (Pair) obj;
        if (pair == null) {
            pair = (Pair) CollectionsKt.firstOrNull(arrayList);
        }
        if (pair != null) {
            return (String) pair.getSecond();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* compiled from: WebRtcBroadcaster.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0012\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0012\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u0003H\u0016J\u0010\u0010\b\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\nH\u0016J\u0012\u0010\u000b\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u0003H\u0016J\b\u0010\f\u001a\u00020\u0006H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lio/basco/djiaoa/WebRtcBroadcaster$SdpObserverAdapter;", "Lorg/webrtc/SdpObserver;", "op", "", "(Ljava/lang/String;)V", "onCreateFailure", "", "error", "onCreateSuccess", "desc", "Lorg/webrtc/SessionDescription;", "onSetFailure", "onSetSuccess", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static class SdpObserverAdapter implements SdpObserver {
        private final String op;

        @Override // org.webrtc.SdpObserver
        public void onCreateSuccess(SessionDescription desc) {
            Intrinsics.checkNotNullParameter(desc, "desc");
        }

        @Override // org.webrtc.SdpObserver
        public void onSetSuccess() {
        }

        public SdpObserverAdapter(String op) {
            Intrinsics.checkNotNullParameter(op, "op");
            this.op = op;
        }

        @Override // org.webrtc.SdpObserver
        public void onCreateFailure(String error) {
            Log.e(WebRtcBroadcaster.TAG, this.op + " create failed: " + error);
        }

        @Override // org.webrtc.SdpObserver
        public void onSetFailure(String error) {
            Log.e(WebRtcBroadcaster.TAG, this.op + " set failed: " + error);
        }
    }
}
