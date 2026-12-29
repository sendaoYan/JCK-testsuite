/*
 * @test
 * @summary sun.jvm.hotspot.interpreter.OopMapCacheEntry conformance: hierarchy and declared members via reflection.
 * @run main OopMapCacheEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OopMapCacheEntryTest {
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
        Class<?> c = load("sun.jvm.hotspot.interpreter.OopMapCacheEntry");
        check(c.getName().equals("sun.jvm.hotspot.interpreter.OopMapCacheEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allocateBitMask"), "declares allocateBitMask");
        check(ms.contains("bci"), "declares bci");
        check(ms.contains("entryAt"), "declares entryAt");
        check(ms.contains("fill"), "declares fill");
        check(ms.contains("fillForNative"), "declares fillForNative");
        check(ms.contains("isOop"), "declares isOop");
        check(ms.contains("isValue"), "declares isValue");
        check(ms.contains("iterateOop"), "declares iterateOop");
        check(ms.contains("method"), "declares method");
        check(ms.contains("numberOfEntries"), "declares numberOfEntries");
        check(ms.contains("setEmptyMask"), "declares setEmptyMask");
        check(ms.contains("setMask"), "declares setMask");
        check(ms.contains("verifyMask"), "declares verifyMask");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bci"), "declares field bci");
        check(fs.contains("mask"), "declares field mask");
        check(fs.contains("maskSize"), "declares field maskSize");
        check(fs.contains("method"), "declares field method");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
