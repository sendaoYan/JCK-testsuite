/*
 * @test
 * @summary jdk.nashorn.internal.runtime.logging.DebugLogger conformance: hierarchy and declared members via reflection.
 * @run main DebugLoggerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugLoggerTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.logging.DebugLogger");
        check(c.getName().equals("jdk.nashorn.internal.runtime.logging.DebugLogger"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("config"), "declares config");
        check(ms.contains("createLoggerControlAccCtxt"), "declares createLoggerControlAccCtxt");
        check(ms.contains("fine"), "declares fine");
        check(ms.contains("finer"), "declares finer");
        check(ms.contains("finest"), "declares finest");
        check(ms.contains("getLevel"), "declares getLevel");
        check(ms.contains("getOutputStream"), "declares getOutputStream");
        check(ms.contains("indent"), "declares indent");
        check(ms.contains("info"), "declares info");
        check(ms.contains("instantiateLogger"), "declares instantiateLogger");
        check(ms.contains("isEnabled"), "declares isEnabled");
        check(ms.contains("isLoggable"), "declares isLoggable");
        check(ms.contains("log"), "declares log");
        check(ms.contains("logEvent"), "declares logEvent");
        check(ms.contains("quote"), "declares quote");
        check(ms.contains("severe"), "declares severe");
        check(ms.contains("unindent"), "declares unindent");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DISABLED_LOGGER"), "declares field DISABLED_LOGGER");
        check(fs.contains("INDENT_SPACE"), "declares field INDENT_SPACE");
        check(fs.contains("indent"), "declares field indent");
        check(fs.contains("isEnabled"), "declares field isEnabled");
        check(fs.contains("isQuiet"), "declares field isQuiet");
        check(fs.contains("logger"), "declares field logger");
        check(hasCtor(c, "java.lang.String", "java.util.logging.Level", "boolean"), "declares ctor(java.lang.String,java.util.logging.Level,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
