/*
 * @test
 * @summary com.sun.tools.internal.xjc.outline.ClassOutline conformance: hierarchy and declared members via reflection.
 * @run main ClassOutlineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassOutlineTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.outline.ClassOutline");
        check(c.getName().equals("com.sun.tools.internal.xjc.outline.ClassOutline"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_package"), "declares _package");
        check(ms.contains("getDeclaredFields"), "declares getDeclaredFields");
        check(ms.contains("getSuperClass"), "declares getSuperClass");
        check(ms.contains("parent"), "declares parent");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("implClass"), "declares field implClass");
        check(fs.contains("implRef"), "declares field implRef");
        check(fs.contains("ref"), "declares field ref");
        check(fs.contains("target"), "declares field target");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.CClassInfo", "com.sun.codemodel.internal.JDefinedClass", "com.sun.codemodel.internal.JClass", "com.sun.codemodel.internal.JDefinedClass"), "declares ctor(com.sun.tools.internal.xjc.model.CClassInfo,com.sun.codemodel.internal.JDefinedClass,com.sun.codemodel.internal.JClass,com.sun.codemodel.internal.JDefinedClass)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
