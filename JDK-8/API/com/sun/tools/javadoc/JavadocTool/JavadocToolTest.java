/*
 * @test
 * @summary com.sun.tools.javadoc.JavadocTool conformance: hierarchy and declared members via reflection.
 * @run main JavadocToolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavadocToolTest {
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
        Class<?> c = load("com.sun.tools.javadoc.JavadocTool");
        check(c.getName().equals("com.sun.tools.javadoc.JavadocTool"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.main.JavaCompiler"), "superclass com.sun.tools.javac.main.JavaCompiler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getPackageName"), "declares getPackageName");
        check(ms.contains("getRootDocImpl"), "declares getRootDocImpl");
        check(ms.contains("getSimpleName"), "declares getSimpleName");
        check(ms.contains("isIncluded"), "declares isIncluded");
        check(ms.contains("isValidClassName"), "declares isValidClassName");
        check(ms.contains("isValidJavaClassFile"), "declares isValidJavaClassFile");
        check(ms.contains("isValidJavaSourceFile"), "declares isValidJavaSourceFile");
        check(ms.contains("isValidPackageName"), "declares isValidPackageName");
        check(ms.contains("keepComments"), "declares keepComments");
        check(ms.contains("listClasses"), "declares listClasses");
        check(ms.contains("make0"), "declares make0");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parsePackageClasses"), "declares parsePackageClasses");
        check(ms.contains("searchSubPackage"), "declares searchSubPackage");
        check(ms.contains("searchSubPackages"), "declares searchSubPackages");
        check(ms.contains("surrogatesSupported"), "declares surrogatesSupported");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("docenv"), "declares field docenv");
        check(fs.contains("javadocEnter"), "declares field javadocEnter");
        check(fs.contains("javadocReader"), "declares field javadocReader");
        check(fs.contains("messager"), "declares field messager");
        check(fs.contains("surrogatesSupported"), "declares field surrogatesSupported");
        check(fs.contains("uniquefiles"), "declares field uniquefiles");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
