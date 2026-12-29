/*
 * @test
 * @summary sun.jvm.hotspot.CLHSDB conformance: hierarchy and declared members via reflection.
 * @run main CLHSDBTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CLHSDBTest {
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
        Class<?> c = load("sun.jvm.hotspot.CLHSDB");
        check(c.getName().equals("sun.jvm.hotspot.CLHSDB"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attachDebugger"), "declares attachDebugger");
        check(ms.contains("connect"), "declares connect");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("detachDebugger"), "declares detachDebugger");
        check(ms.contains("doUsage"), "declares doUsage");
        check(ms.contains("formatMessage"), "declares formatMessage");
        check(ms.contains("main"), "declares main");
        check(ms.contains("run"), "declares run");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("agent"), "declares field agent");
        check(fs.contains("attached"), "declares field attached");
        check(fs.contains("coreFilename"), "declares field coreFilename");
        check(fs.contains("execPath"), "declares field execPath");
        check(fs.contains("jvmDebugger"), "declares field jvmDebugger");
        check(fs.contains("pid"), "declares field pid");
        check(fs.contains("pidText"), "declares field pidText");
        check(hasCtor(c, "[Ljava.lang.String;"), "declares ctor([Ljava.lang.String;)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.JVMDebugger"), "declares ctor(sun.jvm.hotspot.debugger.JVMDebugger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
