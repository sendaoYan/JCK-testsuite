/*
 * @test
 * @summary sun.jvm.hotspot.interpreter.BytecodeGetPut conformance: hierarchy and declared members via reflection.
 * @run main BytecodeGetPutTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BytecodeGetPutTest {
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
        Class<?> c = load("sun.jvm.hotspot.interpreter.BytecodeGetPut");
        check(c.getName().equals("sun.jvm.hotspot.interpreter.BytecodeGetPut"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.interpreter.BytecodeWithCPIndex"), "superclass sun.jvm.hotspot.interpreter.BytecodeWithCPIndex");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("name"), "declares name");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("toString"), "declares toString");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Method", "int"), "declares ctor(sun.jvm.hotspot.oops.Method,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
