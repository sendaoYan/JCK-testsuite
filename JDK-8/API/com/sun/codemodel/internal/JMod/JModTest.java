/*
 * @test
 * @summary com.sun.codemodel.internal.JMod conformance: hierarchy and declared members via reflection.
 * @run main JModTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JModTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JMod");
        check(c.getName().equals("com.sun.codemodel.internal.JMod"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSTRACT"), "declares field ABSTRACT");
        check(fs.contains("FINAL"), "declares field FINAL");
        check(fs.contains("NATIVE"), "declares field NATIVE");
        check(fs.contains("NONE"), "declares field NONE");
        check(fs.contains("PRIVATE"), "declares field PRIVATE");
        check(fs.contains("PROTECTED"), "declares field PROTECTED");
        check(fs.contains("PUBLIC"), "declares field PUBLIC");
        check(fs.contains("STATIC"), "declares field STATIC");
        check(fs.contains("SYNCHRONIZED"), "declares field SYNCHRONIZED");
        check(fs.contains("TRANSIENT"), "declares field TRANSIENT");
        check(fs.contains("VOLATILE"), "declares field VOLATILE");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
