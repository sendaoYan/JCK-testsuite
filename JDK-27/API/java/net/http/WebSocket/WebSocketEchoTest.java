/*
 * @test
 * @summary java.net.http.WebSocket end-to-end against a minimal hand-rolled
 *          WebSocket server (RFC 6455): upgrade handshake, a masked client text
 *          frame, an unmasked server echo, and a normal close handshake. Fills
 *          the JDK-27 WebSocket behavioral gap (no real frame exchange before).
 * @run main WebSocketEchoTest
 */

import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class WebSocketEchoTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }

    static final String GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        final Throwable[] serverErr = new Throwable[1];
        Thread serverThread = new Thread(() -> {
            try {
                try (Socket s = server.accept()) {
                    runServer(s);
                }
            } catch (Throwable t) {
                serverErr[0] = t;
            }
        }, "ws-echo-server");
        serverThread.setDaemon(true);
        serverThread.start();

        try {
            CountDownLatch opened = new CountDownLatch(1);
            CountDownLatch echoed = new CountDownLatch(1);
            CountDownLatch closed = new CountDownLatch(1);
            final String[] text = new String[1];
            final int[] closeStatus = new int[1];
            final Throwable[] clientErr = new Throwable[1];

            WebSocket.Listener listener = new WebSocket.Listener() {
                public void onOpen(WebSocket ws) {
                    opened.countDown();
                    ws.request(1);
                }
                public CompletableFuture<?> onText(WebSocket ws, CharSequence data, boolean last) {
                    text[0] = data.toString();
                    echoed.countDown();
                    ws.request(1);
                    return CompletableFuture.completedFuture(null);
                }
                public CompletableFuture<?> onClose(WebSocket ws, int statusCode, String reason) {
                    closeStatus[0] = statusCode;
                    closed.countDown();
                    return CompletableFuture.completedFuture(null);
                }
                public void onError(WebSocket ws, Throwable error) {
                    clientErr[0] = error;
                    closed.countDown();
                }
            };

            HttpClient client = HttpClient.newHttpClient();
            int port = server.getLocalPort();
            CompletableFuture<WebSocket> fut = client.newWebSocketBuilder()
                    .buildAsync(URI.create("ws://127.0.0.1:" + port + "/"), listener);
            WebSocket ws = fut.get(10, TimeUnit.SECONDS);
            check(opened.await(10, TimeUnit.SECONDS), "onOpen fired");
            ws.sendText("hello-ws", true).get(10, TimeUnit.SECONDS);
            check(echoed.await(10, TimeUnit.SECONDS), "echo received");
            check("hello-ws".equals(text[0]), "echoed text matches: " + text[0]);

            ws.sendClose(WebSocket.NORMAL_CLOSURE, "bye").get(10, TimeUnit.SECONDS);
            check(closed.await(10, TimeUnit.SECONDS), "close handshake completed");
            check(clientErr[0] == null, "no client error");
            check(closeStatus[0] == WebSocket.NORMAL_CLOSURE, "normal closure status: " + closeStatus[0]);
            client.close();
            serverThread.join(10_000);
            check(serverErr[0] == null, "server ran without error: " + serverErr[0]);
        } finally {
            server.close();
        }
        System.out.println("PASS (" + passed + " assertions)");
    }

    static void runServer(Socket s) throws Exception {
        InputStream in = s.getInputStream();
        OutputStream out = s.getOutputStream();

        // ---- HTTP upgrade handshake ----
        StringBuilder headers = new StringBuilder();
        String key = null;
        String line;
        while (!(line = readLine(in)).isEmpty()) {
            headers.append(line).append("\r\n");
            if (line.startsWith("Sec-WebSocket-Key:")) {
                key = line.substring("Sec-WebSocket-Key:".length()).trim();
            }
        }
        check(key != null, "client sent a Sec-WebSocket-Key");
        String accept = Base64.getEncoder().encodeToString(
                MessageDigest.getInstance("SHA-1").digest((key + GUID).getBytes(StandardCharsets.UTF_8)));
        String response = "HTTP/1.1 101 Switching Protocols\r\n"
                + "Upgrade: websocket\r\n"
                + "Connection: Upgrade\r\n"
                + "Sec-WebSocket-Accept: " + accept + "\r\n\r\n";
        out.write(response.getBytes(StandardCharsets.UTF_8));
        out.flush();

        // ---- frame loop: echo text, answer close ----
        while (true) {
            int b0 = in.read();
            if (b0 < 0) return;
            int b1 = in.read();
            if (b1 < 0) return;
            int opcode = b0 & 0x0F;
            boolean masked = (b1 & 0x80) != 0;
            long len = b1 & 0x7F;
            if (len == 126) {
                len = ((long) in.read() << 8) | in.read();
            } else if (len == 127) {
                len = 0;
                for (int i = 0; i < 8; i++) len = (len << 8) | in.read();
            }
            byte[] maskKey = null;
            if (masked) {
                maskKey = new byte[4];
                for (int i = 0; i < 4; i++) maskKey[i] = (byte) in.read();
            }
            byte[] payload = new byte[(int) len];
            for (int i = 0; i < len; i++) payload[i] = (byte) in.read();
            if (masked) {
                for (int i = 0; i < payload.length; i++) payload[i] ^= maskKey[i % 4];
            }

            if (opcode == 0x8) { // close: reply with status 1000 (normal closure)
                out.write(new byte[]{(byte) 0x88, 0x02, 0x03, (byte) 0xE8});
                out.flush();
                return;
            }
            if (opcode == 0x1 || opcode == 0x2) { // echo text/binary back unmasked
                byte[] header;
                if (payload.length < 126) {
                    header = new byte[]{(byte) (0x80 | opcode), (byte) payload.length};
                } else {
                    header = new byte[]{(byte) (0x80 | opcode), 126, (byte) (payload.length >> 8), (byte) payload.length};
                }
                out.write(header);
                out.write(payload);
                out.flush();
            }
        }
    }

    static String readLine(InputStream in) throws Exception {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = in.read()) >= 0) {
            if (c == '\r') {
                int next = in.read();
                if (next == '\n') break;
                sb.append((char) c).append((char) next);
                continue;
            }
            sb.append((char) c);
        }
        return sb.toString();
    }
}
