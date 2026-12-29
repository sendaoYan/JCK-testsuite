/*
 * @test
 * @summary jdk.nashorn.internal.ir.WithNode conformance: hierarchy and declared members via reflection.
 * @run main WithNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WithNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.WithNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.WithNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.LexicalContextStatement"), "superclass jdk.nashorn.internal.ir.LexicalContextStatement");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getBody"), "declares getBody");
        check(ms.contains("getExpression"), "declares getExpression");
        check(ms.contains("isTerminal"), "declares isTerminal");
        check(ms.contains("setBody"), "declares setBody");
        check(ms.contains("setExpression"), "declares setExpression");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("body"), "declares field body");
        check(fs.contains("expression"), "declares field expression");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "int", "long", "int"), "declares ctor(int,long,int)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.WithNode", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.Block"), "declares ctor(jdk.nashorn.internal.ir.WithNode,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.Block)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
