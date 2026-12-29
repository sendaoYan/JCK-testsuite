/*
 * @test
 * @summary sun.jvm.hotspot.memory.GenCollectedHeap conformance: hierarchy and declared members via reflection.
 * @run main GenCollectedHeapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GenCollectedHeapTest {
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
        Class<?> c = load("sun.jvm.hotspot.memory.GenCollectedHeap");
        check(c.getName().equals("sun.jvm.hotspot.memory.GenCollectedHeap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.memory.SharedHeap"), "superclass sun.jvm.hotspot.memory.SharedHeap");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("capacity"), "declares capacity");
        check(ms.contains("getGen"), "declares getGen");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isIn"), "declares isIn");
        check(ms.contains("kind"), "declares kind");
        check(ms.contains("nGens"), "declares nGens");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("spec"), "declares spec");
        check(ms.contains("used"), "declares used");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("genFactory"), "declares field genFactory");
        check(fs.contains("genSpecsField"), "declares field genSpecsField");
        check(fs.contains("gensOffset"), "declares field gensOffset");
        check(fs.contains("nGensField"), "declares field nGensField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
