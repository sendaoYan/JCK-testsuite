/*
 * @test
 * @summary sun.tools.tree.MethodExpression conformance: hierarchy and declared members via reflection.
 * @run main MethodExpressionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodExpressionTest {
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
        Class<?> c = load("sun.tools.tree.MethodExpression");
        check(c.getName().equals("sun.tools.tree.MethodExpression"), "binary name");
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
        check(ms.contains("codeValue"), "declares codeValue");
        check(ms.contains("copyInline"), "declares copyInline");
        check(ms.contains("costInline"), "declares costInline");
        check(ms.contains("diagnoseMismatch"), "declares diagnoseMismatch");
        check(ms.contains("firstConstructor"), "declares firstConstructor");
        check(ms.contains("getImplementation"), "declares getImplementation");
        check(ms.contains("inline"), "declares inline");
        check(ms.contains("inlineMethod"), "declares inlineMethod");
        check(ms.contains("inlineValue"), "declares inlineValue");
        check(ms.contains("makeVarInits"), "declares makeVarInits");
        check(ms.contains("print"), "declares print");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MAXINLINECOST"), "declares field MAXINLINECOST");
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("field"), "declares field field");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("implementation"), "declares field implementation");
        check(fs.contains("isSuper"), "declares field isSuper");
        check(hasCtor(c, "long", "sun.tools.tree.Expression", "sun.tools.java.Identifier", "[Lsun.tools.tree.Expression;"), "declares ctor(long,sun.tools.tree.Expression,sun.tools.java.Identifier,[Lsun.tools.tree.Expression;)");
        check(hasCtor(c, "long", "sun.tools.tree.Expression", "sun.tools.java.MemberDefinition", "[Lsun.tools.tree.Expression;"), "declares ctor(long,sun.tools.tree.Expression,sun.tools.java.MemberDefinition,[Lsun.tools.tree.Expression;)");
        check(hasCtor(c, "long", "sun.tools.tree.Expression", "sun.tools.java.MemberDefinition", "[Lsun.tools.tree.Expression;", "boolean"), "declares ctor(long,sun.tools.tree.Expression,sun.tools.java.MemberDefinition,[Lsun.tools.tree.Expression;,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
