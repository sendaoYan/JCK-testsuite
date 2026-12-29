/*
 * @test
 * @summary com.sun.tools.javadoc.api.JavadocTaskImpl conformance: hierarchy and declared members via reflection.
 * @run main JavadocTaskImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavadocTaskImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.api.JavadocTaskImpl");
        check(c.getName().equals("com.sun.tools.javadoc.api.JavadocTaskImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.tools.DocumentationTool$DocumentationTask"), "implements javax.tools.DocumentationTool$DocumentationTask");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("call"), "declares call");
        check(ms.contains("initContext"), "declares initContext");
        check(ms.contains("nullCheck"), "declares nullCheck");
        check(ms.contains("setLocale"), "declares setLocale");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("context"), "declares field context");
        check(fs.contains("docletClass"), "declares field docletClass");
        check(fs.contains("fileObjects"), "declares field fileObjects");
        check(fs.contains("locale"), "declares field locale");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("used"), "declares field used");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "java.lang.Class", "java.lang.Iterable", "java.lang.Iterable"), "declares ctor(com.sun.tools.javac.util.Context,java.lang.Class,java.lang.Iterable,java.lang.Iterable)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
