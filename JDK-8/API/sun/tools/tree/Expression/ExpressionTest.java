/*
 * @test
 * @summary sun.tools.tree.Expression conformance: hierarchy and declared members via reflection.
 * @run main ExpressionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ExpressionTest {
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
        Class<?> c = load("sun.tools.tree.Expression");
        check(c.getName().equals("sun.tools.tree.Expression"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.tree.Node"), "superclass sun.tools.tree.Node");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("check"), "declares check");
        check(ms.contains("checkAmbigName"), "declares checkAmbigName");
        check(ms.contains("checkAssignOp"), "declares checkAssignOp");
        check(ms.contains("checkCondition"), "declares checkCondition");
        check(ms.contains("checkInitializer"), "declares checkInitializer");
        check(ms.contains("checkLHS"), "declares checkLHS");
        check(ms.contains("checkValue"), "declares checkValue");
        check(ms.contains("code"), "declares code");
        check(ms.contains("codeAppend"), "declares codeAppend");
        check(ms.contains("codeBranch"), "declares codeBranch");
        check(ms.contains("codeConversion"), "declares codeConversion");
        check(ms.contains("codeDup"), "declares codeDup");
        check(ms.contains("codeLValue"), "declares codeLValue");
        check(ms.contains("codeLoad"), "declares codeLoad");
        check(ms.contains("codeStore"), "declares codeStore");
        check(ms.contains("codeValue"), "declares codeValue");
        check(ms.contains("copyInline"), "declares copyInline");
        check(ms.contains("costInline"), "declares costInline");
        check(ms.contains("ensureString"), "declares ensureString");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("equalsDefault"), "declares equalsDefault");
        check(ms.contains("eval"), "declares eval");
        check(ms.contains("firstConstructor"), "declares firstConstructor");
        check(ms.contains("fitsType"), "declares fitsType");
        check(ms.contains("getAssigner"), "declares getAssigner");
        check(ms.contains("getImplementation"), "declares getImplementation");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getUpdater"), "declares getUpdater");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("inline"), "declares inline");
        check(ms.contains("inlineLHS"), "declares inlineLHS");
        check(ms.contains("inlineValue"), "declares inlineValue");
        check(ms.contains("inlineValueSB"), "declares inlineValueSB");
        check(ms.contains("isConstant"), "declares isConstant");
        check(ms.contains("isNonNull"), "declares isNonNull");
        check(ms.contains("isNull"), "declares isNull");
        check(ms.contains("order"), "declares order");
        check(ms.contains("precedence"), "declares precedence");
        check(ms.contains("print"), "declares print");
        check(ms.contains("simplify"), "declares simplify");
        check(ms.contains("toType"), "declares toType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "int", "long", "sun.tools.java.Type"), "declares ctor(int,long,sun.tools.java.Type)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
