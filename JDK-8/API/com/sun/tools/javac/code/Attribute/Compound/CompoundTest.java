/*
 * @test
 * @summary com.sun.tools.javac.code.Attribute.Compound conformance: hierarchy and declared members via reflection.
 * @run main CompoundTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompoundTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Attribute$Compound");
        check(c.getName().equals("com.sun.tools.javac.code.Attribute$Compound"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Attribute"), "superclass com.sun.tools.javac.code.Attribute");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.element.AnnotationMirror"), "implements javax.lang.model.element.AnnotationMirror");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getAnnotationType"), "declares getAnnotationType");
        check(ms.contains("getElemPair"), "declares getElemPair");
        check(ms.contains("getElementValues"), "declares getElementValues");
        check(ms.contains("getPosition"), "declares getPosition");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("isSynthesized"), "declares isSynthesized");
        check(ms.contains("member"), "declares member");
        check(ms.contains("setSynthesized"), "declares setSynthesized");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("synthesized"), "declares field synthesized");
        check(fs.contains("values"), "declares field values");
        check(hasCtor(c, "com.sun.tools.javac.code.Type", "com.sun.tools.javac.util.List"), "declares ctor(com.sun.tools.javac.code.Type,com.sun.tools.javac.util.List)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
