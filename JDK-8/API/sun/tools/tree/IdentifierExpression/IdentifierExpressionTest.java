/*
 * @test
 * @summary sun.tools.tree.IdentifierExpression conformance: hierarchy and declared members via reflection.
 * @run main IdentifierExpressionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IdentifierExpressionTest {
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
        Class<?> c = load("sun.tools.tree.IdentifierExpression");
        check(c.getName().equals("sun.tools.tree.IdentifierExpression"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.tree.Expression"), "superclass sun.tools.tree.Expression");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("assign"), "declares assign");
        check(ms.contains("bind"), "declares bind");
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
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getAssigner"), "declares getAssigner");
        check(ms.contains("getImplementation"), "declares getImplementation");
        check(ms.contains("getUpdater"), "declares getUpdater");
        check(ms.contains("inline"), "declares inline");
        check(ms.contains("inlineLHS"), "declares inlineLHS");
        check(ms.contains("inlineValue"), "declares inlineValue");
        check(ms.contains("isConstant"), "declares isConstant");
        check(ms.contains("print"), "declares print");
        check(ms.contains("toResolvedType"), "declares toResolvedType");
        check(ms.contains("toType"), "declares toType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("field"), "declares field field");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("implementation"), "declares field implementation");
        check(hasCtor(c, "long", "sun.tools.java.Identifier"), "declares ctor(long,sun.tools.java.Identifier)");
        check(hasCtor(c, "long", "sun.tools.java.MemberDefinition"), "declares ctor(long,sun.tools.java.MemberDefinition)");
        check(hasCtor(c, "sun.tools.java.IdentifierToken"), "declares ctor(sun.tools.java.IdentifierToken)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
