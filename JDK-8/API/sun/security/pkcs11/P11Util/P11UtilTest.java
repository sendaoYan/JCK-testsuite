/*
 * @test
 * @summary sun.security.pkcs11.P11Util conformance: hierarchy and declared members via reflection.
 * @run main P11UtilTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class P11UtilTest {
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
        Class<?> c = load("sun.security.pkcs11.P11Util");
        check(c.getName().equals("sun.security.pkcs11.P11Util"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("concat"), "declares concat");
        check(ms.contains("convert"), "declares convert");
        check(ms.contains("getBytesUTF8"), "declares getBytesUTF8");
        check(ms.contains("getMagnitude"), "declares getMagnitude");
        check(ms.contains("getProvider"), "declares getProvider");
        check(ms.contains("getSunJceProvider"), "declares getSunJceProvider");
        check(ms.contains("getSunProvider"), "declares getSunProvider");
        check(ms.contains("getSunRsaSignProvider"), "declares getSunRsaSignProvider");
        check(ms.contains("sha1"), "declares sha1");
        check(ms.contains("subarray"), "declares subarray");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("LOCK"), "declares field LOCK");
        check(fs.contains("hexDigits"), "declares field hexDigits");
        check(fs.contains("sun"), "declares field sun");
        check(fs.contains("sunJce"), "declares field sunJce");
        check(fs.contains("sunRsaSign"), "declares field sunRsaSign");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
