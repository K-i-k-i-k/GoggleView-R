package io.basco.djiaoa;

import android.util.Log;
import fi.iki.elonen.NanoHTTPD;
import fi.iki.elonen.NanoWSD;
import io.basco.djiaoa.SignalingServer;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: SignalingServer.kt */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0005\u0018\u0000 \u00152\u00020\u0001:\u0003\u0015\u0016\u0017B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0014J\u0010\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u000eH\u0014J\u0006\u0010\u0012\u001a\u00020\u0013J\u0006\u0010\u0014\u001a\u00020\u0013R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lio/basco/djiaoa/SignalingServer;", "Lfi/iki/elonen/NanoWSD;", "port", "", "viewerHtml", "", "handler", "Lio/basco/djiaoa/SignalingServer$Handler;", "(ILjava/lang/String;Lio/basco/djiaoa/SignalingServer$Handler;)V", "pinger", "Ljava/util/concurrent/ScheduledExecutorService;", "openWebSocket", "Lfi/iki/elonen/NanoWSD$WebSocket;", "handshake", "Lfi/iki/elonen/NanoHTTPD$IHTTPSession;", "serveHttp", "Lfi/iki/elonen/NanoHTTPD$Response;", "session", "startServer", "", "stopServer", "Companion", "Handler", "ViewerSocket", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
/* loaded from: classes4.dex */
public final class SignalingServer extends NanoWSD {
    private static final byte[] PING_PAYLOAD = {112};
    private static final String TAG = "SignalingServer";
    private final Handler handler;
    private final ScheduledExecutorService pinger;
    private final String viewerHtml;

    /* compiled from: SignalingServer.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0000\bf\u0018\u00002\u00020\u0001J\u0014\u0010\u0002\u001a\u00020\u00032\n\u0010\u0004\u001a\u00060\u0005R\u00020\u0006H&J\u001c\u0010\u0007\u001a\u00020\u00032\n\u0010\u0004\u001a\u00060\u0005R\u00020\u00062\u0006\u0010\b\u001a\u00020\tH&J\u0014\u0010\n\u001a\u00020\u000b2\n\u0010\u0004\u001a\u00060\u0005R\u00020\u0006H&¨\u0006\f"}, d2 = {"Lio/basco/djiaoa/SignalingServer$Handler;", "", "onViewerClosed", "", "socket", "Lio/basco/djiaoa/SignalingServer$ViewerSocket;", "Lio/basco/djiaoa/SignalingServer;", "onViewerMessage", "text", "", "onViewerOpen", "", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface Handler {
        void onViewerClosed(ViewerSocket socket);

        void onViewerMessage(ViewerSocket socket, String text);

        boolean onViewerOpen(ViewerSocket socket);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SignalingServer(int i, String viewerHtml, Handler handler) {
        super(i);
        Intrinsics.checkNotNullParameter(viewerHtml, "viewerHtml");
        Intrinsics.checkNotNullParameter(handler, "handler");
        this.viewerHtml = viewerHtml;
        this.handler = handler;
        ScheduledExecutorService newSingleThreadScheduledExecutor = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() { // from class: io.basco.djiaoa.SignalingServer$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                Thread pinger$lambda$1;
                pinger$lambda$1 = SignalingServer.pinger$lambda$1(runnable);
                return pinger$lambda$1;
            }
        });
        Intrinsics.checkNotNullExpressionValue(newSingleThreadScheduledExecutor, "newSingleThreadScheduledExecutor(...)");
        this.pinger = newSingleThreadScheduledExecutor;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Thread pinger$lambda$1(Runnable runnable) {
        Thread thread = new Thread(runnable, "SignalingPinger");
        thread.setDaemon(true);
        return thread;
    }

    @Override // fi.iki.elonen.NanoWSD
    protected NanoWSD.WebSocket openWebSocket(NanoHTTPD.IHTTPSession handshake) {
        Intrinsics.checkNotNullParameter(handshake, "handshake");
        return new ViewerSocket(this, handshake);
    }

    @Override // fi.iki.elonen.NanoWSD
    protected NanoHTTPD.Response serveHttp(NanoHTTPD.IHTTPSession session) {
        Intrinsics.checkNotNullParameter(session, "session");
        NanoHTTPD.Response newFixedLengthResponse = NanoWSD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "text/html; charset=utf-8", this.viewerHtml);
        Intrinsics.checkNotNullExpressionValue(newFixedLengthResponse, "newFixedLengthResponse(...)");
        return newFixedLengthResponse;
    }

    public final void startServer() {
        start(0, true);
    }

    public final void stopServer() {
        this.pinger.shutdownNow();
        stop();
    }

    /* compiled from: SignalingServer.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0007\u001a\u00020\bJ$\u0010\t\u001a\u00020\b2\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0014J\u0010\u0010\u0010\u001a\u00020\b2\u0006\u0010\u0011\u001a\u00020\u0012H\u0014J\u0010\u0010\u0013\u001a\u00020\b2\u0006\u0010\u0014\u001a\u00020\u0015H\u0014J\b\u0010\u0016\u001a\u00020\bH\u0014J\u0010\u0010\u0017\u001a\u00020\b2\u0006\u0010\u0018\u001a\u00020\u0015H\u0014J\u000e\u0010\u0019\u001a\u00020\b2\u0006\u0010\u001a\u001a\u00020\rR\u0014\u0010\u0005\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lio/basco/djiaoa/SignalingServer$ViewerSocket;", "Lfi/iki/elonen/NanoWSD$WebSocket;", "handshake", "Lfi/iki/elonen/NanoHTTPD$IHTTPSession;", "(Lio/basco/djiaoa/SignalingServer;Lfi/iki/elonen/NanoHTTPD$IHTTPSession;)V", "pingTask", "Ljava/util/concurrent/ScheduledFuture;", "closeQuietly", "", "onClose", "code", "Lfi/iki/elonen/NanoWSD$WebSocketFrame$CloseCode;", "reason", "", "initiatedByRemote", "", "onException", "exception", "Ljava/io/IOException;", "onMessage", "message", "Lfi/iki/elonen/NanoWSD$WebSocketFrame;", "onOpen", "onPong", "pong", "sendSafe", "text", "capacitor-dji-aoa_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class ViewerSocket extends NanoWSD.WebSocket {
        private ScheduledFuture<?> pingTask;
        final /* synthetic */ SignalingServer this$0;

