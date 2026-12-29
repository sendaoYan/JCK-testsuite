/*
 * @test
 * @summary com.sun.jdi.request.EventRequest conformance: hierarchy and declared members via reflection.
 * @run main EventRequestTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EventRequestTest {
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
        Class<?> c = load("com.sun.jdi.request.EventRequest");
        check(c.getName().equals("com.sun.jdi.request.EventRequest"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.Mirror"), "implements com.sun.jdi.Mirror");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addCountFilter"), "declares addCountFilter");
        check(ms.contains("disable"), "declares disable");
        check(ms.contains("enable"), "declares enable");
        check(ms.contains("getProperty"), "declares getProperty");
        check(ms.contains("isEnabled"), "declares isEnabled");
        check(ms.contains("putProperty"), "declares putProperty");
        check(ms.contains("setEnabled"), "declares setEnabled");
        check(ms.contains("setSuspendPolicy"), "declares setSuspendPolicy");
        check(ms.contains("suspendPolicy"), "declares suspendPolicy");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("SUSPEND_ALL"), "declares field SUSPEND_ALL");
        check(fs.contains("SUSPEND_EVENT_THREAD"), "declares field SUSPEND_EVENT_THREAD");
        check(fs.contains("SUSPEND_NONE"), "declares field SUSPEND_NONE");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
