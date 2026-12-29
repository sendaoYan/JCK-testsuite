/*
 * @test
 * @summary com.sun.codemodel.internal.fmt.JStaticJavaFile conformance: hierarchy and declared members via reflection.
 * @run main JStaticJavaFileTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JStaticJavaFileTest {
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
        Class<?> c = load("com.sun.codemodel.internal.fmt.JStaticJavaFile");
        check(c.getName().equals("com.sun.codemodel.internal.fmt.JStaticJavaFile"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JResourceFile"), "superclass com.sun.codemodel.internal.JResourceFile");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("build"), "declares build");
        check(ms.contains("createLineFilter"), "declares createLineFilter");
        check(ms.contains("getJClass"), "declares getJClass");
        check(ms.contains("isResource"), "declares isResource");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("className"), "declares field className");
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("filter"), "declares field filter");
        check(fs.contains("pkg"), "declares field pkg");
        check(fs.contains("source"), "declares field source");
        check(hasCtor(c, "com.sun.codemodel.internal.JPackage", "java.lang.String", "java.lang.String"), "declares ctor(com.sun.codemodel.internal.JPackage,java.lang.String,java.lang.String)");
        check(hasCtor(c, "com.sun.codemodel.internal.JPackage", "java.lang.String", "java.net.URL", "com.sun.codemodel.internal.fmt.JStaticJavaFile$LineFilter"), "declares ctor(com.sun.codemodel.internal.JPackage,java.lang.String,java.net.URL,com.sun.codemodel.internal.fmt.JStaticJavaFile$LineFilter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