        @Override // fi.iki.elonen.NanoWSD.WebSocket
        protected void onPong(NanoWSD.WebSocketFrame pong) {
            Intrinsics.checkNotNullParameter(pong, "pong");
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ViewerSocket(SignalingServer signalingServer, NanoHTTPD.IHTTPSession handshake) {
            super(handshake);
            Intrinsics.checkNotNullParameter(handshake, "handshake");
            this.this$0 = signalingServer;
        }

        @Override // fi.iki.elonen.NanoWSD.WebSocket
        protected void onOpen() {
            this.pingTask = this.this$0.pinger.scheduleWithFixedDelay(new Runnable() { // from class: io.basco.djiaoa.SignalingServer$ViewerSocket$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    SignalingServer.ViewerSocket.onOpen$lambda$0(SignalingServer.ViewerSocket.this);
                }
            }, 2L, 2L, TimeUnit.SECONDS);
            if (this.this$0.handler.onViewerOpen(this)) {
                return;
            }
            sendSafe("{\"type\":\"full\"}");
            closeQuietly();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onOpen$lambda$0(ViewerSocket this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            try {
                this$0.ping(SignalingServer.PING_PAYLOAD);
            } catch (Throwable unused) {
                this$0.closeQuietly();
            }
        }

        @Override // fi.iki.elonen.NanoWSD.WebSocket
        protected void onClose(NanoWSD.WebSocketFrame.CloseCode code, String reason, boolean initiatedByRemote) {
            ScheduledFuture<?> scheduledFuture = this.pingTask;
            if (scheduledFuture != null) {
                scheduledFuture.cancel(false);
            }
            this.pingTask = null;
            this.this$0.handler.onViewerClosed(this);
        }

        @Override // fi.iki.elonen.NanoWSD.WebSocket
        protected void onMessage(NanoWSD.WebSocketFrame message) {
            Intrinsics.checkNotNullParameter(message, "message");
            String textPayload = message.getTextPayload();
            if (textPayload == null) {
                return;
            }
            this.this$0.handler.onViewerMessage(this, textPayload);
        }

        @Override // fi.iki.elonen.NanoWSD.WebSocket
        protected void onException(IOException exception) {
            Intrinsics.checkNotNullParameter(exception, "exception");
            Log.w(SignalingServer.TAG, "viewer socket error: " + exception.getMessage());
        }

        public final void sendSafe(String text) {
            Intrinsics.checkNotNullParameter(text, "text");
            try {
                send(text);
            } catch (Throwable th) {
                Log.w(SignalingServer.TAG, "ws send failed: " + th.getMessage());
            }
        }

        public final void closeQuietly() {
            try {
                close(NanoWSD.WebSocketFrame.CloseCode.NormalClosure, "bye", false);
            } catch (Throwable unused) {
            }
        }
    }
}
