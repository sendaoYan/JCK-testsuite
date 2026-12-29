/*
 * @test
 * @summary sun.jvm.hotspot.tools.jcore.ClassDump conformance: hierarchy and declared members via reflection.
 * @run main ClassDumpTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassDumpTest {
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
        Class<?> c = load("sun.jvm.hotspot.tools.jcore.ClassDump");
        check(c.getName().equals("sun.jvm.hotspot.tools.jcore.ClassDump"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.tools.Tool"), "superclass sun.jvm.hotspot.tools.Tool");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("dumpKlass"), "declares dumpKlass");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("main"), "declares main");
        check(ms.contains("run"), "declares run");
        check(ms.contains("setClassFilter"), "declares setClassFilter");
        check(ms.contains("setJarOutput"), "declares setJarOutput");
        check(ms.contains("setOutputDirectory"), "declares setOutputDirectory");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classFilter"), "declares field classFilter");
        check(fs.contains("jarStream"), "declares field jarStream");
        check(fs.contains("outputDirectory"), "declares field outputDirectory");
        check(fs.contains("pkgList"), "declares field pkgList");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.JVMDebugger", "java.lang.String"), "declares ctor(sun.jvm.hotspot.debugger.JVMDebugger,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
