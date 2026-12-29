/*
 * @test
 * @summary com.sun.codemodel.internal.JAnnotationUse conformance: hierarchy and declared members via reflection.
 * @run main JAnnotationUseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JAnnotationUseTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JAnnotationUse");
        check(c.getName().equals("com.sun.codemodel.internal.JAnnotationUse"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JAnnotationValue"), "superclass com.sun.codemodel.internal.JAnnotationValue");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addValue"), "declares addValue");
        check(ms.contains("annotate"), "declares annotate");
        check(ms.contains("annotationParam"), "declares annotationParam");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getAnnotationClass"), "declares getAnnotationClass");
        check(ms.contains("getAnnotationMembers"), "declares getAnnotationMembers");
        check(ms.contains("isOptimizable"), "declares isOptimizable");
        check(ms.contains("owner"), "declares owner");
        check(ms.contains("param"), "declares param");
        check(ms.contains("paramArray"), "declares paramArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("memberValues"), "declares field memberValues");
        check(hasCtor(c, "com.sun.codemodel.internal.JClass"), "declares ctor(com.sun.codemodel.internal.JClass)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
