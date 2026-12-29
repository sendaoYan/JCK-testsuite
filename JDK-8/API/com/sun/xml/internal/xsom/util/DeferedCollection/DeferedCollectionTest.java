/*
 * @test
 * @summary com.sun.xml.internal.xsom.util.DeferedCollection conformance: hierarchy and declared members via reflection.
 * @run main DeferedCollectionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DeferedCollectionTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.util.DeferedCollection");
        check(c.getName().equals("com.sun.xml.internal.xsom.util.DeferedCollection"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.util.Collection"), "implements java.util.Collection");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("addAll"), "declares addAll");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("containsAll"), "declares containsAll");
        check(ms.contains("fetch"), "declares fetch");
        check(ms.contains("fetchAll"), "declares fetchAll");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("removeAll"), "declares removeAll");
        check(ms.contains("retainAll"), "declares retainAll");
        check(ms.contains("size"), "declares size");
        check(ms.contains("toArray"), "declares toArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("archive"), "declares field archive");
        check(fs.contains("result"), "declares field result");
        check(hasCtor(c, "java.util.Iterator"), "declares ctor(java.util.Iterator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
