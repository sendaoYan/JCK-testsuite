/*
 * @test
 * @summary com.sun.tools.javac.api.BasicJavacTask conformance: hierarchy and declared members via reflection.
 * @run main BasicJavacTaskTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicJavacTaskTest {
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
        Class<?> c = load("com.sun.tools.javac.api.BasicJavacTask");
        check(c.getName().equals("com.sun.tools.javac.api.BasicJavacTask"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.source.util.JavacTask"), "superclass com.sun.source.util.JavacTask");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addTaskListener"), "declares addTaskListener");
        check(ms.contains("analyze"), "declares analyze");
        check(ms.contains("call"), "declares call");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("getElements"), "declares getElements");
        check(ms.contains("getTaskListeners"), "declares getTaskListeners");
        check(ms.contains("getTypeMirror"), "declares getTypeMirror");
        check(ms.contains("getTypes"), "declares getTypes");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("removeTaskListener"), "declares removeTaskListener");
        check(ms.contains("setLocale"), "declares setLocale");
        check(ms.contains("setProcessors"), "declares setProcessors");
        check(ms.contains("setTaskListener"), "declares setTaskListener");
        check(ms.contains("updateContext"), "declares updateContext");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("context"), "declares field context");
        check(fs.contains("taskListener"), "declares field taskListener");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "boolean"), "declares ctor(com.sun.tools.javac.util.Context,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
