/*
 * @test
 * @summary sun.jvm.hotspot.ui.JavaThreadsPanel conformance: hierarchy and declared members via reflection.
 * @run main JavaThreadsPanelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaThreadsPanelTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.JavaThreadsPanel");
        check(c.getName().equals("sun.jvm.hotspot.ui.JavaThreadsPanel"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.ui.SAPanel"), "superclass sun.jvm.hotspot.ui.SAPanel");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.awt.event.ActionListener"), "implements java.awt.event.ActionListener");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("actionPerformed"), "declares actionPerformed");
        check(ms.contains("cache"), "declares cache");
        check(ms.contains("decache"), "declares decache");
        check(ms.contains("fireShowJavaStackTrace"), "declares fireShowJavaStackTrace");
        check(ms.contains("fireShowThreadCrashes"), "declares fireShowThreadCrashes");
        check(ms.contains("fireShowThreadInfo"), "declares fireShowThreadInfo");
        check(ms.contains("fireShowThreadOopInspector"), "declares fireShowThreadOopInspector");
        check(ms.contains("fireShowThreadStackMemory"), "declares fireShowThreadStackMemory");
        check(ms.contains("registerAction"), "declares registerAction");
        check(ms.contains("registerActions"), "declares registerActions");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("cachedThreads"), "declares field cachedThreads");
        check(fs.contains("dataModel"), "declares field dataModel");
        check(fs.contains("statusBar"), "declares field statusBar");
        check(fs.contains("threadTable"), "declares field threadTable");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
