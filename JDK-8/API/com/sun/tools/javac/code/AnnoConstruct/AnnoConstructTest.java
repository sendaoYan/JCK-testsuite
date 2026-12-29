/*
 * @test
 * @summary com.sun.tools.javac.code.AnnoConstruct conformance: hierarchy and declared members via reflection.
 * @run main AnnoConstructTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnnoConstructTest {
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
        Class<?> c = load("com.sun.tools.javac.code.AnnoConstruct");
        check(c.getName().equals("com.sun.tools.javac.code.AnnoConstruct"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.AnnotatedConstruct"), "implements javax.lang.model.AnnotatedConstruct");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAnnotation"), "declares getAnnotation");
        check(ms.contains("getAnnotationMirrors"), "declares getAnnotationMirrors");
        check(ms.contains("getAnnotationsByType"), "declares getAnnotationsByType");
        check(ms.contains("getAttribute"), "declares getAttribute");
        check(ms.contains("getContainer"), "declares getContainer");
        check(ms.contains("getInheritedAnnotations"), "declares getInheritedAnnotations");
        check(ms.contains("initRepeatable"), "declares initRepeatable");
        check(ms.contains("initValueElementMethod"), "declares initValueElementMethod");
        check(ms.contains("unpackAttributes"), "declares unpackAttributes");
        check(ms.contains("unpackContained"), "declares unpackContained");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("REPEATABLE_CLASS"), "declares field REPEATABLE_CLASS");
        check(fs.contains("VALUE_ELEMENT_METHOD"), "declares field VALUE_ELEMENT_METHOD");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
