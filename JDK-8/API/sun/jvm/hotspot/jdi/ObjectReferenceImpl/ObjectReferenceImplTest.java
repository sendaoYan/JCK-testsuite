/*
 * @test
 * @summary sun.jvm.hotspot.jdi.ObjectReferenceImpl conformance: hierarchy and declared members via reflection.
 * @run main ObjectReferenceImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectReferenceImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.ObjectReferenceImpl");
        check(c.getName().equals("sun.jvm.hotspot.jdi.ObjectReferenceImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.ValueImpl"), "superclass sun.jvm.hotspot.jdi.ValueImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ObjectReference"), "implements com.sun.jdi.ObjectReference");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("computeMonitorInfo"), "declares computeMonitorInfo");
        check(ms.contains("countLockedObjects"), "declares countLockedObjects");
        check(ms.contains("disableCollection"), "declares disableCollection");
        check(ms.contains("enableCollection"), "declares enableCollection");
        check(ms.contains("entryCount"), "declares entryCount");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getPendingThreads"), "declares getPendingThreads");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getValues"), "declares getValues");
        check(ms.contains("getWaitingThreads"), "declares getWaitingThreads");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("invokeMethod"), "declares invokeMethod");
        check(ms.contains("isCollected"), "declares isCollected");
        check(ms.contains("nextID"), "declares nextID");
        check(ms.contains("owningThread"), "declares owningThread");
        check(ms.contains("owningThreadFromMonitor"), "declares owningThreadFromMonitor");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("referenceType"), "declares referenceType");
        check(ms.contains("referringObjects"), "declares referringObjects");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("type"), "declares type");
        check(ms.contains("uniqueID"), "declares uniqueID");
        check(ms.contains("waitingThreads"), "declares waitingThreads");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("entryCount"), "declares field entryCount");
        check(fs.contains("monitorInfoCached"), "declares field monitorInfoCached");
        check(fs.contains("myID"), "declares field myID");
        check(fs.contains("nextID"), "declares field nextID");
        check(fs.contains("owningThread"), "declares field owningThread");
        check(fs.contains("saObject"), "declares field saObject");
        check(fs.contains("waitingThreads"), "declares field waitingThreads");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "sun.jvm.hotspot.oops.Oop"), "declares ctor(com.sun.jdi.VirtualMachine,sun.jvm.hotspot.oops.Oop)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
