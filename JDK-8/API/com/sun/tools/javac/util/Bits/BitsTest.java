/*
 * @test
 * @summary com.sun.tools.javac.util.Bits conformance: hierarchy and declared members via reflection.
 * @run main BitsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BitsTest {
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
        Class<?> c = load("com.sun.tools.javac.util.Bits");
        check(c.getName().equals("com.sun.tools.javac.util.Bits"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("andSet"), "declares andSet");
        check(ms.contains("assign"), "declares assign");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("diffSet"), "declares diffSet");
        check(ms.contains("dup"), "declares dup");
        check(ms.contains("dupBits"), "declares dupBits");
        check(ms.contains("excl"), "declares excl");
        check(ms.contains("excludeFrom"), "declares excludeFrom");
        check(ms.contains("incl"), "declares incl");
        check(ms.contains("inclRange"), "declares inclRange");
        check(ms.contains("internalAndSet"), "declares internalAndSet");
        check(ms.contains("internalReset"), "declares internalReset");
        check(ms.contains("isMember"), "declares isMember");
        check(ms.contains("isReset"), "declares isReset");
        check(ms.contains("main"), "declares main");
        check(ms.contains("nextBit"), "declares nextBit");
        check(ms.contains("orSet"), "declares orSet");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("sizeTo"), "declares sizeTo");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("trailingZeroBits"), "declares trailingZeroBits");
        check(ms.contains("xorSet"), "declares xorSet");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bits"), "declares field bits");
        check(fs.contains("currentState"), "declares field currentState");
        check(fs.contains("unassignedBits"), "declares field unassignedBits");
        check(fs.contains("wordlen"), "declares field wordlen");
        check(fs.contains("wordmask"), "declares field wordmask");
        check(fs.contains("wordshift"), "declares field wordshift");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "[I", "com.sun.tools.javac.util.Bits$BitsState"), "declares ctor([I,com.sun.tools.javac.util.Bits$BitsState)");
        check(hasCtor(c, "boolean"), "declares ctor(boolean)");
        check(hasCtor(c, "com.sun.tools.javac.util.Bits"), "declares ctor(com.sun.tools.javac.util.Bits)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
