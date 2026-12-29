/*
 * @test
 * @summary sun.jvm.hotspot.tools.JMap conformance: hierarchy and declared members via reflection.
 * @run main JMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JMapTest {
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
        Class<?> c = load("sun.jvm.hotspot.tools.JMap");
        check(c.getName().equals("sun.jvm.hotspot.tools.JMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.tools.Tool"), "superclass sun.jvm.hotspot.tools.Tool");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getCommandFlags"), "declares getCommandFlags");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("main"), "declares main");
        check(ms.contains("needsJavaPrefix"), "declares needsJavaPrefix");
        check(ms.contains("printFlagsUsage"), "declares printFlagsUsage");
        check(ms.contains("run"), "declares run");
        check(ms.contains("writeHeapGXL"), "declares writeHeapGXL");
        check(ms.contains("writeHeapHprofBin"), "declares writeHeapHprofBin");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MODE_CLSTATS"), "declares field MODE_CLSTATS");
        check(fs.contains("MODE_FINALIZERINFO"), "declares field MODE_FINALIZERINFO");
        check(fs.contains("MODE_HEAP_GRAPH_GXL"), "declares field MODE_HEAP_GRAPH_GXL");
        check(fs.contains("MODE_HEAP_GRAPH_HPROF_BIN"), "declares field MODE_HEAP_GRAPH_HPROF_BIN");
        check(fs.contains("MODE_HEAP_SUMMARY"), "declares field MODE_HEAP_SUMMARY");
        check(fs.contains("MODE_HISTOGRAM"), "declares field MODE_HISTOGRAM");
        check(fs.contains("MODE_PMAP"), "declares field MODE_PMAP");
        check(fs.contains("mode"), "declares field mode");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "int"), "declares ctor(int)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.JVMDebugger"), "declares ctor(sun.jvm.hotspot.debugger.JVMDebugger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
