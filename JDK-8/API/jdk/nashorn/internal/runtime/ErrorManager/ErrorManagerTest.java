/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ErrorManager conformance: hierarchy and declared members via reflection.
 * @run main ErrorManagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ErrorManagerTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ErrorManager");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ErrorManager"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkLimit"), "declares checkLimit");
        check(ms.contains("error"), "declares error");
        check(ms.contains("format"), "declares format");
        check(ms.contains("getLimit"), "declares getLimit");
        check(ms.contains("getNumberOfErrors"), "declares getNumberOfErrors");
        check(ms.contains("getNumberOfWarnings"), "declares getNumberOfWarnings");
        check(ms.contains("hasErrors"), "declares hasErrors");
        check(ms.contains("isWarningsAsErrors"), "declares isWarningsAsErrors");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("setLimit"), "declares setLimit");
        check(ms.contains("setWarningsAsErrors"), "declares setWarningsAsErrors");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("errors"), "declares field errors");
        check(fs.contains("limit"), "declares field limit");
        check(fs.contains("warnings"), "declares field warnings");
        check(fs.contains("warningsAsErrors"), "declares field warningsAsErrors");
        check(fs.contains("writer"), "declares field writer");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.io.PrintWriter"), "declares ctor(java.io.PrintWriter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
