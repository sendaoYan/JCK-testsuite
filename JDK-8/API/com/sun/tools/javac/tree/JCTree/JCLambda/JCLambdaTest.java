/*
 * @test
 * @summary com.sun.tools.javac.tree.JCTree.JCLambda conformance: hierarchy and declared members via reflection.
 * @run main JCLambdaTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JCLambdaTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.JCTree$JCLambda");
        check(c.getName().equals("com.sun.tools.javac.tree.JCTree$JCLambda"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree$JCFunctionalExpression"), "superclass com.sun.tools.javac.tree.JCTree$JCFunctionalExpression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.source.tree.LambdaExpressionTree"), "implements com.sun.source.tree.LambdaExpressionTree");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getBody"), "declares getBody");
        check(ms.contains("getBodyKind"), "declares getBodyKind");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getParameters"), "declares getParameters");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("setType"), "declares setType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("body"), "declares field body");
        check(fs.contains("canCompleteNormally"), "declares field canCompleteNormally");
        check(fs.contains("paramKind"), "declares field paramKind");
        check(fs.contains("params"), "declares field params");
        check(hasCtor(c, "com.sun.tools.javac.util.List", "com.sun.tools.javac.tree.JCTree"), "declares ctor(com.sun.tools.javac.util.List,com.sun.tools.javac.tree.JCTree)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
