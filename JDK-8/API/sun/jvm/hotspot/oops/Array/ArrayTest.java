/*
 * @test
 * @summary sun.jvm.hotspot.oops.Array conformance: hierarchy and declared members via reflection.
 * @run main ArrayTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArrayTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.Array");
        check(c.getName().equals("sun.jvm.hotspot.oops.Array"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.Oop"), "superclass sun.jvm.hotspot.oops.Oop");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("baseOffsetInBytes"), "declares baseOffsetInBytes");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getObjectSize"), "declares getObjectSize");
        check(ms.contains("headerSize"), "declares headerSize");
        check(ms.contains("headerSizeInBytes"), "declares headerSizeInBytes");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("lengthOffsetInBytes"), "declares lengthOffsetInBytes");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("headerSize"), "declares field headerSize");
        check(fs.contains("lengthOffsetInBytes"), "declares field lengthOffsetInBytes");
        check(fs.contains("typeSize"), "declares field typeSize");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.OopHandle", "sun.jvm.hotspot.oops.ObjectHeap"), "declares ctor(sun.jvm.hotspot.debugger.OopHandle,sun.jvm.hotspot.oops.ObjectHeap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
