/*
 * @test
 * @summary com.sun.crypto.provider.RSACipher conformance: hierarchy and declared members via reflection.
 * @run main RSACipherTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RSACipherTest {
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
        Class<?> c = load("com.sun.crypto.provider.RSACipher");
        check(c.getName().equals("com.sun.crypto.provider.RSACipher"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.crypto.CipherSpi"), "superclass javax.crypto.CipherSpi");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("doFinal"), "declares doFinal");
        check(ms.contains("engineDoFinal"), "declares engineDoFinal");
        check(ms.contains("engineGetBlockSize"), "declares engineGetBlockSize");
        check(ms.contains("engineGetIV"), "declares engineGetIV");
        check(ms.contains("engineGetKeySize"), "declares engineGetKeySize");
        check(ms.contains("engineGetOutputSize"), "declares engineGetOutputSize");
        check(ms.contains("engineGetParameters"), "declares engineGetParameters");
        check(ms.contains("engineInit"), "declares engineInit");
        check(ms.contains("engineSetMode"), "declares engineSetMode");
        check(ms.contains("engineSetPadding"), "declares engineSetPadding");
        check(ms.contains("engineUnwrap"), "declares engineUnwrap");
        check(ms.contains("engineUpdate"), "declares engineUpdate");
        check(ms.contains("engineWrap"), "declares engineWrap");
        check(ms.contains("init"), "declares init");
        check(ms.contains("update"), "declares update");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("B0"), "declares field B0");
        check(fs.contains("MODE_DECRYPT"), "declares field MODE_DECRYPT");
        check(fs.contains("MODE_ENCRYPT"), "declares field MODE_ENCRYPT");
        check(fs.contains("MODE_SIGN"), "declares field MODE_SIGN");
        check(fs.contains("MODE_VERIFY"), "declares field MODE_VERIFY");
        check(fs.contains("PAD_NONE"), "declares field PAD_NONE");
        check(fs.contains("PAD_OAEP_MGF1"), "declares field PAD_OAEP_MGF1");
        check(fs.contains("PAD_PKCS1"), "declares field PAD_PKCS1");
        check(fs.contains("bufOfs"), "declares field bufOfs");
        check(fs.contains("buffer"), "declares field buffer");
        check(fs.contains("mode"), "declares field mode");
        check(fs.contains("oaepHashAlgorithm"), "declares field oaepHashAlgorithm");
        check(fs.contains("outputSize"), "declares field outputSize");
        check(fs.contains("padding"), "declares field padding");
        check(fs.contains("paddingType"), "declares field paddingType");
        check(fs.contains("privateKey"), "declares field privateKey");
        check(fs.contains("publicKey"), "declares field publicKey");
        check(fs.contains("random"), "declares field random");
        check(fs.contains("spec"), "declares field spec");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
