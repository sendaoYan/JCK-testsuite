/*
 * @test
 * @summary com.sun.tools.javac.tree.JCTree.JCNewClass conformance: hierarchy and declared members via reflection.
 * @run main JCNewClassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JCNewClassTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.JCTree$JCNewClass");
        check(c.getName().equals("com.sun.tools.javac.tree.JCTree$JCNewClass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree$JCPolyExpression"), "superclass com.sun.tools.javac.tree.JCTree$JCPolyExpression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.source.tree.NewClassTree"), "implements com.sun.source.tree.NewClassTree");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getArguments"), "declares getArguments");
        check(ms.contains("getClassBody"), "declares getClassBody");
        check(ms.contains("getEnclosingExpression"), "declares getEnclosingExpression");
        check(ms.contains("getIdentifier"), "declares getIdentifier");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("getTypeArguments"), "declares getTypeArguments");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("args"), "declares field args");
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("constructor"), "declares field constructor");
        check(fs.contains("constructorType"), "declares field constructorType");
        check(fs.contains("def"), "declares field def");
        check(fs.contains("encl"), "declares field encl");
        check(fs.contains("typeargs"), "declares field typeargs");
        check(fs.contains("varargsElement"), "declares field varargsElement");
        check(hasCtor(c, "com.sun.tools.javac.tree.JCTree$JCExpression", "com.sun.tools.javac.util.List", "com.sun.tools.javac.tree.JCTree$JCExpression", "com.sun.tools.javac.util.List", "com.sun.tools.javac.tree.JCTree$JCClassDecl"), "declares ctor(com.sun.tools.javac.tree.JCTree$JCExpression,com.sun.tools.javac.util.List,com.sun.tools.javac.tree.JCTree$JCExpression,com.sun.tools.javac.util.List,com.sun.tools.javac.tree.JCTree$JCClassDecl)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
