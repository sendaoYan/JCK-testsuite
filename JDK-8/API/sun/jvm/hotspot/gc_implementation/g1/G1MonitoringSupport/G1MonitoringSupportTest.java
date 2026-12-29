/*
 * @test
 * @summary sun.jvm.hotspot.gc_implementation.g1.G1MonitoringSupport conformance: hierarchy and declared members via reflection.
 * @run main G1MonitoringSupportTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class G1MonitoringSupportTest {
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
        Class<?> c = load("sun.jvm.hotspot.gc_implementation.g1.G1MonitoringSupport");
        check(c.getName().equals("sun.jvm.hotspot.gc_implementation.g1.G1MonitoringSupport"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("edenCommitted"), "declares edenCommitted");
        check(ms.contains("edenRegionNum"), "declares edenRegionNum");
        check(ms.contains("edenUsed"), "declares edenUsed");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("oldCommitted"), "declares oldCommitted");
        check(ms.contains("oldUsed"), "declares oldUsed");
        check(ms.contains("survivorCommitted"), "declares survivorCommitted");
        check(ms.contains("survivorRegionNum"), "declares survivorRegionNum");
        check(ms.contains("survivorUsed"), "declares survivorUsed");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("edenCommittedField"), "declares field edenCommittedField");
        check(fs.contains("edenUsedField"), "declares field edenUsedField");
        check(fs.contains("oldCommittedField"), "declares field oldCommittedField");
        check(fs.contains("oldUsedField"), "declares field oldUsedField");
        check(fs.contains("survivorCommittedField"), "declares field survivorCommittedField");
        check(fs.contains("survivorUsedField"), "declares field survivorUsedField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
