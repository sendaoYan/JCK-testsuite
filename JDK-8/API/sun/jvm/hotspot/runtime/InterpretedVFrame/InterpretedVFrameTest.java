/*
 * @test
 * @summary sun.jvm.hotspot.runtime.InterpretedVFrame conformance: hierarchy and declared members via reflection.
 * @run main InterpretedVFrameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InterpretedVFrameTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.InterpretedVFrame");
        check(c.getName().equals("sun.jvm.hotspot.runtime.InterpretedVFrame"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.JavaVFrame"), "superclass sun.jvm.hotspot.runtime.JavaVFrame");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressOfExpressionStackAt"), "declares addressOfExpressionStackAt");
        check(ms.contains("addressOfLocalAt"), "declares addressOfLocalAt");
        check(ms.contains("getBCI"), "declares getBCI");
        check(ms.contains("getExpressions"), "declares getExpressions");
        check(ms.contains("getLocals"), "declares getLocals");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("getMonitors"), "declares getMonitors");
        check(ms.contains("isInterpretedFrame"), "declares isInterpretedFrame");
        check(ms.contains("verify"), "declares verify");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.Frame", "sun.jvm.hotspot.runtime.RegisterMap", "sun.jvm.hotspot.runtime.JavaThread"), "declares ctor(sun.jvm.hotspot.runtime.Frame,sun.jvm.hotspot.runtime.RegisterMap,sun.jvm.hotspot.runtime.JavaThread)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
