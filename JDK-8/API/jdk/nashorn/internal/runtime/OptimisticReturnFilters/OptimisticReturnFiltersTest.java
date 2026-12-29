/*
 * @test
 * @summary jdk.nashorn.internal.runtime.OptimisticReturnFilters conformance: hierarchy and declared members via reflection.
 * @run main OptimisticReturnFiltersTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptimisticReturnFiltersTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.OptimisticReturnFilters");
        check(c.getName().equals("jdk.nashorn.internal.runtime.OptimisticReturnFilters"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("ensureInt"), "declares ensureInt");
        check(ms.contains("ensureNumber"), "declares ensureNumber");
        check(ms.contains("filterOptimisticReturnValue"), "declares filterOptimisticReturnValue");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("getOptimisticTypeGuard"), "declares getOptimisticTypeGuard");
        check(ms.contains("getProvableTypeIndex"), "declares getProvableTypeIndex");
        check(ms.contains("isPrimitiveNumberWrapper"), "declares isPrimitiveNumberWrapper");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BOOLEAN_TYPE_INDEX"), "declares field BOOLEAN_TYPE_INDEX");
        check(fs.contains("CHAR_TYPE_INDEX"), "declares field CHAR_TYPE_INDEX");
        check(fs.contains("ENSURE_INT"), "declares field ENSURE_INT");
        check(fs.contains("ENSURE_NUMBER"), "declares field ENSURE_NUMBER");
        check(fs.contains("FLOAT_TYPE_INDEX"), "declares field FLOAT_TYPE_INDEX");
        check(fs.contains("LONG_TYPE_INDEX"), "declares field LONG_TYPE_INDEX");
        check(fs.contains("VOID_TYPE_INDEX"), "declares field VOID_TYPE_INDEX");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
