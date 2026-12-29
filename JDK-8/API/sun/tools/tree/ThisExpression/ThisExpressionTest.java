/*
 * @test
 * @summary sun.tools.tree.ThisExpression conformance: hierarchy and declared members via reflection.
 * @run main ThisExpressionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ThisExpressionTest {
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
        Class<?> c = load("sun.tools.tree.ThisExpression");
        check(c.getName().equals("sun.tools.tree.ThisExpression"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.tree.Expression"), "superclass sun.tools.tree.Expression");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkValue"), "declares checkValue");
        check(ms.contains("codeValue"), "declares codeValue");
        check(ms.contains("copyInline"), "declares copyInline");
        check(ms.contains("getAssigner"), "declares getAssigner");
        check(ms.contains("getImplementation"), "declares getImplementation");
        check(ms.contains("getOuterArg"), "declares getOuterArg");
        check(ms.contains("getUpdater"), "declares getUpdater");
        check(ms.contains("inlineValue"), "declares inlineValue");
        check(ms.contains("isNonNull"), "declares isNonNull");
        check(ms.contains("print"), "declares print");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("field"), "declares field field");
        check(fs.contains("implementation"), "declares field implementation");
        check(fs.contains("outerArg"), "declares field outerArg");
        check(hasCtor(c, "int", "long"), "declares ctor(int,long)");
        check(hasCtor(c, "long"), "declares ctor(long)");
        check(hasCtor(c, "long", "sun.tools.tree.Context"), "declares ctor(long,sun.tools.tree.Context)");
        check(hasCtor(c, "long", "sun.tools.tree.Expression"), "declares ctor(long,sun.tools.tree.Expression)");
        check(hasCtor(c, "long", "sun.tools.tree.LocalMember"), "declares ctor(long,sun.tools.tree.LocalMember)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
