/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeMath conformance: hierarchy and declared members via reflection.
 * @run main NativeMathTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeMathTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeMath");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeMath"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("abs"), "declares abs");
        check(ms.contains("acos"), "declares acos");
        check(ms.contains("asin"), "declares asin");
        check(ms.contains("atan"), "declares atan");
        check(ms.contains("atan2"), "declares atan2");
        check(ms.contains("ceil"), "declares ceil");
        check(ms.contains("cos"), "declares cos");
        check(ms.contains("exp"), "declares exp");
        check(ms.contains("floor"), "declares floor");
        check(ms.contains("log"), "declares log");
        check(ms.contains("max"), "declares max");
        check(ms.contains("min"), "declares min");
        check(ms.contains("pow"), "declares pow");
        check(ms.contains("random"), "declares random");
        check(ms.contains("round"), "declares round");
        check(ms.contains("sin"), "declares sin");
        check(ms.contains("sqrt"), "declares sqrt");
        check(ms.contains("tan"), "declares tan");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("E"), "declares field E");
        check(fs.contains("LN10"), "declares field LN10");
        check(fs.contains("LN2"), "declares field LN2");
        check(fs.contains("LOG10E"), "declares field LOG10E");
        check(fs.contains("LOG2E"), "declares field LOG2E");
        check(fs.contains("PI"), "declares field PI");
        check(fs.contains("SQRT1_2"), "declares field SQRT1_2");
        check(fs.contains("SQRT2"), "declares field SQRT2");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
