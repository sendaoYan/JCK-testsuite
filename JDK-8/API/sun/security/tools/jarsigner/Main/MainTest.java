/*
 * @test
 * @summary sun.security.tools.jarsigner.Main conformance: hierarchy and declared members via reflection.
 * @run main MainTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MainTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static Class<?> load(String n) throws Exception {
        try { return Class.forName(n, false, null); } catch (Throwable t) {}
        try { return Class.forName(n, false, ClassLoader.getSystemClassLoader()); } catch (Throwable t) {}
        File jdk = new File(System.getProperty("java.home")).getParentFile();
        File sa = new File(new File(jdk, "lib"), "sa-jdi.jar");
        return Class.forName(n, false, new URLClassLoader(new URL[]{sa.toURI().toURL()}, ClassLoader.getSystemClassLoader()));
    }
    static boolean hasCtor(Class<?> c, String... p) {
        for (Constructor<?> k : c.getDeclaredConstructors()) {
            if (k.isSynthetic()) continue;
            Class<?>[] a = k.getParameterTypes();
            if (a.length != p.length) continue;
            boolean ok = true;
            for (int i = 0; i < a.length; i++) if (!a[i].getName().equals(p[i])) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }
    public static void main(String[] args) throws Exception {
        Class<?> c = load("sun.security.tools.jarsigner.Main");
        check(c.getName().equals("sun.security.tools.jarsigner.Main"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("certsAndTSInfo"), "declares certsAndTSInfo");
        check(ms.contains("checkCertUsage"), "declares checkCertUsage");
        check(ms.contains("checkWeakSign"), "declares checkWeakSign");
        check(ms.contains("displayMessagesAndResult"), "declares displayMessagesAndResult");
        check(ms.contains("error"), "declares error");
        check(ms.contains("findHeaderEnd"), "declares findHeaderEnd");
        check(ms.contains("findTrustAnchor"), "declares findTrustAnchor");
        check(ms.contains("fullusage"), "declares fullusage");
        check(ms.contains("getAliasInfo"), "declares getAliasInfo");
        check(ms.contains("getBytes"), "declares getBytes");
        check(ms.contains("getDefaultSignatureAlgorithm"), "declares getDefaultSignatureAlgorithm");
        check(ms.contains("getDigestAttributes"), "declares getDigestAttributes");
        check(ms.contains("getDigests"), "declares getDigests");
        check(ms.contains("getManifestFile"), "declares getManifestFile");
        check(ms.contains("getPass"), "declares getPass");
        check(ms.contains("getTsaCert"), "declares getTsaCert");
        check(ms.contains("inKeyStore"), "declares inKeyStore");
        check(ms.contains("inKeyStoreForOneSigner"), "declares inKeyStoreForOneSigner");
        check(ms.contains("loadKeyStore"), "declares loadKeyStore");
        check(ms.contains("loadSigningMechanism"), "declares loadSigningMechanism");
        check(ms.contains("main"), "declares main");
        check(ms.contains("parseArgs"), "declares parseArgs");
        check(ms.contains("printCert"), "declares printCert");
        check(ms.contains("printTimestamp"), "declares printTimestamp");
        check(ms.contains("run"), "declares run");
        check(ms.contains("signJar"), "declares signJar");
        check(ms.contains("signatureRelated"), "declares signatureRelated");
        check(ms.contains("signerInfo"), "declares signerInfo");
        check(ms.contains("updateDigests"), "declares updateDigests");
        check(ms.contains("usage"), "declares usage");
        check(ms.contains("usageNoArg"), "declares usageNoArg");
        check(ms.contains("validateCertChain"), "declares validateCertChain");
        check(ms.contains("verifyJar"), "declares verifyJar");
        check(ms.contains("verifyWithWeak"), "declares verifyWithWeak");
        check(ms.contains("writeBytes"), "declares writeBytes");
        check(ms.contains("writeEntry"), "declares writeEntry");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DIGEST_PRIMITIVE_SET"), "declares field DIGEST_PRIMITIVE_SET");
        check(fs.contains("DISABLED_CHECK"), "declares field DISABLED_CHECK");
        check(fs.contains("IN_KEYSTORE"), "declares field IN_KEYSTORE");
        check(fs.contains("IN_SCOPE"), "declares field IN_SCOPE");
        check(fs.contains("LEGACY_CHECK"), "declares field LEGACY_CHECK");
        check(fs.contains("META_INF"), "declares field META_INF");
        check(fs.contains("NONE"), "declares field NONE");
        check(fs.contains("NOT_ALIAS"), "declares field NOT_ALIAS");
        check(fs.contains("ONE_YEAR"), "declares field ONE_YEAR");
        check(fs.contains("P11KEYSTORE"), "declares field P11KEYSTORE");
        check(fs.contains("PARAM_STRING"), "declares field PARAM_STRING");
        check(fs.contains("SIGNED_BY_ALIAS"), "declares field SIGNED_BY_ALIAS");
        check(fs.contains("SIG_PRIMITIVE_SET"), "declares field SIG_PRIMITIVE_SET");
        check(fs.contains("SIX_MONTHS"), "declares field SIX_MONTHS");
        check(fs.contains("VERSION"), "declares field VERSION");
        check(fs.contains("alias"), "declares field alias");
        check(fs.contains("aliasNotInStore"), "declares field aliasNotInStore");
        check(fs.contains("altCertChain"), "declares field altCertChain");
        check(fs.contains("altSignerClass"), "declares field altSignerClass");
        check(fs.contains("altSignerClasspath"), "declares field altSignerClasspath");
        check(fs.contains("badExtendedKeyUsage"), "declares field badExtendedKeyUsage");
        check(fs.contains("badKeyUsage"), "declares field badKeyUsage");
        check(fs.contains("badNetscapeCertType"), "declares field badNetscapeCertType");
        check(fs.contains("baos"), "declares field baos");
        check(fs.contains("buffer"), "declares field buffer");
        check(fs.contains("cacheForInKS"), "declares field cacheForInKS");
        check(fs.contains("cacheForSignerInfo"), "declares field cacheForSignerInfo");
        check(fs.contains("certChain"), "declares field certChain");
        check(fs.contains("chainNotValidated"), "declares field chainNotValidated");
        check(fs.contains("chainNotValidatedReason"), "declares field chainNotValidatedReason");
        check(fs.contains("ckaliases"), "declares field ckaliases");
        check(fs.contains("collator"), "declares field collator");
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("digestalg"), "declares field digestalg");
        check(fs.contains("disabledAlg"), "declares field disabledAlg");
        check(fs.contains("disabledAlgFound"), "declares field disabledAlgFound");
        check(fs.contains("expireDate"), "declares field expireDate");
        check(fs.contains("expiredTimeForm"), "declares field expiredTimeForm");
        check(fs.contains("expiringTimeForm"), "declares field expiringTimeForm");
        check(fs.contains("externalSF"), "declares field externalSF");
        check(fs.contains("hasExpiredCert"), "declares field hasExpiredCert");
        check(fs.contains("hasExpiredTsaCert"), "declares field hasExpiredTsaCert");
        check(fs.contains("hasExpiringCert"), "declares field hasExpiringCert");
        check(fs.contains("hasExpiringTsaCert"), "declares field hasExpiringTsaCert");
        check(fs.contains("hasTimestampBlock"), "declares field hasTimestampBlock");
        check(fs.contains("hasUnsignedEntry"), "declares field hasUnsignedEntry");
        check(fs.contains("jarfile"), "declares field jarfile");
        check(fs.contains("keypass"), "declares field keypass");
        check(fs.contains("keystore"), "declares field keystore");
        check(fs.contains("legacyAlg"), "declares field legacyAlg");
        check(fs.contains("legacyDigestAlg"), "declares field legacyDigestAlg");
        check(fs.contains("legacySigAlg"), "declares field legacySigAlg");
        check(fs.contains("legacyTsaDigestAlg"), "declares field legacyTsaDigestAlg");
        check(fs.contains("noTimestamp"), "declares field noTimestamp");
        check(fs.contains("notSignedByAlias"), "declares field notSignedByAlias");
        check(fs.contains("notYetTimeForm"), "declares field notYetTimeForm");
        check(fs.contains("notYetValidCert"), "declares field notYetValidCert");
        check(fs.contains("nullStream"), "declares field nullStream");
        check(fs.contains("pkixParameters"), "declares field pkixParameters");
        check(fs.contains("privateKey"), "declares field privateKey");
        check(fs.contains("protectedPath"), "declares field protectedPath");
        check(fs.contains("providerArgs"), "declares field providerArgs");
        check(fs.contains("providerName"), "declares field providerName");
        check(fs.contains("providers"), "declares field providers");
        check(fs.contains("rb"), "declares field rb");
        check(fs.contains("showcerts"), "declares field showcerts");
        check(fs.contains("sigalg"), "declares field sigalg");
        check(fs.contains("sigfile"), "declares field sigfile");
        check(fs.contains("signManifest"), "declares field signManifest");
        check(fs.contains("signTimeForm"), "declares field signTimeForm");
        check(fs.contains("signedjar"), "declares field signedjar");
        check(fs.contains("signerSelfSigned"), "declares field signerSelfSigned");
        check(fs.contains("signingMechanism"), "declares field signingMechanism");
        check(fs.contains("store"), "declares field store");
        check(fs.contains("storeHash"), "declares field storeHash");
        check(fs.contains("storepass"), "declares field storepass");
        check(fs.contains("storetype"), "declares field storetype");
        check(fs.contains("strict"), "declares field strict");
        check(fs.contains("tSADigestAlg"), "declares field tSADigestAlg");
        check(fs.contains("tSAPolicyID"), "declares field tSAPolicyID");
        check(fs.contains("token"), "declares field token");
        check(fs.contains("trustedCerts"), "declares field trustedCerts");
        check(fs.contains("tsaAlias"), "declares field tsaAlias");
        check(fs.contains("tsaChainNotValidated"), "declares field tsaChainNotValidated");
        check(fs.contains("tsaChainNotValidatedReason"), "declares field tsaChainNotValidatedReason");
        check(fs.contains("tsaExpireDate"), "declares field tsaExpireDate");
        check(fs.contains("tsaUrl"), "declares field tsaUrl");
        check(fs.contains("validityTimeForm"), "declares field validityTimeForm");
        check(fs.contains("verbose"), "declares field verbose");
        check(fs.contains("verify"), "declares field verify");
        check(fs.contains("weakPublicKey"), "declares field weakPublicKey");
        check(fs.contains("zipFile"), "declares field zipFile");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
