/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ConsString conformance: hierarchy and declared members via reflection.
 * @run main ConsStringTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConsStringTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ConsString");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ConsString"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.CharSequence"), "implements java.lang.CharSequence");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("charAt"), "declares charAt");
        check(ms.contains("flatten"), "declares flatten");
        check(ms.contains("flattened"), "declares flattened");
        check(ms.contains("getComponents"), "declares getComponents");
        check(ms.contains("length"), "declares length");
        check(ms.contains("subSequence"), "declares subSequence");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("STATE_FLATTENED"), "declares field STATE_FLATTENED");
        check(fs.contains("STATE_NEW"), "declares field STATE_NEW");
        check(fs.contains("STATE_THRESHOLD"), "declares field STATE_THRESHOLD");
        check(fs.contains("left"), "declares field left");
        check(fs.contains("length"), "declares field length");
        check(fs.contains("right"), "declares field right");
        check(fs.contains("state"), "declares field state");
        check(hasCtor(c, "java.lang.CharSequence", "java.lang.CharSequence"), "declares ctor(java.lang.CharSequence,java.lang.CharSequence)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
