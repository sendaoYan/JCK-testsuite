/*
 * @test
 * @summary jdk.nashorn.internal.objects.annotations.Attribute conformance: hierarchy and declared members via reflection.
 * @run main AttributeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AttributeTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.annotations.Attribute");
        check(c.getName().equals("jdk.nashorn.internal.objects.annotations.Attribute"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CONSTANT"), "declares field CONSTANT");
        check(fs.contains("DEFAULT_ATTRIBUTES"), "declares field DEFAULT_ATTRIBUTES");
        check(fs.contains("NON_ENUMERABLE_CONSTANT"), "declares field NON_ENUMERABLE_CONSTANT");
        check(fs.contains("NOT_CONFIGURABLE"), "declares field NOT_CONFIGURABLE");
        check(fs.contains("NOT_ENUMERABLE"), "declares field NOT_ENUMERABLE");
        check(fs.contains("NOT_WRITABLE"), "declares field NOT_WRITABLE");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
