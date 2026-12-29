/*
 * @test
 * @summary com.sun.tools.jdi.ThreadReferenceImpl conformance: hierarchy and declared members via reflection.
 * @run main ThreadReferenceImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ThreadReferenceImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.ThreadReferenceImpl");
        check(c.getName().equals("com.sun.tools.jdi.ThreadReferenceImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.ObjectReferenceImpl"), "superclass com.sun.tools.jdi.ObjectReferenceImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ThreadReference"), "implements com.sun.jdi.ThreadReference");
        check(in.contains("com.sun.tools.jdi.VMListener"), "implements com.sun.tools.jdi.VMListener");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addListener"), "declares addListener");
        check(ms.contains("currentContendedMonitor"), "declares currentContendedMonitor");
        check(ms.contains("description"), "declares description");
        check(ms.contains("forceEarlyReturn"), "declares forceEarlyReturn");
        check(ms.contains("frame"), "declares frame");
        check(ms.contains("frameCount"), "declares frameCount");
        check(ms.contains("frames"), "declares frames");
        check(ms.contains("interrupt"), "declares interrupt");
        check(ms.contains("isAtBreakpoint"), "declares isAtBreakpoint");
        check(ms.contains("isSubrange"), "declares isSubrange");
        check(ms.contains("isSuspended"), "declares isSuspended");
        check(ms.contains("jdwpStatus"), "declares jdwpStatus");
        check(ms.contains("name"), "declares name");
        check(ms.contains("newCache"), "declares newCache");
        check(ms.contains("ownedMonitors"), "declares ownedMonitors");
        check(ms.contains("ownedMonitorsAndFrames"), "declares ownedMonitorsAndFrames");
        check(ms.contains("popFrames"), "declares popFrames");
        check(ms.contains("privateFrames"), "declares privateFrames");
        check(ms.contains("processThreadAction"), "declares processThreadAction");
        check(ms.contains("removeListener"), "declares removeListener");
        check(ms.contains("resetLocalCache"), "declares resetLocalCache");
        check(ms.contains("resume"), "declares resume");
        check(ms.contains("sendResumingCommand"), "declares sendResumingCommand");
        check(ms.contains("status"), "declares status");
        check(ms.contains("stop"), "declares stop");
        check(ms.contains("suspend"), "declares suspend");
        check(ms.contains("suspendCount"), "declares suspendCount");
        check(ms.contains("threadGroup"), "declares threadGroup");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeValueKey"), "declares typeValueKey");
        check(ms.contains("vmNotSuspended"), "declares vmNotSuspended");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("SUSPEND_STATUS_BREAK"), "declares field SUSPEND_STATUS_BREAK");
        check(fs.contains("SUSPEND_STATUS_SUSPENDED"), "declares field SUSPEND_STATUS_SUSPENDED");
        check(fs.contains("listeners"), "declares field listeners");
        check(fs.contains("localCache"), "declares field localCache");
        check(fs.contains("suspendedZombieCount"), "declares field suspendedZombieCount");
        check(fs.contains("threadGroup"), "declares field threadGroup");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "long"), "declares ctor(com.sun.jdi.VirtualMachine,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
