/*
 * @test
 * @summary java.net.http.HttpClient over HTTPS: a self-signed server certificate
 *          generated at runtime via keytool is trusted by the client through a
 *          custom SSLContext, and a GET round-trips. Also asserts the response
 *          carries an SSLSession (fills the JDK-27 HTTPS gap; plain HTTP and
 *          redirect/cookie/auth/timeout are covered elsewhere).
 * @run main HttpClientTlsTest
 */

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManagerFactory;

import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;

public class HttpClientTlsTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("jck-tls");
        try {
            Path ksPath = tmp.resolve("ks.p12");
            generateKeystore(ksPath);

            char[] pass = "changeit".toCharArray();
            KeyStore ks = KeyStore.getInstance("PKCS12");
            ks.load(new FileInputStream(ksPath.toFile()), pass);

            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(ks, pass);
            SSLContext serverCtx = SSLContext.getInstance("TLS");
            serverCtx.init(kmf.getKeyManagers(), null, null);

            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(ks);
            SSLContext clientCtx = SSLContext.getInstance("TLS");
            clientCtx.init(null, tmf.getTrustManagers(), null);

            HttpsServer server = HttpsServer.create(
                    new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.setHttpsConfigurator(new HttpsConfigurator(serverCtx) {
                public void configure(com.sun.net.httpserver.HttpsParameters params) {
                    params.setSSLParameters(serverCtx.getDefaultSSLParameters());
                }
            });
            server.createContext("/", ex -> {
                byte[] body = "tls-ok".getBytes(StandardCharsets.UTF_8);
                ex.sendResponseHeaders(200, body.length);
                try (OutputStream os = ex.getResponseBody()) {
                    os.write(body);
                }
            });
            server.start();
            try {
                HttpClient c = HttpClient.newBuilder()
                        .sslContext(clientCtx)
                        .connectTimeout(Duration.ofSeconds(10))
                        .build();
                try {
                    String base = "https://" + server.getAddress().getHostString()
                            + ":" + server.getAddress().getPort();
                    HttpResponse<String> resp = c.send(
                            HttpRequest.newBuilder(URI.create(base + "/")).GET().build(),
                            HttpResponse.BodyHandlers.ofString());
                    check(resp.statusCode() == 200, "HTTPS status 200");
                    check("tls-ok".equals(resp.body()), "HTTPS body round-trip");
                    Optional<SSLSession> sess = resp.sslSession();
                    check(sess.isPresent(), "response carries an SSLSession");
                    if (sess.isPresent()) {
                        check(sess.get().getProtocol().startsWith("TLS"), "SSLSession protocol is TLS");
                        check(sess.get().getPeerCertificates().length >= 1, "peer cert chain non-empty");
                    }
                } finally {
                    c.close();
                }
            } finally {
                server.stop(0);
            }
        } finally {
            Files.walk(tmp).sorted(Comparator.reverseOrder())
                    .forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception e) { } });
        }
        System.out.println("PASS (" + passed + " assertions)");
    }

    static void generateKeystore(Path ksPath) throws Exception {
        String keytool = new File(new File(System.getProperty("java.home"), "bin"), "keytool").getAbsolutePath();
        ProcessBuilder pb = new ProcessBuilder(keytool,
                "-genkeypair", "-alias", "server", "-keyalg", "RSA", "-keysize", "2048",
                "-dname", "CN=localhost", "-validity", "1", "-storetype", "PKCS12",
                "-ext", "SAN=ip:127.0.0.1,dns:localhost",
                "-keystore", ksPath.toString(),
                "-storepass", "changeit", "-keypass", "changeit");
        pb.redirectErrorStream(true);
        Process p = pb.start();
        p.getInputStream().readAllBytes();
        check(p.waitFor(60, TimeUnit.SECONDS) && p.exitValue() == 0, "keytool generated the keystore");
        check(Files.exists(ksPath), "keystore file created");
    }
}
