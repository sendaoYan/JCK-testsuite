/*
 * @test
 * @summary jdk.nashorn.internal.codegen.Label conformance: hierarchy and declared members via reflection.
 * @run main LabelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LabelTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.Label");
        check(c.getName().equals("jdk.nashorn.internal.codegen.Label"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getLabel"), "declares getLabel");
        check(ms.contains("getStack"), "declares getStack");
        check(ms.contains("isAfter"), "declares isAfter");
        check(ms.contains("isBreakTarget"), "declares isBreakTarget");
        check(ms.contains("isReachable"), "declares isReachable");
        check(ms.contains("joinFrom"), "declares joinFrom");
        check(ms.contains("joinFromTry"), "declares joinFromTry");
        check(ms.contains("markAsBreakTarget"), "declares markAsBreakTarget");
        check(ms.contains("markAsOptimisticCatchHandler"), "declares markAsOptimisticCatchHandler");
        check(ms.contains("markAsOptimisticContinuationHandlerFor"), "declares markAsOptimisticContinuationHandlerFor");
        check(ms.contains("onCatch"), "declares onCatch");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("breakTarget"), "declares field breakTarget");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("label"), "declares field label");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("nextId"), "declares field nextId");
        check(fs.contains("reachable"), "declares field reachable");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("stack"), "declares field stack");
        check(fs.contains("str"), "declares field str");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "jdk.nashorn.internal.codegen.Label"), "declares ctor(jdk.nashorn.internal.codegen.Label)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
