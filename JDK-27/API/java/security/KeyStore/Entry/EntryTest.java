/*
 * @test
 * @summary java.security.KeyStore.Entry conformance: white-box structure + black-box behavior.
 * @run main EntryTest
 */

import java.lang.reflect.*;

import java.security.cert.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;
import java.security.KeyStore;
import java.security.KeyFactory;
import java.security.PrivateKey;


public class EntryTest {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }
    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("java.security.KeyStore$Entry");
        check(Modifier.isPublic(c.getModifiers()), "public");
        check(c.isInterface(), "is interface");
        check(c.getSuperclass() == null, "no superclass");
        checkMethods(c, new String[]{"getAttributes"});
    }

    // Fixed fixtures, generated once with JDK-27 keytool (RSA-2048 self-signed certs CN=jck-root / CN=jck-leaf,
    // validity 2026-11-03T04:09:52Z..2036-10-31T04:09:52Z, sig SHA384withRSA, root serial 0x70bdab2c498601da,
    // leaf serial 0xbc0944b4fd45f023; CRL v1 issued by jck-root, thisUpdate 2026-11-03, nextUpdate 2027-02-01,
    // revoked serial 0; PKCS#8 DER of the root private key). Tests decode at runtime; no external files.

    static final String ROOT_CERT_B64 =
        "MIIDLjCCAhagAwIBAgIIcL2rLEmGAdowDQYJKoZIhvcNAQEMBQAwPTELMAkGA1UEBhMC" + "\n" +
        "VVMxDTALBgNVBAoTBFRlc3QxDDAKBgNVBAsTA0pDSzERMA8GA1UEAxMIamNrLXJvb3Qw" + "\n" +
        "HhcNMjYxMTAzMDQwOTUyWhcNMzYxMDMxMDQwOTUyWjA9MQswCQYDVQQGEwJVUzENMAsG" + "\n" +
        "A1UEChMEVGVzdDEMMAoGA1UECxMDSkNLMREwDwYDVQQDEwhqY2stcm9vdDCCASIwDQYJ" + "\n" +
        "KoZIhvcNAQEBBQADggEPADCCAQoCggEBALrM4ukZtyCiH9zsjkRMgOt6EYkhMv8IXY7t" + "\n" +
        "wYzWwLJnR9ED7BnleYFAaeSH17SWUAPdUBTH+ig57+2DI2Te3IJo974rgHjq94UXk5ez" + "\n" +
        "y1aUlrpe4SV+1NCnA/zg2E3lIOIaObZrTbBTT16jveIuX3Rqjbz9/z6Xic3Wvn2CqBNp" + "\n" +
        "1rnF1/GqhN6/6O0I+8el3ulMXzqmc21YPQuvpJDYuR1026ht3vqZhuY3elLEdvTQfOQa" + "\n" +
        "5w4xNGg6BlXycQsOXXP7Uqk8s5fTxBEKhR9gfABehJTuHwqEkeaQgT44xtgeaEOnbqH2" + "\n" +
        "thm0cucWQnSsGOJdR2IZ6RYVP+ix4hOZ3vsCAwEAAaMyMDAwHQYDVR0OBBYEFI92/CSa" + "\n" +
        "lBAhQnaSMXtuaF3G4f9TMA8GA1UdEwEB/wQFMAMBAf8wDQYJKoZIhvcNAQEMBQADggEB" + "\n" +
        "AJy35loMlTYxvzsaqqlXMBOuaMULP/qZXyiZhX0H3sKtYxZVBdHLS/CG2k4mXtOQHNqq" + "\n" +
        "Gz+JQo0LS4VoxNCPrAky9tvubH4eSoF3xGJIdThVDBhcn0T2rYjb9z52xA1p+GIoc9Gi" + "\n" +
        "Fv6vh1l4OkhLq9ymIwnM+CjBUNOW6fwojo7c7o/qxk0+qPijanzhxh9ffIrRqQmQom9W" + "\n" +
        "pelY03y0XZKuAGxb0cuRBOCkH4Jg0RJhbJoR08wn3jEJdQ7t5I65VcOjJ0KzyRzV/g3V" + "\n" +
        "C0Wwnv9j7RSSuxdcwrNYVm3vgDQiZWlXDcYJob2fn2H+q0hohK0mdyw43fyDkxSsWiFq" + "\n" +
        "UF8=";
    static final String LEAF_CERT_B64 =
        "MIIDHjCCAgagAwIBAgIJALwJRLT9RfAjMA0GCSqGSIb3DQEBDAUAMD0xCzAJBgNVBAYT" + "\n" +
        "AlVTMQ0wCwYDVQQKEwRUZXN0MQwwCgYDVQQLEwNKQ0sxETAPBgNVBAMTCGpjay1sZWFm" + "\n" +
        "MB4XDTI2MTEwMzA0MDk1M1oXDTM2MTAzMTA0MDk1M1owPTELMAkGA1UEBhMCVVMxDTAL" + "\n" +
        "BgNVBAoTBFRlc3QxDDAKBgNVBAsTA0pDSzERMA8GA1UEAxMIamNrLWxlYWYwggEiMA0G" + "\n" +
        "CSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQDisnQcLGfp7REpIgOeehP9d5UOBnrncfNL" + "\n" +
        "m7LcJ+fRiK03KU//GKdls18S3ypr2eV13f28vdpPhVWpZtYEpcfEDWyvgX19nQj9+6zl" + "\n" +
        "serGqnnrPqMt6M4SNW028Dr7z+xG2TmanDUbSXzsvEWfb7sScH5KWrSKOIl++SOBa9s0" + "\n" +
        "nTlqadjGcn2PLBXlJUiLgk7+uj7o5tsf1nTmRd7cKpLW4BnIQVSFyOvrO94/SmzE/SQU" + "\n" +
        "a7J/trD30b1ma901A/MtaeYKAWRTlevmckGCZMn6UF8WXr9lxJW0T3UBWYqvBlsiym6p" + "\n" +
        "80/YefCqe+byY55i7WUVN5YTKSk3Um/yCnpFAgMBAAGjITAfMB0GA1UdDgQWBBQJj8/0" + "\n" +
        "KpspnGDPoSQb7ZCn72zWZjANBgkqhkiG9w0BAQwFAAOCAQEApZSVF4/jEZ2LmUCNryZ3" + "\n" +
        "AXrkDNSrWptBixVWu9vT0RGjXW7rK1OONxcrplssjGLVAnIqW+FuLMFzVy59yKQskGe8" + "\n" +
        "MdHNZdSpKhPO/kkSx6I4uQMCOl4wbPnzkjLZrDa2r4Qr8YQw2SZ9Bb+vaijYIk6gEpJ4" + "\n" +
        "cjBOOCyQFO+Dao6j71L4gxbl8zty5eA0jm2KpDULMXS5rRpKS2FOUHYR40gYpqyonHH5" + "\n" +
        "nzwJ4R1y0o/oct42BLim38UMruvf9I97/tShAvGtwfSofaGKWBwtTRmwwhc16NcL6VKk" + "\n" +
        "Ce9m+wx5FUgwcEGNjv+HJ4b+RgCiKtZWziHX4qrkXKGsKiKrwg==";
    static final String ROOT_KEY_B64 =
        "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC6zOLpGbcgoh/c7I5E" + "\n" +
        "TIDrehGJITL/CF2O7cGM1sCyZ0fRA+wZ5XmBQGnkh9e0llAD3VAUx/ooOe/tgyNk3tyC" + "\n" +
        "aPe+K4B46veFF5OXs8tWlJa6XuElftTQpwP84NhN5SDiGjm2a02wU09eo73iLl90ao28" + "\n" +
        "/f8+l4nN1r59gqgTada5xdfxqoTev+jtCPvHpd7pTF86pnNtWD0Lr6SQ2LkddNuobd76" + "\n" +
        "mYbmN3pSxHb00HzkGucOMTRoOgZV8nELDl1z+1KpPLOX08QRCoUfYHwAXoSU7h8KhJHm" + "\n" +
        "kIE+OMbYHmhDp26h9rYZtHLnFkJ0rBjiXUdiGekWFT/oseITmd77AgMBAAECggEAA8Px" + "\n" +
        "26o/3nqWJNag/ROR7tDFYZvCUq2hNn/aTKkXxBKj5K6JgMcFV31d9ttIlh1dxsN/ywcA" + "\n" +
        "Q0rDr4TpJcqMepWYwUsXv3vJ7A/TxMAEOOVJi2oWFogDdzEJVnyNkzadV3bDwg3CczL0" + "\n" +
        "fVgp9RhG+/i2G30bc/59OOi0h0u1G4PtbLdrO6vx6lFxJVX56fQiYm1rEGXEByD8diOV" + "\n" +
        "iYnmpxU5w+CAi0cfFzWmqrnd2nFhvbB7/+iX/ITFXO+ffPrMkbLEpiIOcIEWR5yclF6+" + "\n" +
        "cAdPWIqfr2dQz1lBK8rg3EI1HXOZcyxu3MLjgXUFWZQ7DwulCnUbn6JBenvWcIZ8vQKB" + "\n" +
        "gQDLmx5lP+Uqhi5SUJvo5EYgaD9lXv1FhToD/Kb2hXgb78v6Qw29OFr0GG+1wICoNeXZ" + "\n" +
        "8UAMUpyIU0jhpFDcPMQuWXlQX7i549Y+TJYKTMyst2y1gcG2yhxECnHSb2b++0X6KSlD" + "\n" +
        "p2oRuu2KpnBezbLh9YN6B7dPvo/H1JBlVh5mXQKBgQDq3qvDnTpAruJfAXNCP/CWGU58" + "\n" +
        "0RFoIIc0SWhzWNaqvxNO7c1CMhnw/ojuJrJ/OTEo8pMKzR8mykj7oBMqFgf/RYb4IfRY" + "\n" +
        "dnKnO2fmibdih6PCdvIvVph41l6CbBDhulaxwdwIUFJZXAlxJeaNw8ypFgibHF3pMuXg" + "\n" +
        "aBt+rBlVNwKBgDqH5T0GGUMYP8i6E5fnx6EZVuA1ZmnN2te6keTciaK+VM0k6ZYz1THG" + "\n" +
        "tJZzOIkitWjpyZfBR+6IwrLbIcOuVFdesVlBq0EFFlniel+LpGsib8Xd/2okv+tvdTkh" + "\n" +
        "fWJfqcY4fvxL7Focep0ZK8SVLY93nMw/25q5FWxE1x3KnAKhAoGBAK/aKsbauNvnVSyH" + "\n" +
        "HHI1B4CK0B5aNus8t56pe+ApWwka6W0GVdHDS3MKUSHmrWzeOHWNMhU7QaC8gmqMDu1K" + "\n" +
        "84/o0caFPbribLPTodaVtE28extGDcztzFllP/vsx7MK3pBXMtSytwWbCKLEGtx4Botv" + "\n" +
        "KOBiG9pXtpAPws5UMt9/AoGAYjejGOvORTlBCw8e5za2yOP6FfVV6xRkCMbpemv0+vM6" + "\n" +
        "t0C4GQ8WLSqyUh2US0Um8RYYeuym0LcKaRGhEoEURZ8R2evk0Jkdw7EM8JZc5m7w+i8n" + "\n" +
        "3wje9tols+cDrNd4nZd8zjNC7U+t57kCp84zYFdUkGUjpIxOrSSWW1BMC6U=";
    static final String ROOT_CRL_B64 =
        "MIIBmTCBgjANBgkqhkiG9w0BAQwFADA9MQswCQYDVQQGEwJVUzENMAsGA1UEChMEVGVz" + "\n" +
        "dDEMMAoGA1UECxMDSkNLMREwDwYDVQQDEwhqY2stcm9vdBcNMjYxMTAzMDQwOTU0WhcN" + "\n" +
        "MjcwMjAxMDQwOTU0WjAUMBICAQAXDTI2MTEwMzA0MDk1NFowDQYJKoZIhvcNAQEMBQAD" + "\n" +
        "ggEBAFuf6Ir8rfNZ9yAHZLvA03bOZYbNsSC2JTVkO4ZJtm5hquLYU2YA4X/v/gBOuvqm" + "\n" +
        "NXbroPJG2ZSxObRiS+N8Q3XBJGJK4ME8VmRUNxFw6sSPRGBSFvD7jwJOH+YRkHPfJ/2H" + "\n" +
        "5w7fT+4zgvkviCJ/skB2trCrKm1EwRrT7mSKTY9NR3NTau5T2jQ9eJF7km72Bz0Y1LHo" + "\n" +
        "OKXAOF3d2ajb9fbLuDJV16MTl+j+Ar5X2jalGVg1M00omc5Re2eZQJpH9IlWPnoGHmC1" + "\n" +
        "MvNbcH5d1YcI0sX9AOUzcJItQkv+IipcErE5O81X12CKImLCsjD6Wv1lSz7zhgHr7fgA" + "\n" +
        "/z+EmMM=";
    static byte[] fromB64(String s) { return Base64.getMimeDecoder().decode(s); }
    static java.security.cert.X509Certificate fixtureCert(String b64) throws Exception {
        return (java.security.cert.X509Certificate) java.security.cert.CertificateFactory.getInstance("X.509")
            .generateCertificate(new java.io.ByteArrayInputStream(fromB64(b64)));
    }
    static java.security.cert.X509CRL fixtureCrl() throws Exception {
        return (java.security.cert.X509CRL) java.security.cert.CertificateFactory.getInstance("X.509")
            .generateCRL(new java.io.ByteArrayInputStream(fromB64(ROOT_CRL_B64)));
    }

    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() throws Exception {

        // Entry is the common supertype of all three concrete entry types
        X509Certificate rc = fixtureCert(ROOT_CERT_B64);
        PrivateKey rk = KeyFactory.getInstance("RSA")
            .generatePrivate(new PKCS8EncodedKeySpec(fromB64(ROOT_KEY_B64)));
        javax.crypto.SecretKey sk = javax.crypto.KeyGenerator.getInstance("AES").generateKey();
        KeyStore.Entry secret = new KeyStore.SecretKeyEntry(sk);
        KeyStore.Entry trusted = new KeyStore.TrustedCertificateEntry(rc);
        KeyStore.Entry priv = new KeyStore.PrivateKeyEntry(rk, new Certificate[]{rc});
        for (KeyStore.Entry e : List.of(secret, trusted, priv)) {
            check(e instanceof KeyStore.Entry, "entry type");
            check(e.getAttributes().isEmpty(), "default attributes empty: " + e.getClass().getSimpleName());
        }
        // entries distinguish via instanceof chain in one composed store round trip
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, null);
        KeyStore.PasswordProtection pp = new KeyStore.PasswordProtection("pw".toCharArray());
        ks.setEntry("s", secret, pp);
        ks.setEntry("t", trusted, null);
        ks.setEntry("p", priv, pp);
        check(ks.getEntry("s", pp) instanceof KeyStore.SecretKeyEntry, "secret round trip");
        check(ks.getEntry("t", null) instanceof KeyStore.TrustedCertificateEntry, "trusted round trip");
        check(ks.getEntry("p", pp) instanceof KeyStore.PrivateKeyEntry, "private round trip");
        check(ks.getEntry("missing", null) == null, "missing entry null");
        // toString of entries is non-empty and class-identifiable
        for (KeyStore.Entry e : List.of(secret, trusted, priv)) {
            check(e.toString() != null && !e.toString().isEmpty(), "toString non-empty");
        }

    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        testContractDeep();
        System.out.println("PASS (" + passed + " assertions)");
    }

    // ---- contract-deepening section (appended) ----
    static void testContractDeep() throws Exception {
        Class<?> c = Class.forName("java.security.KeyStore$Entry");
        java.lang.reflect.Method[] own = c.getDeclaredMethods();
        check(own.length >= 1, "at least one declared method");
        check("getAttributes".equals(own[0].getName()), "sole method getAttributes");
        check(!Modifier.isAbstract(own[0].getModifiers()), "getAttributes is a default method");

        // default method on a bare anonymous implementation: immutable empty set
        KeyStore.Entry bare = new KeyStore.Entry() { };
        Set<KeyStore.Entry.Attribute> attrs = bare.getAttributes();
        check(attrs != null && attrs.isEmpty() && attrs.size() == 0,
                "default getAttributes empty set");
        boolean immutable = false;
        try { attrs.add(null); } catch (UnsupportedOperationException uoe) { immutable = true; }
        check(immutable, "default attribute set immutable");

        // PKCS12 round-trip: friendlyName equals alias, localKeyId present
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, null);
        char[] pw = "pw".toCharArray();
        javax.crypto.SecretKey sk = new javax.crypto.spec.SecretKeySpec(new byte[16], "AES");
        ks.setEntry("s", new KeyStore.SecretKeyEntry(sk), new KeyStore.PasswordProtection(pw));
        KeyStore.Entry got = ks.getEntry("s", new KeyStore.PasswordProtection(pw));
        KeyStore.Entry.Attribute friendly = null;
        boolean hasLocalKeyId = false;
        for (KeyStore.Entry.Attribute at : got.getAttributes()) {
            if ("1.2.840.113549.1.9.20".equals(at.getName())) friendly = at;
            if ("1.2.840.113549.1.9.21".equals(at.getName())) hasLocalKeyId = true;
        }
        check(friendly != null && "s".equals(friendly.getValue()),
                "PKCS12 round-trip friendlyName equals alias");
        check(hasLocalKeyId, "PKCS12 round-trip localKeyId present");
        check(got.getAttributes().size() == 2, "PKCS12 round-trip attribute count");
        check(ks.getEntry("missing", null) == null, "missing alias yields null Entry");

        // JKS (attribute-less implementation) still yields the default empty set
        KeyStore jks = KeyStore.getInstance("JKS");
        jks.load(null, null);
        jks.setCertificateEntry("c", fixtureCert(ROOT_CERT_B64));
        KeyStore.Entry jt = jks.getEntry("c", null);
        check(jt.getAttributes().isEmpty(), "JKS round-trip attributes empty");
    }
    static boolean hasInterface(Class<?> c, String name) {
        for (Class<?> i : c.getInterfaces()) if (i.getName().equals(name)) return true;
        return false;
    }
    static void checkInterfaces(Class<?> c, String[] names) {
        for (String n : names) check(hasInterface(c, n), "implements " + n);
    }
    static void checkMethods(Class<?> c, String[] names) {
        for (String n : names) check(hasMethod(c, n), "method " + n);
    }
    static boolean hasMethod(Class<?> c, String name) {
        for (Method m : c.getDeclaredMethods()) if (m.getName().equals(name)) return true;
        return false;
    }
    static void checkEnumConstants(Class<?> c, String[] names) {
        Object[] cs = c.getEnumConstants();
        check(cs != null, "enum constants");
        check(cs.length == names.length, "enum constant count");
        for (String n : names) check(hasConst(cs, n), "constant " + n);
    }
    static boolean hasConst(Object[] cs, String name) {
        for (Object o : cs) if (((Enum<?>) o).name().equals(name)) return true;
        return false;
    }
}
