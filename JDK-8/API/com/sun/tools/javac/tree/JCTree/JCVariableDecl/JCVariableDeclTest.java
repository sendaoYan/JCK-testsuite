/*
 * @test
 * @summary com.sun.tools.javac.tree.JCTree.JCVariableDecl conformance: hierarchy and declared members via reflection.
 * @run main JCVariableDeclTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JCVariableDeclTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.JCTree$JCVariableDecl");
        check(c.getName().equals("com.sun.tools.javac.tree.JCTree$JCVariableDecl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree$JCStatement"), "superclass com.sun.tools.javac.tree.JCTree$JCStatement");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.source.tree.VariableTree"), "implements com.sun.source.tree.VariableTree");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getInitializer"), "declares getInitializer");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameExpression"), "declares getNameExpression");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("getType"), "declares getType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("init"), "declares field init");
        check(fs.contains("mods"), "declares field mods");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("nameexpr"), "declares field nameexpr");
        check(fs.contains("sym"), "declares field sym");
        check(fs.contains("vartype"), "declares field vartype");
        check(hasCtor(c, "com.sun.tools.javac.tree.JCTree$JCModifiers", "com.sun.tools.javac.tree.JCTree$JCExpression", "com.sun.tools.javac.tree.JCTree$JCExpression"), "declares ctor(com.sun.tools.javac.tree.JCTree$JCModifiers,com.sun.tools.javac.tree.JCTree$JCExpression,com.sun.tools.javac.tree.JCTree$JCExpression)");
        check(hasCtor(c, "com.sun.tools.javac.tree.JCTree$JCModifiers", "com.sun.tools.javac.util.Name", "com.sun.tools.javac.tree.JCTree$JCExpression", "com.sun.tools.javac.tree.JCTree$JCExpression", "com.sun.tools.javac.code.Symbol$VarSymbol"), "declares ctor(com.sun.tools.javac.tree.JCTree$JCModifiers,com.sun.tools.javac.util.Name,com.sun.tools.javac.tree.JCTree$JCExpression,com.sun.tools.javac.tree.JCTree$JCExpression,com.sun.tools.javac.code.Symbol$VarSymbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
