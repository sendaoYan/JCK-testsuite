/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.ApplyCaseFoldArg conformance: hierarchy and declared members via reflection.
 * @run main ApplyCaseFoldArgTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ApplyCaseFoldArgTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.ApplyCaseFoldArg");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ApplyCaseFoldArg"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("altRoot"), "declares field altRoot");
        check(fs.contains("cc"), "declares field cc");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("tail"), "declares field tail");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.regexp.joni.ScanEnvironment", "jdk.nashorn.internal.runtime.regexp.joni.ast.CClassNode"), "declares ctor(jdk.nashorn.internal.runtime.regexp.joni.ScanEnvironment,jdk.nashorn.internal.runtime.regexp.joni.ast.CClassNode)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
