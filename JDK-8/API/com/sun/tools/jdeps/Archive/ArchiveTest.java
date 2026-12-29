/*
 * @test
 * @summary com.sun.tools.jdeps.Archive conformance: hierarchy and declared members via reflection.
 * @run main ArchiveTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArchiveTest {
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
        Class<?> c = load("com.sun.tools.jdeps.Archive");
        check(c.getName().equals("com.sun.tools.jdeps.Archive"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClass"), "declares addClass");
        check(ms.contains("getClasses"), "declares getClasses");
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getPathName"), "declares getPathName");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("reader"), "declares reader");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("visitDependences"), "declares visitDependences");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("deps"), "declares field deps");
        check(fs.contains("filename"), "declares field filename");
        check(fs.contains("path"), "declares field path");
        check(fs.contains("reader"), "declares field reader");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.nio.file.Path", "com.sun.tools.jdeps.ClassFileReader"), "declares ctor(java.nio.file.Path,com.sun.tools.jdeps.ClassFileReader)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
