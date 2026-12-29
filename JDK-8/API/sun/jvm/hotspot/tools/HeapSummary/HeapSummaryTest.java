/*
 * @test
 * @summary sun.jvm.hotspot.tools.HeapSummary conformance: hierarchy and declared members via reflection.
 * @run main HeapSummaryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HeapSummaryTest {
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
        Class<?> c = load("sun.jvm.hotspot.tools.HeapSummary");
        check(c.getName().equals("sun.jvm.hotspot.tools.HeapSummary"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.tools.Tool"), "superclass sun.jvm.hotspot.tools.Tool");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getFlagValue"), "declares getFlagValue");
        check(ms.contains("main"), "declares main");
        check(ms.contains("printG1Space"), "declares printG1Space");
        check(ms.contains("printGCAlgorithm"), "declares printGCAlgorithm");
        check(ms.contains("printGen"), "declares printGen");
        check(ms.contains("printInternStringStatistics"), "declares printInternStringStatistics");
        check(ms.contains("printMutableSpace"), "declares printMutableSpace");
        check(ms.contains("printPSYoungGen"), "declares printPSYoungGen");
        check(ms.contains("printSpace"), "declares printSpace");
        check(ms.contains("printValMB"), "declares printValMB");
        check(ms.contains("printValue"), "declares printValue");
        check(ms.contains("run"), "declares run");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FACTOR"), "declares field FACTOR");
        check(fs.contains("alignment"), "declares field alignment");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.JVMDebugger"), "declares ctor(sun.jvm.hotspot.debugger.JVMDebugger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
