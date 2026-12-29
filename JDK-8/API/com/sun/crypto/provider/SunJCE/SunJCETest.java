/*
 * @test
 * @summary com.sun.crypto.provider.SunJCE conformance: hierarchy and declared members via reflection.
 * @run main SunJCETest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SunJCETest {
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
        Class<?> c = load("com.sun.crypto.provider.SunJCE");
        check(c.getName().equals("com.sun.crypto.provider.SunJCE"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.security.Provider"), "superclass java.security.Provider");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getRandom"), "declares getRandom");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("OID_PKCS12_DESede"), "declares field OID_PKCS12_DESede");
        check(fs.contains("OID_PKCS12_RC2_128"), "declares field OID_PKCS12_RC2_128");
        check(fs.contains("OID_PKCS12_RC2_40"), "declares field OID_PKCS12_RC2_40");
        check(fs.contains("OID_PKCS12_RC4_128"), "declares field OID_PKCS12_RC4_128");
        check(fs.contains("OID_PKCS12_RC4_40"), "declares field OID_PKCS12_RC4_40");
        check(fs.contains("OID_PKCS3"), "declares field OID_PKCS3");
        check(fs.contains("OID_PKCS5_MD5_DES"), "declares field OID_PKCS5_MD5_DES");
        check(fs.contains("OID_PKCS5_PBES2"), "declares field OID_PKCS5_PBES2");
        check(fs.contains("OID_PKCS5_PBKDF2"), "declares field OID_PKCS5_PBKDF2");
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("info"), "declares field info");
        check(fs.contains("instance"), "declares field instance");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
