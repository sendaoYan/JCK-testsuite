/*
 * @test
 * @summary sun.tools.tree.ArrayAccessExpression conformance: hierarchy and declared members via reflection.
 * @run main ArrayAccessExpressionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArrayAccessExpressionTest {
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
        Class<?> c = load("sun.tools.tree.ArrayAccessExpression");
        check(c.getName().equals("sun.tools.tree.ArrayAccessExpression"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.tree.UnaryExpression"), "superclass sun.tools.tree.UnaryExpression");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkAmbigName"), "declares checkAmbigName");
        check(ms.contains("checkAssignOp"), "declares checkAssignOp");
        check(ms.contains("checkLHS"), "declares checkLHS");
        check(ms.contains("checkValue"), "declares checkValue");
        check(ms.contains("codeLValue"), "declares codeLValue");
        check(ms.contains("codeLoad"), "declares codeLoad");
        check(ms.contains("codeStore"), "declares codeStore");
        check(ms.contains("codeValue"), "declares codeValue");
        check(ms.contains("copyInline"), "declares copyInline");
        check(ms.contains("costInline"), "declares costInline");
        check(ms.contains("getAssigner"), "declares getAssigner");
        check(ms.contains("getUpdater"), "declares getUpdater");
        check(ms.contains("inline"), "declares inline");
        check(ms.contains("inlineLHS"), "declares inlineLHS");
        check(ms.contains("inlineValue"), "declares inlineValue");
        check(ms.contains("print"), "declares print");
        check(ms.contains("toType"), "declares toType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("index"), "declares field index");
        check(hasCtor(c, "long", "sun.tools.tree.Expression", "sun.tools.tree.Expression"), "declares ctor(long,sun.tools.tree.Expression,sun.tools.tree.Expression)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
