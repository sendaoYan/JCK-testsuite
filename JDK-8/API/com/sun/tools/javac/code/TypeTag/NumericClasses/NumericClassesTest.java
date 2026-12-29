/*
 * @test
 * @summary com.sun.tools.javac.code.TypeTag.NumericClasses conformance: hierarchy and declared members via reflection.
 * @run main NumericClassesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NumericClassesTest {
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
        Class<?> c = load("com.sun.tools.javac.code.TypeTag$NumericClasses");
        check(c.getName().equals("com.sun.tools.javac.code.TypeTag$NumericClasses"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BYTE_CLASS"), "declares field BYTE_CLASS");
        check(fs.contains("BYTE_SUPERCLASSES"), "declares field BYTE_SUPERCLASSES");
        check(fs.contains("CHAR_CLASS"), "declares field CHAR_CLASS");
        check(fs.contains("CHAR_SUPERCLASSES"), "declares field CHAR_SUPERCLASSES");
        check(fs.contains("DOUBLE_CLASS"), "declares field DOUBLE_CLASS");
        check(fs.contains("FLOAT_CLASS"), "declares field FLOAT_CLASS");
        check(fs.contains("FLOAT_SUPERCLASSES"), "declares field FLOAT_SUPERCLASSES");
        check(fs.contains("INT_CLASS"), "declares field INT_CLASS");
        check(fs.contains("INT_SUPERCLASSES"), "declares field INT_SUPERCLASSES");
        check(fs.contains("LONG_CLASS"), "declares field LONG_CLASS");
        check(fs.contains("LONG_SUPERCLASSES"), "declares field LONG_SUPERCLASSES");
        check(fs.contains("SHORT_CLASS"), "declares field SHORT_CLASS");
        check(fs.contains("SHORT_SUPERCLASSES"), "declares field SHORT_SUPERCLASSES");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
