/*
 * @test
 * @summary sun.jvm.hotspot.debugger.cdbg.basic.BasicDebugEvent conformance: hierarchy and declared members via reflection.
 * @run main BasicDebugEventTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicDebugEventTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.cdbg.basic.BasicDebugEvent");
        check(c.getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicDebugEvent"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.DebugEvent"), "implements sun.jvm.hotspot.debugger.cdbg.DebugEvent");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAddress"), "declares getAddress");
        check(ms.contains("getPC"), "declares getPC");
        check(ms.contains("getThread"), "declares getThread");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getUnknownEventDetail"), "declares getUnknownEventDetail");
        check(ms.contains("getWasWrite"), "declares getWasWrite");
        check(ms.contains("newAccessViolationEvent"), "declares newAccessViolationEvent");
        check(ms.contains("newAddressEvent"), "declares newAddressEvent");
        check(ms.contains("newBreakpointEvent"), "declares newBreakpointEvent");
        check(ms.contains("newLoadObjectLoadEvent"), "declares newLoadObjectLoadEvent");
        check(ms.contains("newLoadObjectUnloadEvent"), "declares newLoadObjectUnloadEvent");
        check(ms.contains("newPCEvent"), "declares newPCEvent");
        check(ms.contains("newSingleStepEvent"), "declares newSingleStepEvent");
        check(ms.contains("newUnknownEvent"), "declares newUnknownEvent");
        check(ms.contains("setAddress"), "declares setAddress");
        check(ms.contains("setPC"), "declares setPC");
        check(ms.contains("setThread"), "declares setThread");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("setUnknownEventDetail"), "declares setUnknownEventDetail");
        check(ms.contains("setWasWrite"), "declares setWasWrite");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("address"), "declares field address");
        check(fs.contains("detail"), "declares field detail");
        check(fs.contains("pc"), "declares field pc");
        check(fs.contains("thread"), "declares field thread");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("wasWrite"), "declares field wasWrite");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.cdbg.DebugEvent$Type", "sun.jvm.hotspot.debugger.ThreadProxy"), "declares ctor(sun.jvm.hotspot.debugger.cdbg.DebugEvent$Type,sun.jvm.hotspot.debugger.ThreadProxy)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
