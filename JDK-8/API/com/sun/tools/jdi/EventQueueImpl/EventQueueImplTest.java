/*
 * @test
 * @summary com.sun.tools.jdi.EventQueueImpl conformance: hierarchy and declared members via reflection.
 * @run main EventQueueImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EventQueueImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.EventQueueImpl");
        check(c.getName().equals("com.sun.tools.jdi.EventQueueImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.MirrorImpl"), "superclass com.sun.tools.jdi.MirrorImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.event.EventQueue"), "implements com.sun.jdi.event.EventQueue");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("close"), "declares close");
        check(ms.contains("enqueue"), "declares enqueue");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("removeInternal"), "declares removeInternal");
        check(ms.contains("removeUnfiltered"), "declares removeUnfiltered");
        check(ms.contains("shouldWait"), "declares shouldWait");
        check(ms.contains("size"), "declares size");
        check(ms.contains("startTimerThread"), "declares startTimerThread");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("closed"), "declares field closed");
        check(fs.contains("eventSets"), "declares field eventSets");
        check(fs.contains("target"), "declares field target");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "com.sun.tools.jdi.TargetVM"), "declares ctor(com.sun.jdi.VirtualMachine,com.sun.tools.jdi.TargetVM)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
