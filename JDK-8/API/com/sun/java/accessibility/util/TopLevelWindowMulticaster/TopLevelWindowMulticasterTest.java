/*
 * @test
 * @summary com.sun.java.accessibility.util.TopLevelWindowMulticaster conformance: hierarchy and declared members via reflection.
 * @run main TopLevelWindowMulticasterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TopLevelWindowMulticasterTest {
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
        Class<?> c = load("com.sun.java.accessibility.util.TopLevelWindowMulticaster");
        check(c.getName().equals("com.sun.java.accessibility.util.TopLevelWindowMulticaster"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.awt.AWTEventMulticaster"), "superclass java.awt.AWTEventMulticaster");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.java.accessibility.util.TopLevelWindowListener"), "implements com.sun.java.accessibility.util.TopLevelWindowListener");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("addInternal"), "declares addInternal");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("removeInternal"), "declares removeInternal");
        check(ms.contains("topLevelWindowCreated"), "declares topLevelWindowCreated");
        check(ms.contains("topLevelWindowDestroyed"), "declares topLevelWindowDestroyed");
        check(hasCtor(c, "java.util.EventListener", "java.util.EventListener"), "declares ctor(java.util.EventListener,java.util.EventListener)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
