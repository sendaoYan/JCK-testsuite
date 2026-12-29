/*
 * @test
 * @summary sun.security.ec.ECOperations conformance: hierarchy and declared members via reflection.
 * @run main ECOperationsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ECOperationsTest {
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
        Class<?> c = load("sun.security.ec.ECOperations");
        check(c.getName().equals("sun.security.ec.ECOperations"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allZero"), "declares allZero");
        check(ms.contains("double4"), "declares double4");
        check(ms.contains("forParameters"), "declares forParameters");
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("getNeutral"), "declares getNeutral");
        check(ms.contains("getOrderField"), "declares getOrderField");
        check(ms.contains("isNeutral"), "declares isNeutral");
        check(ms.contains("lookup4"), "declares lookup4");
        check(ms.contains("multiply"), "declares multiply");
        check(ms.contains("seedToScalar"), "declares seedToScalar");
        check(ms.contains("setDouble"), "declares setDouble");
        check(ms.contains("setSum"), "declares setSum");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("b"), "declares field b");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("four"), "declares field four");
        check(fs.contains("neutral"), "declares field neutral");
        check(fs.contains("one"), "declares field one");
        check(fs.contains("orderField"), "declares field orderField");
        check(fs.contains("orderFields"), "declares field orderFields");
        check(fs.contains("three"), "declares field three");
        check(fs.contains("two"), "declares field two");
        check(hasCtor(c, "sun.security.util.math.IntegerModuloP", "sun.security.util.math.IntegerFieldModuloP"), "declares ctor(sun.security.util.math.IntegerModuloP,sun.security.util.math.IntegerFieldModuloP)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
