/*
 * @test
 * @summary com.sun.tools.javac.processing.JavacMessager conformance: hierarchy and declared members via reflection.
 * @run main JavacMessagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacMessagerTest {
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
        Class<?> c = load("com.sun.tools.javac.processing.JavacMessager");
        check(c.getName().equals("com.sun.tools.javac.processing.JavacMessager"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.annotation.processing.Messager"), "implements javax.annotation.processing.Messager");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("errorCount"), "declares errorCount");
        check(ms.contains("errorRaised"), "declares errorRaised");
        check(ms.contains("newRound"), "declares newRound");
        check(ms.contains("printError"), "declares printError");
        check(ms.contains("printMessage"), "declares printMessage");
        check(ms.contains("printNotice"), "declares printNotice");
        check(ms.contains("printWarning"), "declares printWarning");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("warningCount"), "declares warningCount");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("errorCount"), "declares field errorCount");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("processingEnv"), "declares field processingEnv");
        check(fs.contains("warningCount"), "declares field warningCount");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "com.sun.tools.javac.processing.JavacProcessingEnvironment"), "declares ctor(com.sun.tools.javac.util.Context,com.sun.tools.javac.processing.JavacProcessingEnvironment)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
