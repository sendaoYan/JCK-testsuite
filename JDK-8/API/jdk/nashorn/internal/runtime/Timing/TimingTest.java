/*
 * @test
 * @summary jdk.nashorn.internal.runtime.Timing conformance: hierarchy and declared members via reflection.
 * @run main TimingTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TimingTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.Timing");
        check(c.getName().equals("jdk.nashorn.internal.runtime.Timing"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.logging.Loggable"), "implements jdk.nashorn.internal.runtime.logging.Loggable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accumulateTime"), "declares accumulateTime");
        check(ms.contains("ensureInitialized"), "declares ensureInitialized");
        check(ms.contains("getLogInfo"), "declares getLogInfo");
        check(ms.contains("getLogInfoLines"), "declares getLogInfoLines");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("getLoggerName"), "declares getLoggerName");
        check(ms.contains("initLogger"), "declares initLogger");
        check(ms.contains("isEnabled"), "declares isEnabled");
        check(ms.contains("toMillisPrint"), "declares toMillisPrint");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("LOGGER_NAME"), "declares field LOGGER_NAME");
        check(fs.contains("isEnabled"), "declares field isEnabled");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("startTime"), "declares field startTime");
        check(fs.contains("timeSupplier"), "declares field timeSupplier");
        check(hasCtor(c, "boolean"), "declares ctor(boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
