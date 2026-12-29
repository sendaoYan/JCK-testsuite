/*
 * @test
 * @summary sun.security.ec.ECDHKeyAgreement conformance: hierarchy and declared members via reflection.
 * @run main ECDHKeyAgreementTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ECDHKeyAgreementTest {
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
        Class<?> c = load("sun.security.ec.ECDHKeyAgreement");
        check(c.getName().equals("sun.security.ec.ECDHKeyAgreement"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.crypto.KeyAgreementSpi"), "superclass javax.crypto.KeyAgreementSpi");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("deriveKey"), "declares deriveKey");
        check(ms.contains("deriveKeyImpl"), "declares deriveKeyImpl");
        check(ms.contains("deriveKeyNative"), "declares deriveKeyNative");
        check(ms.contains("engineDoPhase"), "declares engineDoPhase");
        check(ms.contains("engineGenerateSecret"), "declares engineGenerateSecret");
        check(ms.contains("engineInit"), "declares engineInit");
        check(ms.contains("validate"), "declares validate");
        check(ms.contains("validateCoordinate"), "declares validateCoordinate");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("privateKey"), "declares field privateKey");
        check(fs.contains("publicKey"), "declares field publicKey");
        check(fs.contains("secretLen"), "declares field secretLen");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
