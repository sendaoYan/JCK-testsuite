/*
 * @test
 * @summary sun.tools.tree.Statement conformance: hierarchy and declared members via reflection.
 * @run main StatementTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StatementTest {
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
        Class<?> c = load("sun.tools.tree.Statement");
        check(c.getName().equals("sun.tools.tree.Statement"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.tree.Node"), "superclass sun.tools.tree.Node");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("check"), "declares check");
        check(ms.contains("checkBlockStatement"), "declares checkBlockStatement");
        check(ms.contains("checkDeclaration"), "declares checkDeclaration");
        check(ms.contains("checkLabel"), "declares checkLabel");
        check(ms.contains("checkMethod"), "declares checkMethod");
        check(ms.contains("code"), "declares code");
        check(ms.contains("codeFinally"), "declares codeFinally");
        check(ms.contains("copyInline"), "declares copyInline");
        check(ms.contains("costInline"), "declares costInline");
        check(ms.contains("eliminate"), "declares eliminate");
        check(ms.contains("firstConstructor"), "declares firstConstructor");
        check(ms.contains("hasLabel"), "declares hasLabel");
        check(ms.contains("inline"), "declares inline");
        check(ms.contains("insertStatement"), "declares insertStatement");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printIndent"), "declares printIndent");
        check(ms.contains("reach"), "declares reach");
        check(ms.contains("setLabel"), "declares setLabel");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEAD_END"), "declares field DEAD_END");
        check(fs.contains("MAXINLINECOST"), "declares field MAXINLINECOST");
        check(fs.contains("empty"), "declares field empty");
        check(fs.contains("labels"), "declares field labels");
        check(hasCtor(c, "int", "long"), "declares ctor(int,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
