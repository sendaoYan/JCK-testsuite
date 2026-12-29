/*
 * @test
 * @summary sun.jvm.hotspot.runtime.JavaVFrame conformance: hierarchy and declared members via reflection.
 * @run main JavaVFrameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaVFrameTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.JavaVFrame");
        check(c.getName().equals("sun.jvm.hotspot.runtime.JavaVFrame"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VFrame"), "superclass sun.jvm.hotspot.runtime.VFrame");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getBCI"), "declares getBCI");
        check(ms.contains("getExpressions"), "declares getExpressions");
        check(ms.contains("getLocals"), "declares getLocals");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("getMonitors"), "declares getMonitors");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isJavaFrame"), "declares isJavaFrame");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printActivation"), "declares printActivation");
        check(ms.contains("printActivationOn"), "declares printActivationOn");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("printStackValuesOn"), "declares printStackValuesOn");
        check(ms.contains("structuralCompare"), "declares structuralCompare");
        check(ms.contains("verify"), "declares verify");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.Frame", "sun.jvm.hotspot.runtime.RegisterMap", "sun.jvm.hotspot.runtime.JavaThread"), "declares ctor(sun.jvm.hotspot.runtime.Frame,sun.jvm.hotspot.runtime.RegisterMap,sun.jvm.hotspot.runtime.JavaThread)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
