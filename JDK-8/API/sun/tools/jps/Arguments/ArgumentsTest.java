/*
 * @test
 * @summary sun.tools.jps.Arguments conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("sun.tools.jps.Arguments");
        check(c.getName().equals("sun.tools.jps.Arguments"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("hostId"), "declares hostId");
        check(ms.contains("hostname"), "declares hostname");
        check(ms.contains("isDebug"), "declares isDebug");
        check(ms.contains("isHelp"), "declares isHelp");
        check(ms.contains("isQuiet"), "declares isQuiet");
        check(ms.contains("printStackTrace"), "declares printStackTrace");
        check(ms.contains("printUsage"), "declares printUsage");
        check(ms.contains("showLongPaths"), "declares showLongPaths");
        check(ms.contains("showMainArgs"), "declares showMainArgs");
        check(ms.contains("showVmArgs"), "declares showVmArgs");
        check(ms.contains("showVmFlags"), "declares showVmFlags");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("help"), "declares field help");
        check(fs.contains("hostId"), "declares field hostId");
        check(fs.contains("hostname"), "declares field hostname");
        check(fs.contains("longPaths"), "declares field longPaths");
        check(fs.contains("mainArgs"), "declares field mainArgs");
        check(fs.contains("printStackTrace"), "declares field printStackTrace");
        check(fs.contains("quiet"), "declares field quiet");
        check(fs.contains("vmArgs"), "declares field vmArgs");
        check(fs.contains("vmFlags"), "declares field vmFlags");
        check(hasCtor(c, "[Ljava.lang.String;"), "declares ctor([Ljava.lang.String;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
