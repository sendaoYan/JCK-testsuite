/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.ast.EncloseNode conformance: hierarchy and declared members via reflection.
 * @run main EncloseNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EncloseNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.ast.EncloseNode");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.EncloseNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.StateNode"), "superclass jdk.nashorn.internal.runtime.regexp.joni.ast.StateNode");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.regexp.joni.constants.EncloseType"), "implements jdk.nashorn.internal.runtime.regexp.joni.constants.EncloseType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getChild"), "declares getChild");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isMemory"), "declares isMemory");
        check(ms.contains("isOption"), "declares isOption");
        check(ms.contains("isStopBacktrack"), "declares isStopBacktrack");
        check(ms.contains("setChild"), "declares setChild");
        check(ms.contains("setTarget"), "declares setTarget");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeToString"), "declares typeToString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("callAddr"), "declares field callAddr");
        check(fs.contains("charLength"), "declares field charLength");
        check(fs.contains("maxLength"), "declares field maxLength");
        check(fs.contains("minLength"), "declares field minLength");
        check(fs.contains("optCount"), "declares field optCount");
        check(fs.contains("option"), "declares field option");
        check(fs.contains("regNum"), "declares field regNum");
        check(fs.contains("target"), "declares field target");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "int"), "declares ctor(int)");
        check(hasCtor(c, "int", "int"), "declares ctor(int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
