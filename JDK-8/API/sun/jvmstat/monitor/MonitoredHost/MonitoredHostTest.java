/*
 * @test
 * @summary sun.jvmstat.monitor.MonitoredHost conformance: hierarchy and declared members via reflection.
 * @run main MonitoredHostTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MonitoredHostTest {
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
        Class<?> c = load("sun.jvmstat.monitor.MonitoredHost");
        check(c.getName().equals("sun.jvmstat.monitor.MonitoredHost"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("activeVms"), "declares activeVms");
        check(ms.contains("addHostListener"), "declares addHostListener");
        check(ms.contains("clearLastException"), "declares clearLastException");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("getHostIdentifier"), "declares getHostIdentifier");
        check(ms.contains("getInterval"), "declares getInterval");
        check(ms.contains("getLastException"), "declares getLastException");
        check(ms.contains("getMonitoredHost"), "declares getMonitoredHost");
        check(ms.contains("getMonitoredVm"), "declares getMonitoredVm");
        check(ms.contains("isErrored"), "declares isErrored");
        check(ms.contains("removeHostListener"), "declares removeHostListener");
        check(ms.contains("resolveHostId"), "declares resolveHostId");
        check(ms.contains("setInterval"), "declares setInterval");
        check(ms.contains("setLastException"), "declares setLastException");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IMPL_OVERRIDE_PROP_NAME"), "declares field IMPL_OVERRIDE_PROP_NAME");
        check(fs.contains("IMPL_PACKAGE"), "declares field IMPL_PACKAGE");
        check(fs.contains("IMPL_PKG_PROP_NAME"), "declares field IMPL_PKG_PROP_NAME");
        check(fs.contains("LOCAL_PROTOCOL"), "declares field LOCAL_PROTOCOL");
        check(fs.contains("LOCAL_PROTOCOL_PROP_NAME"), "declares field LOCAL_PROTOCOL_PROP_NAME");
        check(fs.contains("MONITORED_HOST_CLASS"), "declares field MONITORED_HOST_CLASS");
        check(fs.contains("REMOTE_PROTOCOL"), "declares field REMOTE_PROTOCOL");
        check(fs.contains("REMOTE_PROTOCOL_PROP_NAME"), "declares field REMOTE_PROTOCOL_PROP_NAME");
        check(fs.contains("hostId"), "declares field hostId");
        check(fs.contains("interval"), "declares field interval");
        check(fs.contains("lastException"), "declares field lastException");
        check(fs.contains("monitoredHosts"), "declares field monitoredHosts");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
