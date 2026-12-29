/*
 * @test
 * @summary sun.jvm.hotspot.runtime.Threads conformance: hierarchy and declared members via reflection.
 * @run main ThreadsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ThreadsTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.Threads");
        check(c.getName().equals("sun.jvm.hotspot.runtime.Threads"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createJavaThreadWrapper"), "declares createJavaThreadWrapper");
        check(ms.contains("first"), "declares first");
        check(ms.contains("getNumberOfThreads"), "declares getNumberOfThreads");
        check(ms.contains("getPendingThreads"), "declares getPendingThreads");
        check(ms.contains("getWaitingThreads"), "declares getWaitingThreads");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("oopsDo"), "declares oopsDo");
        check(ms.contains("owningThreadFromMonitor"), "declares owningThreadFromMonitor");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("access"), "declares field access");
        check(fs.contains("numOfThreadsField"), "declares field numOfThreadsField");
        check(fs.contains("threadFactory"), "declares field threadFactory");
        check(fs.contains("threadListField"), "declares field threadListField");
        check(fs.contains("virtualConstructor"), "declares field virtualConstructor");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
