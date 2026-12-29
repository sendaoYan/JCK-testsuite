/*
 * @test
 * @summary sun.security.ec.point.ProjectivePoint.Mutable conformance: hierarchy and declared members via reflection.
 * @run main MutableTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MutableTest {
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
        Class<?> c = load("sun.security.ec.point.ProjectivePoint$Mutable");
        check(c.getName().equals("sun.security.ec.point.ProjectivePoint$Mutable"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.security.ec.point.ProjectivePoint"), "superclass sun.security.ec.point.ProjectivePoint");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.security.ec.point.MutablePoint"), "implements sun.security.ec.point.MutablePoint");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("conditionalSet"), "declares conditionalSet");
        check(ms.contains("setValue"), "declares setValue");
        check(hasCtor(c, "sun.security.util.math.IntegerFieldModuloP"), "declares ctor(sun.security.util.math.IntegerFieldModuloP)");
        check(hasCtor(c, "sun.security.util.math.MutableIntegerModuloP", "sun.security.util.math.MutableIntegerModuloP", "sun.security.util.math.MutableIntegerModuloP"), "declares ctor(sun.security.util.math.MutableIntegerModuloP,sun.security.util.math.MutableIntegerModuloP,sun.security.util.math.MutableIntegerModuloP)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
