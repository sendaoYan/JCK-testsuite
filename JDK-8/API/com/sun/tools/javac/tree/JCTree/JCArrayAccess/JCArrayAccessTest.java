/*
 * @test
 * @summary com.sun.tools.javac.tree.JCTree.JCArrayAccess conformance: hierarchy and declared members via reflection.
 * @run main JCArrayAccessTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JCArrayAccessTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.JCTree$JCArrayAccess");
        check(c.getName().equals("com.sun.tools.javac.tree.JCTree$JCArrayAccess"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree$JCExpression"), "superclass com.sun.tools.javac.tree.JCTree$JCExpression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.source.tree.ArrayAccessTree"), "implements com.sun.source.tree.ArrayAccessTree");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getExpression"), "declares getExpression");
        check(ms.contains("getIndex"), "declares getIndex");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getTag"), "declares getTag");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("index"), "declares field index");
        check(fs.contains("indexed"), "declares field indexed");
        check(hasCtor(c, "com.sun.tools.javac.tree.JCTree$JCExpression", "com.sun.tools.javac.tree.JCTree$JCExpression"), "declares ctor(com.sun.tools.javac.tree.JCTree$JCExpression,com.sun.tools.javac.tree.JCTree$JCExpression)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
