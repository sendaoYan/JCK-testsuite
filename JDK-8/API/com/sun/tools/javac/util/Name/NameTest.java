/*
 * @test
 * @summary com.sun.tools.javac.util.Name conformance: hierarchy and declared members via reflection.
 * @run main NameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NameTest {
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
        Class<?> c = load("com.sun.tools.javac.util.Name");
        check(c.getName().equals("com.sun.tools.javac.util.Name"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.element.Name"), "implements javax.lang.model.element.Name");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("append"), "declares append");
        check(ms.contains("charAt"), "declares charAt");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("contentEquals"), "declares contentEquals");
        check(ms.contains("getByteArray"), "declares getByteArray");
        check(ms.contains("getByteAt"), "declares getByteAt");
        check(ms.contains("getByteLength"), "declares getByteLength");
        check(ms.contains("getByteOffset"), "declares getByteOffset");
        check(ms.contains("getBytes"), "declares getBytes");
        check(ms.contains("getIndex"), "declares getIndex");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("lastIndexOf"), "declares lastIndexOf");
        check(ms.contains("length"), "declares length");
        check(ms.contains("startsWith"), "declares startsWith");
        check(ms.contains("subName"), "declares subName");
        check(ms.contains("subSequence"), "declares subSequence");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toUtf"), "declares toUtf");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("table"), "declares field table");
        check(hasCtor(c, "com.sun.tools.javac.util.Name$Table"), "declares ctor(com.sun.tools.javac.util.Name$Table)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
