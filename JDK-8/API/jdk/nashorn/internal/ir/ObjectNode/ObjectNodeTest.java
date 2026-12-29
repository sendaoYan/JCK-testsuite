/*
 * @test
 * @summary jdk.nashorn.internal.ir.ObjectNode conformance: hierarchy and declared members via reflection.
 * @run main ObjectNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.ObjectNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.ObjectNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Expression"), "superclass jdk.nashorn.internal.ir.Expression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.LexicalContextNode"), "implements jdk.nashorn.internal.ir.LexicalContextNode");
        check(in.contains("jdk.nashorn.internal.ir.Splittable"), "implements jdk.nashorn.internal.ir.Splittable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getElements"), "declares getElements");
        check(ms.contains("getSplitRanges"), "declares getSplitRanges");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("setElements"), "declares setElements");
        check(ms.contains("setSplitRanges"), "declares setSplitRanges");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("elements"), "declares field elements");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("splitRanges"), "declares field splitRanges");
        check(hasCtor(c, "jdk.nashorn.internal.ir.ObjectNode", "java.util.List", "java.util.List"), "declares ctor(jdk.nashorn.internal.ir.ObjectNode,java.util.List,java.util.List)");
        check(hasCtor(c, "long", "int", "java.util.List"), "declares ctor(long,int,java.util.List)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
