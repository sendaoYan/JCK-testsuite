/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.Arguments conformance: hierarchy and declared members via reflection.
 * @run main ArgumentsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArgumentsTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.Arguments");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.Arguments"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSADDR"), "declares field ABSADDR");
        check(fs.contains("LENGTH"), "declares field LENGTH");
        check(fs.contains("MEMNUM"), "declares field MEMNUM");
        check(fs.contains("NON"), "declares field NON");
        check(fs.contains("OPTION"), "declares field OPTION");
        check(fs.contains("RELADDR"), "declares field RELADDR");
        check(fs.contains("SPECIAL"), "declares field SPECIAL");
        check(fs.contains("STATE_CHECK"), "declares field STATE_CHECK");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
