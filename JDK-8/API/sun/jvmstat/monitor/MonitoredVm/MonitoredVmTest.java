/*
 * @test
 * @summary sun.jvmstat.monitor.MonitoredVm conformance: hierarchy and declared members via reflection.
 * @run main MonitoredVmTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MonitoredVmTest {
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
        Class<?> c = load("sun.jvmstat.monitor.MonitoredVm");
        check(c.getName().equals("sun.jvmstat.monitor.MonitoredVm"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addVmListener"), "declares addVmListener");
        check(ms.contains("clearLastException"), "declares clearLastException");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("findByName"), "declares findByName");
        check(ms.contains("findByPattern"), "declares findByPattern");
        check(ms.contains("getInterval"), "declares getInterval");
        check(ms.contains("getLastException"), "declares getLastException");
        check(ms.contains("getVmIdentifier"), "declares getVmIdentifier");
        check(ms.contains("isErrored"), "declares isErrored");
        check(ms.contains("removeVmListener"), "declares removeVmListener");
        check(ms.contains("setInterval"), "declares setInterval");
        check(ms.contains("setLastException"), "declares setLastException");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
