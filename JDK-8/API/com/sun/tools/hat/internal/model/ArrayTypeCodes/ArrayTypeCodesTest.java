/*
 * @test
 * @summary com.sun.tools.hat.internal.model.ArrayTypeCodes conformance: hierarchy and declared members via reflection.
 * @run main ArrayTypeCodesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArrayTypeCodesTest {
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
        Class<?> c = load("com.sun.tools.hat.internal.model.ArrayTypeCodes");
        check(c.getName().equals("com.sun.tools.hat.internal.model.ArrayTypeCodes"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("T_BOOLEAN"), "declares field T_BOOLEAN");
        check(fs.contains("T_BYTE"), "declares field T_BYTE");
        check(fs.contains("T_CHAR"), "declares field T_CHAR");
        check(fs.contains("T_DOUBLE"), "declares field T_DOUBLE");
        check(fs.contains("T_FLOAT"), "declares field T_FLOAT");
        check(fs.contains("T_INT"), "declares field T_INT");
        check(fs.contains("T_LONG"), "declares field T_LONG");
        check(fs.contains("T_SHORT"), "declares field T_SHORT");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
