/*
 * @test
 * @summary sun.tools.tree.NewInstanceExpression conformance: hierarchy and declared members via reflection.
 * @run main NewInstanceExpressionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NewInstanceExpressionTest {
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
        Class<?> c = load("sun.tools.tree.NewInstanceExpression");
        check(c.getName().equals("sun.tools.tree.NewInstanceExpression"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.tree.NaryExpression"), "superclass sun.tools.tree.NaryExpression");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("check"), "declares check");
        check(ms.contains("checkValue"), "declares checkValue");
        check(ms.contains("code"), "declares code");
        check(ms.contains("codeCommon"), "declares codeCommon");
        check(ms.contains("codeValue"), "declares codeValue");
        check(ms.contains("copyInline"), "declares copyInline");
        check(ms.contains("costInline"), "declares costInline");
        check(ms.contains("getOuterArg"), "declares getOuterArg");
        check(ms.contains("inline"), "declares inline");
        check(ms.contains("inlineNewInstance"), "declares inlineNewInstance");
        check(ms.contains("inlineValue"), "declares inlineValue");
        check(ms.contains("insertOuterLink"), "declares insertOuterLink");
        check(ms.contains("order"), "declares order");
        check(ms.contains("precedence"), "declares precedence");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MAXINLINECOST"), "declares field MAXINLINECOST");
        check(fs.contains("body"), "declares field body");
        check(fs.contains("field"), "declares field field");
        check(fs.contains("implMethod"), "declares field implMethod");
        check(fs.contains("outerArg"), "declares field outerArg");
        check(hasCtor(c, "long", "sun.tools.tree.Expression", "[Lsun.tools.tree.Expression;"), "declares ctor(long,sun.tools.tree.Expression,[Lsun.tools.tree.Expression;)");
        check(hasCtor(c, "long", "sun.tools.tree.Expression", "[Lsun.tools.tree.Expression;", "sun.tools.tree.Expression", "sun.tools.java.ClassDefinition"), "declares ctor(long,sun.tools.tree.Expression,[Lsun.tools.tree.Expression;,sun.tools.tree.Expression,sun.tools.java.ClassDefinition)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
