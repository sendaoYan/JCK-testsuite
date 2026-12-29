/*
 * @test
 * @summary sun.jvm.hotspot.ci.ciInstanceKlass conformance: hierarchy and declared members via reflection.
 * @run main ciInstanceKlassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ciInstanceKlassTest {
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
        Class<?> c = load("sun.jvm.hotspot.ci.ciInstanceKlass");
        check(c.getName().equals("sun.jvm.hotspot.ci.ciInstanceKlass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.ci.ciKlass"), "superclass sun.jvm.hotspot.ci.ciKlass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("dumpReplayData"), "declares dumpReplayData");
        check(ms.contains("initState"), "declares initState");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isInitialized"), "declares isInitialized");
        check(ms.contains("isLinked"), "declares isLinked");
        check(ms.contains("isShared"), "declares isShared");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLASS_STATE_FULLY_INITIALIZED"), "declares field CLASS_STATE_FULLY_INITIALIZED");
        check(fs.contains("CLASS_STATE_LINKED"), "declares field CLASS_STATE_LINKED");
        check(fs.contains("initStateField"), "declares field initStateField");
        check(fs.contains("isSharedField"), "declares field isSharedField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
