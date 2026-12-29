/*
 * @test
 * @summary jdk.nashorn.internal.ir.TernaryNode conformance: hierarchy and declared members via reflection.
 * @run main TernaryNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TernaryNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.TernaryNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.TernaryNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Expression"), "superclass jdk.nashorn.internal.ir.Expression");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getFalseExpression"), "declares getFalseExpression");
        check(ms.contains("getTest"), "declares getTest");
        check(ms.contains("getTrueExpression"), "declares getTrueExpression");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("setFalseExpression"), "declares setFalseExpression");
        check(ms.contains("setTest"), "declares setTest");
        check(ms.contains("setTrueExpression"), "declares setTrueExpression");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("falseExpr"), "declares field falseExpr");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("test"), "declares field test");
        check(fs.contains("trueExpr"), "declares field trueExpr");
        check(hasCtor(c, "jdk.nashorn.internal.ir.TernaryNode", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.JoinPredecessorExpression", "jdk.nashorn.internal.ir.JoinPredecessorExpression"), "declares ctor(jdk.nashorn.internal.ir.TernaryNode,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.JoinPredecessorExpression,jdk.nashorn.internal.ir.JoinPredecessorExpression)");
        check(hasCtor(c, "long", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.JoinPredecessorExpression", "jdk.nashorn.internal.ir.JoinPredecessorExpression"), "declares ctor(long,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.JoinPredecessorExpression,jdk.nashorn.internal.ir.JoinPredecessorExpression)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
