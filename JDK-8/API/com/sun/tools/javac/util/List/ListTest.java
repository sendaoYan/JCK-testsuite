/*
 * @test
 * @summary com.sun.tools.javac.util.List conformance: hierarchy and declared members via reflection.
 * @run main ListTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ListTest {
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
        Class<?> c = load("com.sun.tools.javac.util.List");
        check(c.getName().equals("com.sun.tools.javac.util.List"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.util.AbstractCollection"), "superclass java.util.AbstractCollection");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.util.List"), "implements java.util.List");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("addAll"), "declares addAll");
        check(ms.contains("append"), "declares append");
        check(ms.contains("appendList"), "declares appendList");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("convert"), "declares convert");
        check(ms.contains("diff"), "declares diff");
        check(ms.contains("emptyIterator"), "declares emptyIterator");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("fill"), "declares fill");
        check(ms.contains("filter"), "declares filter");
        check(ms.contains("from"), "declares from");
        check(ms.contains("get"), "declares get");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("indexOf"), "declares indexOf");
        check(ms.contains("intersect"), "declares intersect");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("last"), "declares last");
        check(ms.contains("lastIndexOf"), "declares lastIndexOf");
        check(ms.contains("length"), "declares length");
        check(ms.contains("listIterator"), "declares listIterator");
        check(ms.contains("nil"), "declares nil");
        check(ms.contains("nonEmpty"), "declares nonEmpty");
        check(ms.contains("of"), "declares of");
        check(ms.contains("prepend"), "declares prepend");
        check(ms.contains("prependList"), "declares prependList");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("reverse"), "declares reverse");
        check(ms.contains("set"), "declares set");
        check(ms.contains("setTail"), "declares setTail");
        check(ms.contains("size"), "declares size");
        check(ms.contains("subList"), "declares subList");
        check(ms.contains("take"), "declares take");
        check(ms.contains("toArray"), "declares toArray");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EMPTYITERATOR"), "declares field EMPTYITERATOR");
        check(fs.contains("EMPTY_LIST"), "declares field EMPTY_LIST");
        check(fs.contains("head"), "declares field head");
        check(fs.contains("tail"), "declares field tail");
        check(hasCtor(c, "java.lang.Object", "com.sun.tools.javac.util.List"), "declares ctor(java.lang.Object,com.sun.tools.javac.util.List)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
