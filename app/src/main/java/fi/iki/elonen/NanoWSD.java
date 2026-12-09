package fi.iki.elonen;

import fi.iki.elonen.NanoHTTPD;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import kotlin.UByte;

/* loaded from: classes4.dex */
public abstract class NanoWSD extends NanoHTTPD {
    public static final String HEADER_CONNECTION = "connection";
    public static final String HEADER_CONNECTION_VALUE = "Upgrade";
    public static final String HEADER_UPGRADE = "upgrade";
    public static final String HEADER_UPGRADE_VALUE = "websocket";
    public static final String HEADER_WEBSOCKET_ACCEPT = "sec-websocket-accept";
    public static final String HEADER_WEBSOCKET_KEY = "sec-websocket-key";
    public static final String HEADER_WEBSOCKET_PROTOCOL = "sec-websocket-protocol";
    public static final String HEADER_WEBSOCKET_VERSION = "sec-websocket-version";
    public static final String HEADER_WEBSOCKET_VERSION_VALUE = "13";
    private static final String WEBSOCKET_KEY_MAGIC = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
    private static final Logger LOG = Logger.getLogger(NanoWSD.class.getName());
    private static final char[] ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".toCharArray();

    public enum State {
        UNCONNECTED,
        CONNECTING,
        OPEN,
        CLOSING,
        CLOSED
    }

    protected abstract WebSocket openWebSocket(NanoHTTPD.IHTTPSession iHTTPSession);

    @Override // fi.iki.elonen.NanoHTTPD
    protected boolean useGzipWhenAccepted(NanoHTTPD.Response response) {
        return false;
    }

    public static abstract class WebSocket {
        private final NanoHTTPD.IHTTPSession handshakeRequest;
        private final NanoHTTPD.Response handshakeResponse;
        private final InputStream in;
        private OutputStream out;
        private WebSocketFrame.OpCode continuousOpCode = null;
        private final List<WebSocketFrame> continuousFrames = new LinkedList();
        private State state = State.UNCONNECTED;

        protected void debugFrameReceived(WebSocketFrame webSocketFrame) {
        }

        protected void debugFrameSent(WebSocketFrame webSocketFrame) {
        }

        protected abstract void onClose(WebSocketFrame.CloseCode closeCode, String str, boolean z);

        protected abstract void onException(IOException iOException);

        protected abstract void onMessage(WebSocketFrame webSocketFrame);

        protected abstract void onOpen();

        protected abstract void onPong(WebSocketFrame webSocketFrame);

        public WebSocket(NanoHTTPD.IHTTPSession iHTTPSession) {
            NanoHTTPD.Response response = new NanoHTTPD.Response(NanoHTTPD.Response.Status.SWITCH_PROTOCOL, null, null, 0L) { // from class: fi.iki.elonen.NanoWSD.WebSocket.1
                @Override // fi.iki.elonen.NanoHTTPD.Response
                protected void send(OutputStream outputStream) {
                    WebSocket.this.out = outputStream;
                    WebSocket.this.state = State.CONNECTING;
                    super.send(outputStream);
                    WebSocket.this.state = State.OPEN;
                    WebSocket.this.onOpen();
                    WebSocket.this.readWebsocket();
                }
            };
            this.handshakeResponse = response;
            this.handshakeRequest = iHTTPSession;
            this.in = iHTTPSession.getInputStream();
            response.addHeader(NanoWSD.HEADER_UPGRADE, NanoWSD.HEADER_UPGRADE_VALUE);
            response.addHeader(NanoWSD.HEADER_CONNECTION, NanoWSD.HEADER_CONNECTION_VALUE);
        }

        public boolean isOpen() {
            return this.state == State.OPEN;
        }

        public void close(WebSocketFrame.CloseCode closeCode, String str, boolean z) throws IOException {
            State state = this.state;
            this.state = State.CLOSING;
            if (state == State.OPEN) {
                sendFrame(new WebSocketFrame.CloseFrame(closeCode, str));
            } else {
                doClose(closeCode, str, z);
            }
        }

