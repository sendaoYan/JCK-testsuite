/*
 * @test
 * @summary java.net.http.HttpClient contract deepening over a local loopback
 *          HttpServer: redirect following (NORMAL), cookie round-trip via
 *          CookieManager, HTTP Basic authentication via Authenticator, and
 *          request timeout -> HttpTimeoutException. Complements the existing
 *          builder/lifecycle and basic GET/POST round-trip coverage.
 * @run main HttpClientDeepTest
 */

import java.io.IOException;
import java.io.OutputStream;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class HttpClientDeepTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/redirect", ex -> redirect(ex));
        server.createContext("/final", ex -> respond(ex, 200, "done"));
        server.createContext("/setcookie", ex -> {
            ex.getResponseHeaders().add("Set-Cookie", "flavor=chocolate; Path=/");
            respond(ex, 200, "cookie-set");
        });
        server.createContext("/getcookie", ex -> {
            String cookie = ex.getRequestHeaders().getFirst("Cookie");
            respond(ex, 200, cookie == null ? "none" : cookie);
        });
        server.createContext("/auth", ex -> {
            String auth = ex.getRequestHeaders().getFirst("Authorization");
            if (auth == null) {
                ex.getResponseHeaders().add("WWW-Authenticate", "Basic realm=\"jck\"");
                respond(ex, 401, "unauthorized");
            } else {
                respond(ex, 200, auth);
            }
        });
        server.createContext("/slow", ex -> {
            try {
                Thread.sleep(3000); // deliberate slow endpoint for the timeout test
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            respond(ex, 200, "too-late");
        });
        server.start();
        try {
            String base = "http://" + server.getAddress().getHostString()
                    + ":" + server.getAddress().getPort();
            testRedirect(base);
            testCookie(base);
            testAuth(base);
            testTimeout(base);
        } finally {
            server.stop(0);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }

    static void redirect(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().add("Location", "/final");
        respond(ex, 302, "redirecting");
    }

    static void respond(HttpExchange ex, int status, String body) throws IOException {
        byte[] out = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, out.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(out);
        }
    }

    static void testRedirect(String base) throws Exception {
        HttpClient c = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/redirect")).GET().build();
            HttpResponse<String> resp = c.send(req, HttpResponse.BodyHandlers.ofString());
            check(resp.statusCode() == 200, "redirect lands on 200");
            check("/final".equals(resp.uri().getPath()), "redirect followed to /final");
            check("done".equals(resp.body()), "redirect final body");
        } finally {
            c.close();
        }

        // NEVER: no following; the 302 is returned as-is.
        HttpClient never = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();
        try {
            HttpResponse<String> resp = never.send(
                    HttpRequest.newBuilder(URI.create(base + "/redirect")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            check(resp.statusCode() == 302, "NEVER returns 302 unchanged");
        } finally {
            never.close();
        }
    }

    static void testCookie(String base) throws Exception {
        CookieManager cm = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        HttpClient c = HttpClient.newBuilder().cookieHandler(cm).build();
        try {
            HttpRequest set = HttpRequest.newBuilder(URI.create(base + "/setcookie")).GET().build();
            HttpResponse<String> r1 = c.send(set, HttpResponse.BodyHandlers.ofString());
            check(r1.statusCode() == 200, "setcookie response 200");
            check(cm.getCookieStore().getCookies().size() >= 1, "cookie stored in CookieManager");

            HttpRequest get = HttpRequest.newBuilder(URI.create(base + "/getcookie")).GET().build();
            HttpResponse<String> r2 = c.send(get, HttpResponse.BodyHandlers.ofString());
            check(r2.statusCode() == 200, "getcookie response 200");
            check(r2.body().contains("flavor=chocolate"), "client sent stored cookie back: " + r2.body());
        } finally {
            c.close();
        }
    }

    static void testAuth(String base) throws Exception {
        char[] pass = "secret".toCharArray();
        Authenticator au = new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("user", pass);
            }
        };
        HttpClient c = HttpClient.newBuilder().authenticator(au).build();
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/auth")).GET().build();
            HttpResponse<String> resp = c.send(req, HttpResponse.BodyHandlers.ofString());
            check(resp.statusCode() == 200, "auth challenge resolved to 200");
            String expected = "Basic " + Base64.getEncoder().encodeToString("user:secret".getBytes(StandardCharsets.UTF_8));
            check(expected.equals(resp.body()), "client sent Basic credentials");
        } finally {
            c.close();
        }
    }

    static void testTimeout(String base) throws Exception {
        HttpClient c = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/slow"))
                    .timeout(Duration.ofSeconds(1)).GET().build();
            boolean timedOut = false;
            try {
                c.send(req, HttpResponse.BodyHandlers.ofString());
            } catch (java.net.http.HttpTimeoutException e) {
                timedOut = true;
            }
            check(timedOut, "slow response beyond request timeout -> HttpTimeoutException");
        } finally {
            c.close();
        }
    }
}
