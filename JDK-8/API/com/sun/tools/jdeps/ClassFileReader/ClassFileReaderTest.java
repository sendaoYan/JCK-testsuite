/*
 * @test
 * @summary com.sun.tools.jdeps.ClassFileReader conformance: hierarchy and declared members via reflection.
 * @run main ClassFileReaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassFileReaderTest {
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
        Class<?> c = load("com.sun.tools.jdeps.ClassFileReader");
        check(c.getName().equals("com.sun.tools.jdeps.ClassFileReader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getClassFile"), "declares getClassFile");
        check(ms.contains("getClassFiles"), "declares getClassFiles");
        check(ms.contains("getFileName"), "declares getFileName");
        check(ms.contains("isMultiReleaseJar"), "declares isMultiReleaseJar");
        check(ms.contains("newInstance"), "declares newInstance");
        check(ms.contains("readClassFile"), "declares readClassFile");
        check(ms.contains("skippedEntries"), "declares skippedEntries");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseFileName"), "declares field baseFileName");
        check(fs.contains("path"), "declares field path");
        check(fs.contains("skippedEntries"), "declares field skippedEntries");
        check(hasCtor(c, "java.nio.file.Path"), "declares ctor(java.nio.file.Path)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