        private void doClose(WebSocketFrame.CloseCode closeCode, String str, boolean z) {
            if (this.state == State.CLOSED) {
                return;
            }
            InputStream inputStream = this.in;
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    NanoWSD.LOG.log(Level.FINE, "close failed", (Throwable) e);
                }
            }
            OutputStream outputStream = this.out;
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e2) {
                    NanoWSD.LOG.log(Level.FINE, "close failed", (Throwable) e2);
                }
            }
            this.state = State.CLOSED;
            onClose(closeCode, str, z);
        }

        public NanoHTTPD.IHTTPSession getHandshakeRequest() {
            return this.handshakeRequest;
        }

        public NanoHTTPD.Response getHandshakeResponse() {
            return this.handshakeResponse;
        }

        private void handleCloseFrame(WebSocketFrame webSocketFrame) throws IOException {
            String str;
            WebSocketFrame.CloseCode closeCode = WebSocketFrame.CloseCode.NormalClosure;
            if (!(webSocketFrame instanceof WebSocketFrame.CloseFrame)) {
                str = "";
            } else {
                WebSocketFrame.CloseFrame closeFrame = (WebSocketFrame.CloseFrame) webSocketFrame;
                closeCode = closeFrame.getCloseCode();
                str = closeFrame.getCloseReason();
            }
            if (this.state == State.CLOSING) {
                doClose(closeCode, str, false);
            } else {
                close(closeCode, str, true);
            }
        }

        private void handleFrameFragment(WebSocketFrame webSocketFrame) throws IOException {
            if (webSocketFrame.getOpCode() != WebSocketFrame.OpCode.Continuation) {
                if (this.continuousOpCode != null) {
                    throw new WebSocketException(WebSocketFrame.CloseCode.ProtocolError, "Previous continuous frame sequence not completed.");
                }
                this.continuousOpCode = webSocketFrame.getOpCode();
                this.continuousFrames.clear();
                this.continuousFrames.add(webSocketFrame);
                return;
            }
            if (webSocketFrame.isFin()) {
                if (this.continuousOpCode == null) {
                    throw new WebSocketException(WebSocketFrame.CloseCode.ProtocolError, "Continuous frame sequence was not started.");
                }
                this.continuousFrames.add(webSocketFrame);
                onMessage(new WebSocketFrame(this.continuousOpCode, this.continuousFrames));
                this.continuousOpCode = null;
                this.continuousFrames.clear();
                return;
            }
            if (this.continuousOpCode == null) {
                throw new WebSocketException(WebSocketFrame.CloseCode.ProtocolError, "Continuous frame sequence was not started.");
            }
            this.continuousFrames.add(webSocketFrame);
        }

        private void handleWebsocketFrame(WebSocketFrame webSocketFrame) throws IOException {
            debugFrameReceived(webSocketFrame);
            if (webSocketFrame.getOpCode() == WebSocketFrame.OpCode.Close) {
                handleCloseFrame(webSocketFrame);
                return;
            }
            if (webSocketFrame.getOpCode() == WebSocketFrame.OpCode.Ping) {
                sendFrame(new WebSocketFrame(WebSocketFrame.OpCode.Pong, true, webSocketFrame.getBinaryPayload()));
                return;
            }
            if (webSocketFrame.getOpCode() == WebSocketFrame.OpCode.Pong) {
                onPong(webSocketFrame);
                return;
            }
            if (!webSocketFrame.isFin() || webSocketFrame.getOpCode() == WebSocketFrame.OpCode.Continuation) {
                handleFrameFragment(webSocketFrame);
            } else {
                if (this.continuousOpCode != null) {
                    throw new WebSocketException(WebSocketFrame.CloseCode.ProtocolError, "Continuous frame sequence not completed.");
                }
                if (webSocketFrame.getOpCode() == WebSocketFrame.OpCode.Text || webSocketFrame.getOpCode() == WebSocketFrame.OpCode.Binary) {
                    onMessage(webSocketFrame);
                    return;
                }
                throw new WebSocketException(WebSocketFrame.CloseCode.ProtocolError, "Non control or continuous frame expected.");
            }
        }

        public void ping(byte[] bArr) throws IOException {
            sendFrame(new WebSocketFrame(WebSocketFrame.OpCode.Ping, true, bArr));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void readWebsocket() {
            while (true) {
                try {
                    try {
                        if (this.state != State.OPEN) {
                            return;
                        } else {
                            handleWebsocketFrame(WebSocketFrame.read(this.in));
                        }
                    } catch (CharacterCodingException e) {
                        onException(e);
                        doClose(WebSocketFrame.CloseCode.InvalidFramePayloadData, e.toString(), false);
                        return;
                    } catch (IOException e2) {
                        onException(e2);
                        if (e2 instanceof WebSocketException) {
                            doClose(((WebSocketException) e2).getCode(), ((WebSocketException) e2).getReason(), false);
                        }
                        return;
                    }
                } finally {
                    doClose(WebSocketFrame.CloseCode.InternalServerError, "Handler terminated without closing the connection.", false);
                }
            }
        }

        public void send(byte[] bArr) throws IOException {
            sendFrame(new WebSocketFrame(WebSocketFrame.OpCode.Binary, true, bArr));
        }

        public void send(String str) throws IOException {
            sendFrame(new WebSocketFrame(WebSocketFrame.OpCode.Text, true, str));
        }

        public synchronized void sendFrame(WebSocketFrame webSocketFrame) throws IOException {
            debugFrameSent(webSocketFrame);
            webSocketFrame.write(this.out);
        }
    }

    public static class WebSocketException extends IOException {
        private static final long serialVersionUID = 1;
        private final WebSocketFrame.CloseCode code;
        private final String reason;

        public WebSocketException(WebSocketFrame.CloseCode closeCode, String str) {
            this(closeCode, str, null);
        }

        public WebSocketException(WebSocketFrame.CloseCode closeCode, String str, Exception exc) {
            super(closeCode + ": " + str, exc);
            this.code = closeCode;
            this.reason = str;
        }

        public WebSocketException(Exception exc) {
            this(WebSocketFrame.CloseCode.InternalServerError, exc.toString(), exc);
        }

        public WebSocketFrame.CloseCode getCode() {
            return this.code;
        }

        public String getReason() {
            return this.reason;
        }
    }

    public static class WebSocketFrame {
        public static final Charset TEXT_CHARSET = Charset.forName("UTF-8");
        private transient int _payloadLength;
        private transient String _payloadString;
        private boolean fin;
        private byte[] maskingKey;
        private OpCode opCode;
        private byte[] payload;

        public enum CloseCode {
            NormalClosure(1000),
            GoingAway(1001),
            ProtocolError(1002),
            UnsupportedData(1003),
            NoStatusRcvd(1005),
            AbnormalClosure(1006),
            InvalidFramePayloadData(1007),
            PolicyViolation(1008),
            MessageTooBig(1009),
            MandatoryExt(1010),
            InternalServerError(1011),
            TLSHandshake(1015);

            private final int code;

            public static CloseCode find(int i) {
                for (CloseCode closeCode : values()) {
                    if (closeCode.getValue() == i) {
                        return closeCode;
                    }
                }
                return null;
            }

            CloseCode(int i) {
                this.code = i;
            }

            public int getValue() {
                return this.code;
            }
        }

        public static class CloseFrame extends WebSocketFrame {
            static final /* synthetic */ boolean $assertionsDisabled = false;
            private CloseCode _closeCode;
            private String _closeReason;

            private static byte[] generatePayload(CloseCode closeCode, String str) throws CharacterCodingException {
                if (closeCode != null) {
                    byte[] text2Binary = text2Binary(str);
                    byte[] bArr = new byte[text2Binary.length + 2];
                    bArr[0] = (byte) ((closeCode.getValue() >> 8) & 255);
                    bArr[1] = (byte) (closeCode.getValue() & 255);
                    System.arraycopy(text2Binary, 0, bArr, 2, text2Binary.length);
                    return bArr;
                }
                return new byte[0];
            }

            public CloseFrame(CloseCode closeCode, String str) throws CharacterCodingException {
                super(OpCode.Close, true, generatePayload(closeCode, str));
            }

            private CloseFrame(WebSocketFrame webSocketFrame) throws CharacterCodingException {
                super(webSocketFrame);
                if (webSocketFrame.getBinaryPayload().length >= 2) {
                    this._closeCode = CloseCode.find((webSocketFrame.getBinaryPayload()[1] & UByte.MAX_VALUE) | ((webSocketFrame.getBinaryPayload()[0] & UByte.MAX_VALUE) << 8));
                    this._closeReason = binary2Text(getBinaryPayload(), 2, getBinaryPayload().length - 2);
                }
            }

            public CloseCode getCloseCode() {
                return this._closeCode;
            }

            public String getCloseReason() {
                return this._closeReason;
            }
        }

        public enum OpCode {
            Continuation(0),
            Text(1),
            Binary(2),
            Close(8),
            Ping(9),
            Pong(10);

            private final byte code;

            public static OpCode find(byte b) {
                for (OpCode opCode : values()) {
                    if (opCode.getValue() == b) {
                        return opCode;
                    }
                }
                return null;
            }

            OpCode(int i) {
                this.code = (byte) i;
            }

            public byte getValue() {
                return this.code;
            }

            public boolean isControlFrame() {
                return this == Close || this == Ping || this == Pong;
            }
        }

        public static String binary2Text(byte[] bArr) throws CharacterCodingException {
            return new String(bArr, TEXT_CHARSET);
        }

        public static String binary2Text(byte[] bArr, int i, int i2) throws CharacterCodingException {
            return new String(bArr, i, i2, TEXT_CHARSET);
        }

        private static int checkedRead(int i) throws IOException {
            if (i >= 0) {
                return i;
            }
            throw new EOFException();
        }

        public static WebSocketFrame read(InputStream inputStream) throws IOException {
            byte checkedRead = (byte) checkedRead(inputStream.read());
            boolean z = (checkedRead & 128) != 0;
            int i = checkedRead & 15;
            OpCode find = OpCode.find((byte) i);
            int i2 = checkedRead & 112;
            if (i2 != 0) {
                throw new WebSocketException(CloseCode.ProtocolError, "The reserved bits (" + Integer.toBinaryString(i2) + ") must be 0.");
            }
            if (find == null) {
                throw new WebSocketException(CloseCode.ProtocolError, "Received frame with reserved/unknown opcode " + i + ".");
            }
            if (find.isControlFrame() && !z) {
                throw new WebSocketException(CloseCode.ProtocolError, "Fragmented control frame.");
            }
            WebSocketFrame webSocketFrame = new WebSocketFrame(find, z);
            webSocketFrame.readPayloadInfo(inputStream);
            webSocketFrame.readPayload(inputStream);
            return webSocketFrame.getOpCode() == OpCode.Close ? new CloseFrame() : webSocketFrame;
        }

        public static byte[] text2Binary(String str) throws CharacterCodingException {
            return str.getBytes(TEXT_CHARSET);
        }

        private WebSocketFrame(OpCode opCode, boolean z) {
            setOpCode(opCode);
            setFin(z);
        }

        public WebSocketFrame(OpCode opCode, boolean z, byte[] bArr) {
            this(opCode, z, bArr, (byte[]) null);
        }

        public WebSocketFrame(OpCode opCode, boolean z, byte[] bArr, byte[] bArr2) {
            this(opCode, z);
            setMaskingKey(bArr2);
            setBinaryPayload(bArr);
        }

        public WebSocketFrame(OpCode opCode, boolean z, String str) throws CharacterCodingException {
            this(opCode, z, str, (byte[]) null);
        }

        public WebSocketFrame(OpCode opCode, boolean z, String str, byte[] bArr) throws CharacterCodingException {
            this(opCode, z);
            setMaskingKey(bArr);
            setTextPayload(str);
        }

        public WebSocketFrame(OpCode opCode, List<WebSocketFrame> list) throws WebSocketException {
            setOpCode(opCode);
            setFin(true);
            long j = 0;
            while (list.iterator().hasNext()) {
                j += r7.next().getBinaryPayload().length;
            }
            if (j < 0 || j > 2147483647L) {
                throw new WebSocketException(CloseCode.MessageTooBig, "Max frame length has been exceeded.");
            }
            int i = (int) j;
            this._payloadLength = i;
            byte[] bArr = new byte[i];
            int i2 = 0;
            for (WebSocketFrame webSocketFrame : list) {
                System.arraycopy(webSocketFrame.getBinaryPayload(), 0, bArr, i2, webSocketFrame.getBinaryPayload().length);
                i2 += webSocketFrame.getBinaryPayload().length;
            }
            setBinaryPayload(bArr);
        }

        public WebSocketFrame(WebSocketFrame webSocketFrame) {
            setOpCode(webSocketFrame.getOpCode());
            setFin(webSocketFrame.isFin());
            setBinaryPayload(webSocketFrame.getBinaryPayload());
            setMaskingKey(webSocketFrame.getMaskingKey());
        }

        public byte[] getBinaryPayload() {
            return this.payload;
        }

        public byte[] getMaskingKey() {
            return this.maskingKey;
        }

        public OpCode getOpCode() {
            return this.opCode;
        }

        public String getTextPayload() {
            if (this._payloadString == null) {
                try {
                    this._payloadString = binary2Text(getBinaryPayload());
                } catch (CharacterCodingException e) {
                    throw new RuntimeException("Undetected CharacterCodingException", e);
                }
            }
            return this._payloadString;
        }

        public boolean isFin() {
            return this.fin;
        }

        public boolean isMasked() {
            byte[] bArr = this.maskingKey;
            return bArr != null && bArr.length == 4;
        }

        private String payloadToString() {
            if (this.payload == null) {
                return "null";
            }
            StringBuilder sb = new StringBuilder("[");
            sb.append(this.payload.length).append("b] ");
            if (getOpCode() == OpCode.Text) {
                String textPayload = getTextPayload();
                if (textPayload.length() > 100) {
                    sb.append(textPayload.substring(0, 100)).append("...");
                } else {
                    sb.append(textPayload);
                }
            } else {
                sb.append("0x");
                for (int i = 0; i < Math.min(this.payload.length, 50); i++) {
                    sb.append(Integer.toHexString(this.payload[i] & UByte.MAX_VALUE));
                }
                if (this.payload.length > 50) {
                    sb.append("...");
                }
            }
            return sb.toString();
        }

        private void readPayload(InputStream inputStream) throws IOException {
            this.payload = new byte[this._payloadLength];
            int i = 0;
            int i2 = 0;
            while (true) {
                int i3 = this._payloadLength;
                if (i2 >= i3) {
                    break;
                } else {
                    i2 += checkedRead(inputStream.read(this.payload, i2, i3 - i2));
                }
            }
            if (isMasked()) {
                while (true) {
                    byte[] bArr = this.payload;
                    if (i >= bArr.length) {
                        break;
                    }
                    bArr[i] = (byte) (bArr[i] ^ this.maskingKey[i % 4]);
                    i++;
                }
            }
            if (getOpCode() == OpCode.Text) {
                this._payloadString = binary2Text(getBinaryPayload());
            }
        }

        private void readPayloadInfo(InputStream inputStream) throws IOException {
            byte checkedRead = (byte) checkedRead(inputStream.read());
            int i = 0;
            boolean z = (checkedRead & 128) != 0;
            byte b = (byte) (checkedRead & Byte.MAX_VALUE);
            this._payloadLength = b;
            if (b == 126) {
                int checkedRead2 = ((checkedRead(inputStream.read()) << 8) | checkedRead(inputStream.read())) & 65535;
                this._payloadLength = checkedRead2;
                if (checkedRead2 < 126) {
                    throw new WebSocketException(CloseCode.ProtocolError, "Invalid data frame 2byte length. (not using minimal length encoding)");
                }
            } else if (b == Byte.MAX_VALUE) {
                long checkedRead3 = (checkedRead(inputStream.read()) << 56) | (checkedRead(inputStream.read()) << 48) | (checkedRead(inputStream.read()) << 40) | (checkedRead(inputStream.read()) << 32) | (checkedRead(inputStream.read()) << 24) | (checkedRead(inputStream.read()) << 16) | (checkedRead(inputStream.read()) << 8) | checkedRead(inputStream.read());
                if (checkedRead3 < 65536) {
                    throw new WebSocketException(CloseCode.ProtocolError, "Invalid data frame 4byte length. (not using minimal length encoding)");
                }
                if (checkedRead3 < 0 || checkedRead3 > 2147483647L) {
                    throw new WebSocketException(CloseCode.MessageTooBig, "Max frame length has been exceeded.");
                }
                this._payloadLength = (int) checkedRead3;
            }
            if (this.opCode.isControlFrame()) {
                if (this._payloadLength > 125) {
                    throw new WebSocketException(CloseCode.ProtocolError, "Control frame with payload length > 125 bytes.");
                }
                if (this.opCode == OpCode.Close && this._payloadLength == 1) {
                    throw new WebSocketException(CloseCode.ProtocolError, "Received close frame with payload len 1.");
                }
            }
            if (!z) {
                return;
            }
            this.maskingKey = new byte[4];
            while (true) {
                byte[] bArr = this.maskingKey;
                if (i >= bArr.length) {
                    return;
                } else {
                    i += checkedRead(inputStream.read(bArr, i, bArr.length - i));
                }
            }
        }

        public void setBinaryPayload(byte[] bArr) {
            this.payload = bArr;
            this._payloadLength = bArr.length;
            this._payloadString = null;
        }

        public void setFin(boolean z) {
            this.fin = z;
        }

        public void setMaskingKey(byte[] bArr) {
            if (bArr != null && bArr.length != 4) {
                throw new IllegalArgumentException("MaskingKey " + Arrays.toString(bArr) + " hasn't length 4");
            }
            this.maskingKey = bArr;
        }

        public void setOpCode(OpCode opCode) {
            this.opCode = opCode;
        }

        public void setTextPayload(String str) throws CharacterCodingException {
            this.payload = text2Binary(str);
            this._payloadLength = str.length();
            this._payloadString = str;
        }

        public void setUnmasked() {
            setMaskingKey(null);
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("WS[");
            sb.append(getOpCode());
            sb.append(", ").append(isFin() ? "fin" : "inter");
            sb.append(", ").append(isMasked() ? "masked" : "unmasked");
            sb.append(", ").append(payloadToString());
            sb.append(']');
            return sb.toString();
        }

        public void write(OutputStream outputStream) throws IOException {
            outputStream.write((byte) ((this.fin ? (byte) 128 : (byte) 0) | (this.opCode.getValue() & 15)));
            int length = getBinaryPayload().length;
            this._payloadLength = length;
            if (length <= 125) {
                outputStream.write(isMasked() ? ((byte) this._payloadLength) | 128 : (byte) this._payloadLength);
            } else if (length <= 65535) {
                outputStream.write(isMasked() ? 254 : 126);
                outputStream.write(this._payloadLength >>> 8);
                outputStream.write(this._payloadLength);
            } else {
                outputStream.write(isMasked() ? 255 : 127);
                outputStream.write(0);
                outputStream.write(0);
                outputStream.write(0);
                outputStream.write(0);
                outputStream.write(this._payloadLength >>> 24);
                outputStream.write(this._payloadLength >>> 16);
                outputStream.write(this._payloadLength >>> 8);
                outputStream.write(this._payloadLength);
            }
            if (isMasked()) {
                outputStream.write(this.maskingKey);
                for (int i = 0; i < this._payloadLength; i++) {
                    outputStream.write(getBinaryPayload()[i] ^ this.maskingKey[i % 4]);
                }
            } else {
                outputStream.write(getBinaryPayload());
            }
            outputStream.flush();
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:17:0x0060, code lost:
    
        if (r0 != 2) goto L19;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private static String encodeBase64(byte[] bArr) {
        int i;
        byte b;
        int i2;
        byte b2;
        int length = bArr.length;
        char[] cArr = new char[((length + 2) / 3) * 4];
        int i3 = 0;
        int i4 = 0;
        while (i3 < length) {
            int i5 = i3 + 1;
            byte b3 = bArr[i3];
            if (i5 < length) {
                i = i3 + 2;
                b = bArr[i5];
            } else {
                i = i5;
                b = 0;
            }
            if (i < length) {
                i2 = i + 1;
                b2 = bArr[i];
            } else {
                i2 = i;
                b2 = 0;
            }
            char[] cArr2 = ALPHABET;
            cArr[i4] = cArr2[(b3 >> 2) & 63];
            cArr[i4 + 1] = cArr2[((b3 << 4) | ((b & UByte.MAX_VALUE) >> 4)) & 63];
            int i6 = i4 + 3;
            cArr[i4 + 2] = cArr2[((b << 2) | ((b2 & UByte.MAX_VALUE) >> 6)) & 63];
            i4 += 4;
            cArr[i6] = cArr2[b2 & 63];
            i3 = i2;
        }
        int i7 = length % 3;
        if (i7 == 1) {
            i4--;
            cArr[i4] = '=';
        }
        cArr[i4 - 1] = '=';
        return new String(cArr);
    }

    public static String makeAcceptKey(String str) throws NoSuchAlgorithmException {
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-1");
        String str2 = str + WEBSOCKET_KEY_MAGIC;
        messageDigest.update(str2.getBytes(), 0, str2.length());
        return encodeBase64(messageDigest.digest());
    }

    public NanoWSD(int i) {
        super(i);
    }

    public NanoWSD(String str, int i) {
        super(str, i);
    }

    private boolean isWebSocketConnectionHeader(Map<String, String> map) {
        String str = map.get(HEADER_CONNECTION);
        return str != null && str.toLowerCase().contains(HEADER_CONNECTION_VALUE.toLowerCase());
    }

    protected boolean isWebsocketRequested(NanoHTTPD.IHTTPSession iHTTPSession) {
        Map<String, String> headers = iHTTPSession.getHeaders();
        return HEADER_UPGRADE_VALUE.equalsIgnoreCase(headers.get(HEADER_UPGRADE)) && isWebSocketConnectionHeader(headers);
    }

    @Override // fi.iki.elonen.NanoHTTPD
    public NanoHTTPD.Response serve(NanoHTTPD.IHTTPSession iHTTPSession) {
        Map<String, String> headers = iHTTPSession.getHeaders();
        if (isWebsocketRequested(iHTTPSession)) {
            if (!HEADER_WEBSOCKET_VERSION_VALUE.equalsIgnoreCase(headers.get(HEADER_WEBSOCKET_VERSION))) {
                return newFixedLengthResponse(NanoHTTPD.Response.Status.BAD_REQUEST, NanoHTTPD.MIME_PLAINTEXT, "Invalid Websocket-Version " + headers.get(HEADER_WEBSOCKET_VERSION));
            }
            if (!headers.containsKey(HEADER_WEBSOCKET_KEY)) {
                return newFixedLengthResponse(NanoHTTPD.Response.Status.BAD_REQUEST, NanoHTTPD.MIME_PLAINTEXT, "Missing Websocket-Key");
            }
            NanoHTTPD.Response handshakeResponse = openWebSocket(iHTTPSession).getHandshakeResponse();
            try {
                handshakeResponse.addHeader(HEADER_WEBSOCKET_ACCEPT, makeAcceptKey(headers.get(HEADER_WEBSOCKET_KEY)));
                if (headers.containsKey(HEADER_WEBSOCKET_PROTOCOL)) {
                    handshakeResponse.addHeader(HEADER_WEBSOCKET_PROTOCOL, headers.get(HEADER_WEBSOCKET_PROTOCOL).split(",")[0]);
                }
                return handshakeResponse;
            } catch (NoSuchAlgorithmException unused) {
                return newFixedLengthResponse(NanoHTTPD.Response.Status.INTERNAL_ERROR, NanoHTTPD.MIME_PLAINTEXT, "The SHA-1 Algorithm required for websockets is not available on the server.");
            }
        }
        return serveHttp(iHTTPSession);
    }

    protected NanoHTTPD.Response serveHttp(NanoHTTPD.IHTTPSession iHTTPSession) {
        return super.serve(iHTTPSession);
    }
}
