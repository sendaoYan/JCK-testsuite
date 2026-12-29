/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.gbind.Element conformance: hierarchy and declared members via reflection.
 * @run main ElementTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ElementTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.gbind.Element");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.gbind.Element"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.gbind.Expression"), "superclass com.sun.tools.internal.xjc.reader.gbind.Expression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.reader.gbind.ElementSet"), "implements com.sun.tools.internal.xjc.reader.gbind.ElementSet");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addNext"), "declares addNext");
        check(ms.contains("assignDfsPostOrder"), "declares assignDfsPostOrder");
        check(ms.contains("belongsToSCC"), "declares belongsToSCC");
        check(ms.contains("buildDAG"), "declares buildDAG");
        check(ms.contains("buildStronglyConnectedComponents"), "declares buildStronglyConnectedComponents");
        check(ms.contains("checkCutSet"), "declares checkCutSet");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("formConnectedComponent"), "declares formConnectedComponent");
        check(ms.contains("hasSelfLoop"), "declares hasSelfLoop");
        check(ms.contains("isNullable"), "declares isNullable");
        check(ms.contains("isSink"), "declares isSink");
        check(ms.contains("isSource"), "declares isSource");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("lastSet"), "declares lastSet");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("backEdges"), "declares field backEdges");
        check(fs.contains("cc"), "declares field cc");
        check(fs.contains("foreEdges"), "declares field foreEdges");
        check(fs.contains("prevPostOrder"), "declares field prevPostOrder");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
