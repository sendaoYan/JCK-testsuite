/*
 * @test
 * @summary jdk.nashorn.internal.runtime.WithObject conformance: hierarchy and declared members via reflection.
 * @run main WithObjectTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WithObjectTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.WithObject");
        check(c.getName().equals("jdk.nashorn.internal.runtime.WithObject"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.Scope"), "superclass jdk.nashorn.internal.runtime.Scope");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addBoundProperties"), "declares addBoundProperties");
        check(ms.contains("bindToExpression"), "declares bindToExpression");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("expressionGuard"), "declares expressionGuard");
        check(ms.contains("filterGuardReceiver"), "declares filterGuardReceiver");
        check(ms.contains("filterReceiver"), "declares filterReceiver");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("findProperty"), "declares findProperty");
        check(ms.contains("fixExpressionCallSite"), "declares fixExpressionCallSite");
        check(ms.contains("fixReceiverType"), "declares fixReceiverType");
        check(ms.contains("fixScopeCallSite"), "declares fixScopeCallSite");
        check(ms.contains("getExpression"), "declares getExpression");
        check(ms.contains("getNonWithParent"), "declares getNonWithParent");
        check(ms.contains("getSplitState"), "declares getSplitState");
        check(ms.contains("hasBeenInvalidated"), "declares hasBeenInvalidated");
        check(ms.contains("invokeNoSuchProperty"), "declares invokeNoSuchProperty");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("setSplitState"), "declares setSplitState");
        check(ms.contains("withExpressionGuard"), "declares withExpressionGuard");
        check(ms.contains("withFilterExpression"), "declares withFilterExpression");
        check(ms.contains("withFilterScope"), "declares withFilterScope");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BIND_TO_EXPRESSION_FN"), "declares field BIND_TO_EXPRESSION_FN");
        check(fs.contains("BIND_TO_EXPRESSION_OBJ"), "declares field BIND_TO_EXPRESSION_OBJ");
        check(fs.contains("WITHEXPRESSIONFILTER"), "declares field WITHEXPRESSIONFILTER");
        check(fs.contains("WITHEXPRESSIONGUARD"), "declares field WITHEXPRESSIONGUARD");
        check(fs.contains("WITHSCOPEFILTER"), "declares field WITHSCOPEFILTER");
        check(fs.contains("expression"), "declares field expression");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.ScriptObject"), "declares ctor(jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.ScriptObject)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
