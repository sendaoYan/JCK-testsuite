/*
 * @test
 * @summary jdk.nashorn.internal.runtime.Undefined conformance: hierarchy and declared members via reflection.
 * @run main UndefinedTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UndefinedTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.Undefined");
        check(c.getName().equals("jdk.nashorn.internal.runtime.Undefined"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.DefaultPropertyAccess"), "superclass jdk.nashorn.internal.runtime.DefaultPropertyAccess");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("findGetIndexMethod"), "declares findGetIndexMethod");
        check(ms.contains("findGetMethod"), "declares findGetMethod");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("findSetIndexMethod"), "declares findSetIndexMethod");
        check(ms.contains("findSetMethod"), "declares findSetMethod");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getEmpty"), "declares getEmpty");
        check(ms.contains("getUndefined"), "declares getUndefined");
        check(ms.contains("has"), "declares has");
        check(ms.contains("hasOwnProperty"), "declares hasOwnProperty");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("lookupTypeError"), "declares lookupTypeError");
        check(ms.contains("set"), "declares set");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EMPTY"), "declares field EMPTY");
        check(fs.contains("GET_METHOD"), "declares field GET_METHOD");
        check(fs.contains("SET_METHOD"), "declares field SET_METHOD");
        check(fs.contains("UNDEFINED"), "declares field UNDEFINED");
        check(fs.contains("UNDEFINED_GUARD"), "declares field UNDEFINED_GUARD");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
