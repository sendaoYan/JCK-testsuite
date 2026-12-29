/*
 * @test
 * @summary com.sun.tools.javac.util.ListBuffer conformance: hierarchy and declared members via reflection.
 * @run main ListBufferTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ListBufferTest {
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
        Class<?> c = load("com.sun.tools.javac.util.ListBuffer");
        check(c.getName().equals("com.sun.tools.javac.util.ListBuffer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.util.AbstractQueue"), "superclass java.util.AbstractQueue");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("addAll"), "declares addAll");
        check(ms.contains("append"), "declares append");
        check(ms.contains("appendArray"), "declares appendArray");
        check(ms.contains("appendList"), "declares appendList");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("containsAll"), "declares containsAll");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("first"), "declares first");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("last"), "declares last");
        check(ms.contains("length"), "declares length");
        check(ms.contains("next"), "declares next");
        check(ms.contains("nonEmpty"), "declares nonEmpty");
        check(ms.contains("of"), "declares of");
        check(ms.contains("offer"), "declares offer");
        check(ms.contains("peek"), "declares peek");
        check(ms.contains("poll"), "declares poll");
        check(ms.contains("prepend"), "declares prepend");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("removeAll"), "declares removeAll");
        check(ms.contains("retainAll"), "declares retainAll");
        check(ms.contains("size"), "declares size");
        check(ms.contains("toArray"), "declares toArray");
        check(ms.contains("toList"), "declares toList");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("count"), "declares field count");
        check(fs.contains("elems"), "declares field elems");
        check(fs.contains("last"), "declares field last");
        check(fs.contains("shared"), "declares field shared");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
