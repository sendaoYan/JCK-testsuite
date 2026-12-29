/*
 * @test
 * @summary com.sun.jdi.ThreadReference conformance: hierarchy and declared members via reflection.
 * @run main ThreadReferenceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ThreadReferenceTest {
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
        Class<?> c = load("com.sun.jdi.ThreadReference");
        check(c.getName().equals("com.sun.jdi.ThreadReference"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ObjectReference"), "implements com.sun.jdi.ObjectReference");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("currentContendedMonitor"), "declares currentContendedMonitor");
        check(ms.contains("forceEarlyReturn"), "declares forceEarlyReturn");
        check(ms.contains("frame"), "declares frame");
        check(ms.contains("frameCount"), "declares frameCount");
        check(ms.contains("frames"), "declares frames");
        check(ms.contains("interrupt"), "declares interrupt");
        check(ms.contains("isAtBreakpoint"), "declares isAtBreakpoint");
        check(ms.contains("isSuspended"), "declares isSuspended");
        check(ms.contains("name"), "declares name");
        check(ms.contains("ownedMonitors"), "declares ownedMonitors");
        check(ms.contains("ownedMonitorsAndFrames"), "declares ownedMonitorsAndFrames");
        check(ms.contains("popFrames"), "declares popFrames");
        check(ms.contains("resume"), "declares resume");
        check(ms.contains("status"), "declares status");
        check(ms.contains("stop"), "declares stop");
        check(ms.contains("suspend"), "declares suspend");
        check(ms.contains("suspendCount"), "declares suspendCount");
        check(ms.contains("threadGroup"), "declares threadGroup");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("THREAD_STATUS_MONITOR"), "declares field THREAD_STATUS_MONITOR");
        check(fs.contains("THREAD_STATUS_NOT_STARTED"), "declares field THREAD_STATUS_NOT_STARTED");
        check(fs.contains("THREAD_STATUS_RUNNING"), "declares field THREAD_STATUS_RUNNING");
        check(fs.contains("THREAD_STATUS_SLEEPING"), "declares field THREAD_STATUS_SLEEPING");
        check(fs.contains("THREAD_STATUS_UNKNOWN"), "declares field THREAD_STATUS_UNKNOWN");
        check(fs.contains("THREAD_STATUS_WAIT"), "declares field THREAD_STATUS_WAIT");
        check(fs.contains("THREAD_STATUS_ZOMBIE"), "declares field THREAD_STATUS_ZOMBIE");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
