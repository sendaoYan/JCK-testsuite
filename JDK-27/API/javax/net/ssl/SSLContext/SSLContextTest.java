/*
 * @test
 * @summary javax.net.ssl.SSLContext conformance: white-box structure + black-box behavior.
 * @run main SSLContextTest
 */
import java.lang.reflect.*;
import java.util.*;
import java.io.*;
import java.security.*;
import javax.net.ssl.*;
public class SSLContextTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    interface Act { Object run() throws Exception; }
    static Object expect(Act a) { try { return a.run(); } catch (Throwable t) { return t.getClass().getSimpleName(); } }
    static final String B64 = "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";
    static final char[] PASS = "passphrase".toCharArray();
    static KeyStore keyStore() throws Exception {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(new ByteArrayInputStream(Base64.getDecoder().decode(B64)), PASS);
        return ks;
    }
    static SSLContext newContext() throws Exception {
        KeyStore ks = keyStore();
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(ks, PASS);
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        KeyStore ts = KeyStore.getInstance("PKCS12"); ts.load(null, null);
        ts.setCertificateEntry("server", ks.getCertificate("server"));
        tmf.init(ts);
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(kmf.getKeyManagers(), tmf.getTrustManagers(), new SecureRandom());
        return ctx;
    }
    // ---- Part 1: white-box (structural) ----
    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("javax.net.ssl.SSLContext");
        check(Modifier.isPublic(c.getModifiers()), "public");
        check(!c.isInterface(), "not interface");
        check(Arrays.stream(Class.forName("javax.net.ssl.SSLContext").getMethods()).anyMatch(m -> m.getName().equals("getInstance")), "method getInstance");
        check(Arrays.stream(Class.forName("javax.net.ssl.SSLContext").getMethods()).anyMatch(m -> m.getName().equals("createSSLEngine")), "method createSSLEngine");
    }
    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() throws Exception {
        javax.net.ssl.SSLContext def = javax.net.ssl.SSLContext.getDefault();
        check(def != null, "default non-null");
        check(def.getProtocol() != null && !def.getProtocol().isEmpty(), "default protocol");
        check(def.getProvider() != null, "default provider");
        javax.net.ssl.SSLContext tls = javax.net.ssl.SSLContext.getInstance("TLS");
        javax.net.ssl.SSLContext tls13 = javax.net.ssl.SSLContext.getInstance("TLSv1.3");
        check(tls.getProtocol().equals("TLS"), "TLS protocol");
        check(tls13.getProtocol().equals("TLSv1.3"), "TLSv1.3 protocol");
        check(tls.getProvider() != null, "provider non-null");
        check(expect(() -> { javax.net.ssl.SSLContext.getInstance("BOGUS"); return "ok"; }).equals("NoSuchAlgorithmException"), "unknown algorithm");
        javax.net.ssl.SSLContext ctx = newContext();
        ctx.init(null, null, null);
        check(ctx.getSocketFactory() != null, "socket factory");
        check(ctx.getServerSocketFactory() != null, "server socket factory");
        check(ctx.getSocketFactory() instanceof javax.net.ssl.SSLSocketFactory, "factory is SSLSocketFactory");
        check(ctx.getServerSocketFactory() instanceof javax.net.ssl.SSLServerSocketFactory, "server factory type");
        javax.net.ssl.SSLEngine e1 = ctx.createSSLEngine();
        javax.net.ssl.SSLEngine e2 = ctx.createSSLEngine("peer", 8443);
        check(e1 != null && e2 != null, "engines non-null");
        check(e1.getPeerHost() == null && e1.getPeerPort() == -1, "default engine no peer");
        check(e2.getPeerHost().equals("peer") && e2.getPeerPort() == 8443, "engine peer set");
        check(ctx.getDefaultSSLParameters() != null && ctx.getSupportedSSLParameters() != null, "ssl params non-null");
        check(ctx.getClientSessionContext() != null && ctx.getServerSessionContext() != null, "session contexts non-null");
        javax.net.ssl.SSLParameters sup = ctx.getSupportedSSLParameters();
        check(sup.getProtocols() != null && sup.getProtocols().length > 0, "supported protocols non-empty");
    }
    // ---- Part 3: contract deepening (factory matrix + default context lifecycle) ----
    static void testContract() throws Exception {
        // algorithm matrix (fixed alias set, present on this JDK)
        for (String alg : new String[]{"TLS", "Default", "TLSv1.2", "TLSv1.3", "TLSv1", "TLSv1.1", "SSLv3"}) {
            SSLContext c = SSLContext.getInstance(alg);
            check(c.getProtocol().equals(alg), "getInstance(" + alg + ").getProtocol() echoes the name");
            check(c.getProvider() != null && "SunJSSE".equals(c.getProvider().getName()),
                    "getInstance(" + alg + ") resolved by SunJSSE");
        }
        check(expect(() -> { SSLContext.getInstance(null); return "ok"; }).equals("NullPointerException"),
                "getInstance(null) -> NullPointerException");
        check(expect(() -> { SSLContext.getInstance("NoSuchTLS"); return "ok"; }).equals("NoSuchAlgorithmException"),
                "unknown protocol -> NoSuchAlgorithmException");
        // DTLS support differs by JDK release
                SSLContext dtls = SSLContext.getInstance("DTLS");
        check(dtls != null && dtls.getProtocol().equals("DTLS"), "JDK-27 provides a DTLS context");
        // the default context is a lazily created "Default" protocol context
        check("Default".equals(SSLContext.getDefault().getProtocol()),
                "default context protocol is Default");
        SSLContext prev = SSLContext.getDefault();
        SSLContext mine = SSLContext.getInstance("TLS");
        mine.init(null, null, null);
        SSLContext.setDefault(mine);
        check(SSLContext.getDefault() == mine, "setDefault installs the new default");
        SSLContext.setDefault(prev);
        check(SSLContext.getDefault() == prev, "default restored");
        check(expect(() -> { SSLContext.setDefault(null); return "ok"; }).equals("NullPointerException"),
                "setDefault(null) -> NullPointerException");
        // init semantics: null arrays are legal (defaults), re-init is legal
        SSLContext u = SSLContext.getInstance("TLS");
        check(expect(() -> { u.createSSLEngine(); return "ok"; }).equals("IllegalStateException"),
                "createSSLEngine before init -> IllegalStateException");
        check(expect(() -> { u.getSocketFactory(); return "ok"; }).equals("IllegalStateException"),
                "getSocketFactory before init -> IllegalStateException");
        u.init(null, null, null);
        check(expect(() -> { u.init(null, null, null); return "ok"; }).equals("ok"),
                "re-init after init is allowed");
        // factory accessors mint a fresh instance per call
        SSLContext d = SSLContext.getInstance("TLS"); d.init(null, null, null);
        check(d.getSocketFactory() != d.getSocketFactory(),
                "getSocketFactory returns a fresh instance per call");
        check(d.getClientSessionContext() == d.getClientSessionContext(),
                "getClientSessionContext returns the same context object");
        check(d.getClientSessionContext() != d.getServerSessionContext(),
                "client and server session contexts are distinct");
        // parameter views: supported is a superset of default, both non-empty
        SSLParameters dp = d.getDefaultSSLParameters(), sp = d.getSupportedSSLParameters();
        check(dp.getProtocols() != null && dp.getProtocols().length > 0, "default parameters have protocols");
        java.util.Set<String> sup = new java.util.HashSet<String>(java.util.Arrays.asList(sp.getProtocols()));
        for (String p : dp.getProtocols()) check(sup.contains(p), "default protocol " + p + " is supported");
        check(sp.getCipherSuites() != null && sp.getCipherSuites().length > 0, "supported cipher suites non-empty");
    }
    // ===================== 契约深化：ALPN 协商 + 负向信任拒绝 =====================
    static void testAlpnHandshake() throws Exception {
        SSLContext serverCtx = newContext(); // server key + trusts its own cert
        SSLContext clientCtx = SSLContext.getInstance("TLS");
        KeyStore ks = keyStore();
        KeyStore ts = KeyStore.getInstance("PKCS12"); ts.load(null, null);
        ts.setCertificateEntry("server", ks.getCertificate("server"));
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(ts);
        clientCtx.init(null, tmf.getTrustManagers(), null);

        SSLServerSocket ss = (SSLServerSocket) serverCtx.getServerSocketFactory()
                .createServerSocket(0);
        SSLParameters sp = ss.getSSLParameters();
        sp.setApplicationProtocols(new String[]{"h2", "http/1.1"});
        ss.setSSLParameters(sp);

        final Throwable[] serverErr = new Throwable[1];
        final String[] serverAlpn = new String[1];
        Thread server = new Thread(() -> {
            try (SSLSocket s = (SSLSocket) ss.accept()) {
                s.startHandshake();
                serverAlpn[0] = s.getApplicationProtocol();
            } catch (Throwable t) { serverErr[0] = t; }
        });
        server.setDaemon(true);
        server.start();
        try {
            SSLSocket cs = (SSLSocket) clientCtx.getSocketFactory()
                    .createSocket("localhost", ss.getLocalPort());
            SSLParameters cp = cs.getSSLParameters();
            cp.setApplicationProtocols(new String[]{"http/1.1"});
            cs.setSSLParameters(cp);
            cs.startHandshake();
            String clientAlpn = cs.getApplicationProtocol();
            server.join(10_000);
            check(serverErr[0] == null, "server handshake completed without error");
            check("http/1.1".equals(clientAlpn), "client negotiated ALPN http/1.1: " + clientAlpn);
            check("http/1.1".equals(serverAlpn[0]), "server negotiated ALPN http/1.1: " + serverAlpn[0]);
            cs.close();
        } finally {
            ss.close();
        }
    }

    static void testNegativeTrust() throws Exception {
        SSLContext serverCtx = newContext();
        SSLContext defaultClient = SSLContext.getInstance("TLS");
        defaultClient.init(null, null, null); // default cacerts do not trust the self-signed cert

        SSLServerSocket ss = (SSLServerSocket) serverCtx.getServerSocketFactory().createServerSocket(0);
        final Throwable[] serverErr = new Throwable[1];
        Thread server = new Thread(() -> {
            try (SSLSocket s = (SSLSocket) ss.accept()) {
                s.startHandshake();
            } catch (Throwable t) { serverErr[0] = t; }
        });
        server.setDaemon(true);
        server.start();
        try {
            SSLSocket cs = (SSLSocket) defaultClient.getSocketFactory()
                    .createSocket("localhost", ss.getLocalPort());
            boolean failed = false;
            try {
                cs.startHandshake();
            } catch (SSLHandshakeException e) {
                failed = true;
            }
            check(failed, "untrusted server cert -> SSLHandshakeException");
            cs.close();
            server.join(10_000);
            check(serverErr[0] != null, "server side also observed the failed handshake");
        } finally {
            ss.close();
        }
    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        testContract();
        testAlpnHandshake();
        testNegativeTrust();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
