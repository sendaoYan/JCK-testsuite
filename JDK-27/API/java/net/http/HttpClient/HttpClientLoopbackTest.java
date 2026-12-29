/*
 * @test
 * @summary java.net.http loopback end-to-end: HttpClient GET/POST/async against a local
 *          com.sun.net.httpserver.HttpServer, asserting status code / body / header
 *          round-trip. Fills the JDK-27 java.net.http e2e gap (previously no real
 *          request/response exchange).
 * @run main HttpClientLoopbackTest
 */

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import com.sun.net.httpserver.HttpServer;

public class HttpClientLoopbackTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/echo", HttpClientLoopbackTest::echo);
        server.start();
        try {
            String base = "http://" + server.getAddress().getHostString()
                    + ":" + server.getAddress().getPort();
            testGetRoundTrip(base);
            testPostRoundTrip(base);
            testAsyncRoundTrip(base);
        } finally {
            server.stop(0);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }

    // Echo the method + request path + request body back, and attach a fixed
    // response header so the client can assert the header round-trip.
    static void echo(com.sun.net.httpserver.HttpExchange ex) throws IOException {
        byte[] body = ex.getRequestBody().readAllBytes();
        String payload = ex.getRequestMethod() + ":" + ex.getRequestURI().getPath()
                + ":" + new String(body, StandardCharsets.UTF_8);
        byte[] out = payload.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("X-Loopback", "yes");
        ex.sendResponseHeaders(200, out.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(out);
        }
    }

    static HttpClient client() {
        // com.sun.net.httpserver speaks HTTP/1.1 only, so pin the version to keep
        // the exchange deterministic (no h2c upgrade attempt).
        return HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    static void testGetRoundTrip(String base) throws Exception {
        HttpClient c = client();
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/echo?k=v"))
                    .header("X-Req", "get-probe")
                    .GET()
                    .build();
            HttpResponse<String> resp = c.send(req, HttpResponse.BodyHandlers.ofString());
            check(resp.statusCode() == 200, "GET status 200");
            check(resp.body().equals("GET:/echo:"), "GET body echoes method+path+empty body");
            check("yes".equals(resp.headers().firstValue("X-Loopback").orElse("")),
                    "GET response header round-trip");
            check("/echo".equals(resp.uri().getPath()), "GET response uri path");
        } finally {
            c.close();
        }
    }

    static void testPostRoundTrip(String base) throws Exception {
        HttpClient c = client();
        try {
            byte[] payload = "hello-\u4f60\u597d".getBytes(StandardCharsets.UTF_8);
            HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/echo"))
                    .header("Content-Type", "text/plain")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(payload))
                    .build();
            HttpResponse<String> resp = c.send(req, HttpResponse.BodyHandlers.ofString());
            check(resp.statusCode() == 200, "POST status 200");
            check(resp.body().equals("POST:/echo:hello-\u4f60\u597d"),
                    "POST body echo round-trip (UTF-8)");
        } finally {
            c.close();
        }
    }

    static void testAsyncRoundTrip(String base) throws Exception {
        HttpClient c = client();
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/echo"))
                    .GET()
                    .build();
            CompletableFuture<HttpResponse<String>> fut =
                    c.sendAsync(req, HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> resp = fut.get(10, TimeUnit.SECONDS);
            check(resp.statusCode() == 200, "async GET status 200");
            check(resp.body().equals("GET:/echo:"), "async GET body round-trip");
        } finally {
            c.close();
        }
    }
}
