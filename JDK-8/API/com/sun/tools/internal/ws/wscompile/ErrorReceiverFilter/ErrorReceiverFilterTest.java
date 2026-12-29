/*
 * @test
 * @summary com.sun.tools.internal.ws.wscompile.ErrorReceiverFilter conformance: hierarchy and declared members via reflection.
 * @run main ErrorReceiverFilterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ErrorReceiverFilterTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wscompile.ErrorReceiverFilter");
        check(c.getName().equals("com.sun.tools.internal.ws.wscompile.ErrorReceiverFilter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wscompile.ErrorReceiver"), "superclass com.sun.tools.internal.ws.wscompile.ErrorReceiver");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("debug"), "declares debug");
        check(ms.contains("error"), "declares error");
        check(ms.contains("fatalError"), "declares fatalError");
        check(ms.contains("hadError"), "declares hadError");
        check(ms.contains("info"), "declares info");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("setErrorReceiver"), "declares setErrorReceiver");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("core"), "declares field core");
        check(fs.contains("hadError"), "declares field hadError");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.internal.xjc.api.ErrorListener"), "declares ctor(com.sun.tools.internal.xjc.api.ErrorListener)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
