/*
 * @test
 * @summary sun.jvm.hotspot.runtime.JavaThreadState conformance: hierarchy and declared members via reflection.
 * @run main JavaThreadStateTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaThreadStateTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.JavaThreadState");
        check(c.getName().equals("sun.jvm.hotspot.runtime.JavaThreadState"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BLOCKED"), "declares field BLOCKED");
        check(fs.contains("BLOCKED_TRANS"), "declares field BLOCKED_TRANS");
        check(fs.contains("IN_JAVA"), "declares field IN_JAVA");
        check(fs.contains("IN_JAVA_TRANS"), "declares field IN_JAVA_TRANS");
        check(fs.contains("IN_NATIVE"), "declares field IN_NATIVE");
        check(fs.contains("IN_NATIVE_TRANS"), "declares field IN_NATIVE_TRANS");
        check(fs.contains("IN_VM"), "declares field IN_VM");
        check(fs.contains("IN_VM_TRANS"), "declares field IN_VM_TRANS");
        check(fs.contains("NEW"), "declares field NEW");
        check(fs.contains("NEW_TRANS"), "declares field NEW_TRANS");
        check(fs.contains("UNINITIALIZED"), "declares field UNINITIALIZED");
        check(fs.contains("stringVal"), "declares field stringVal");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
