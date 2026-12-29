/*
 * @test
 * @summary com.sun.jdi.request.StepRequest conformance: hierarchy and declared members via reflection.
 * @run main StepRequestTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StepRequestTest {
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
        Class<?> c = load("com.sun.jdi.request.StepRequest");
        check(c.getName().equals("com.sun.jdi.request.StepRequest"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.request.EventRequest"), "implements com.sun.jdi.request.EventRequest");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClassExclusionFilter"), "declares addClassExclusionFilter");
        check(ms.contains("addClassFilter"), "declares addClassFilter");
        check(ms.contains("addInstanceFilter"), "declares addInstanceFilter");
        check(ms.contains("depth"), "declares depth");
        check(ms.contains("size"), "declares size");
        check(ms.contains("thread"), "declares thread");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("STEP_INTO"), "declares field STEP_INTO");
        check(fs.contains("STEP_LINE"), "declares field STEP_LINE");
        check(fs.contains("STEP_MIN"), "declares field STEP_MIN");
        check(fs.contains("STEP_OUT"), "declares field STEP_OUT");
        check(fs.contains("STEP_OVER"), "declares field STEP_OVER");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
