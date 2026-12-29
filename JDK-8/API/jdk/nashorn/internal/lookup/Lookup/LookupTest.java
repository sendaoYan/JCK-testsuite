/*
 * @test
 * @summary jdk.nashorn.internal.lookup.Lookup conformance: hierarchy and declared members via reflection.
 * @run main LookupTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LookupTest {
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
        Class<?> c = load("jdk.nashorn.internal.lookup.Lookup");
        check(c.getName().equals("jdk.nashorn.internal.lookup.Lookup"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("emptyGetter"), "declares emptyGetter");
        check(ms.contains("emptySetter"), "declares emptySetter");
        check(ms.contains("filterArgumentType"), "declares filterArgumentType");
        check(ms.contains("filterReturnType"), "declares filterReturnType");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("typeErrorThrowerGetter"), "declares typeErrorThrowerGetter");
        check(ms.contains("typeErrorThrowerSetter"), "declares typeErrorThrowerSetter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EMPTY_GETTER"), "declares field EMPTY_GETTER");
        check(fs.contains("EMPTY_SETTER"), "declares field EMPTY_SETTER");
        check(fs.contains("GET_OBJECT_TYPE"), "declares field GET_OBJECT_TYPE");
        check(fs.contains("GET_PRIMITIVE_TYPE"), "declares field GET_PRIMITIVE_TYPE");
        check(fs.contains("MH"), "declares field MH");
        check(fs.contains("SET_OBJECT_TYPE"), "declares field SET_OBJECT_TYPE");
        check(fs.contains("SET_PRIMITIVE_TYPE"), "declares field SET_PRIMITIVE_TYPE");
        check(fs.contains("TYPE_ERROR_THROWER_GETTER"), "declares field TYPE_ERROR_THROWER_GETTER");
        check(fs.contains("TYPE_ERROR_THROWER_SETTER"), "declares field TYPE_ERROR_THROWER_SETTER");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
