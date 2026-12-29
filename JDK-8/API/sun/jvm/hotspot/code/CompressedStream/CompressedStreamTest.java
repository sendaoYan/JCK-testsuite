/*
 * @test
 * @summary sun.jvm.hotspot.code.CompressedStream conformance: hierarchy and declared members via reflection.
 * @run main CompressedStreamTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompressedStreamTest {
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
        Class<?> c = load("sun.jvm.hotspot.code.CompressedStream");
        check(c.getName().equals("sun.jvm.hotspot.code.CompressedStream"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("decodeSign"), "declares decodeSign");
        check(ms.contains("encodeSign"), "declares encodeSign");
        check(ms.contains("getBuffer"), "declares getBuffer");
        check(ms.contains("getPosition"), "declares getPosition");
        check(ms.contains("reverseInt"), "declares reverseInt");
        check(ms.contains("setPosition"), "declares setPosition");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BitsPerByte"), "declares field BitsPerByte");
        check(fs.contains("H"), "declares field H");
        check(fs.contains("L"), "declares field L");
        check(fs.contains("LogBitsPerByte"), "declares field LogBitsPerByte");
        check(fs.contains("MAX_i"), "declares field MAX_i");
        check(fs.contains("buffer"), "declares field buffer");
        check(fs.contains("lg_H"), "declares field lg_H");
        check(fs.contains("position"), "declares field position");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "int"), "declares ctor(sun.jvm.hotspot.debugger.Address,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
