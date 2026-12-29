/*
 * @test
 * @summary com.sun.tools.javac.util.ServiceLoader conformance: hierarchy and declared members via reflection.
 * @run main ServiceLoaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ServiceLoaderTest {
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
        Class<?> c = load("com.sun.tools.javac.util.ServiceLoader");
        check(c.getName().equals("com.sun.tools.javac.util.ServiceLoader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Iterable"), "implements java.lang.Iterable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fail"), "declares fail");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("load"), "declares load");
        check(ms.contains("loadInstalled"), "declares loadInstalled");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseLine"), "declares parseLine");
        check(ms.contains("reload"), "declares reload");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PREFIX"), "declares field PREFIX");
        check(fs.contains("loader"), "declares field loader");
        check(fs.contains("lookupIterator"), "declares field lookupIterator");
        check(fs.contains("providers"), "declares field providers");
        check(fs.contains("service"), "declares field service");
        check(hasCtor(c, "java.lang.Class", "java.lang.ClassLoader"), "declares ctor(java.lang.Class,java.lang.ClassLoader)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
