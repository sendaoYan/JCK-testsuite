/*
 * @test
 * @summary sun.jvmstat.perfdata.monitor.protocol.rmi.RemoteMonitoredVm conformance: hierarchy and declared members via reflection.
 * @run main RemoteMonitoredVmTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RemoteMonitoredVmTest {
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
        Class<?> c = load("sun.jvmstat.perfdata.monitor.protocol.rmi.RemoteMonitoredVm");
        check(c.getName().equals("sun.jvmstat.perfdata.monitor.protocol.rmi.RemoteMonitoredVm"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvmstat.perfdata.monitor.AbstractMonitoredVm"), "superclass sun.jvmstat.perfdata.monitor.AbstractMonitoredVm");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addVmListener"), "declares addVmListener");
        check(ms.contains("attach"), "declares attach");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("fireMonitorStatusChangedEvents"), "declares fireMonitorStatusChangedEvents");
        check(ms.contains("fireMonitorsUpdatedEvents"), "declares fireMonitorsUpdatedEvents");
        check(ms.contains("getRemoteVm"), "declares getRemoteVm");
        check(ms.contains("removeVmListener"), "declares removeVmListener");
        check(ms.contains("sample"), "declares sample");
        check(ms.contains("setInterval"), "declares setInterval");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("listeners"), "declares field listeners");
        check(fs.contains("notifierTask"), "declares field notifierTask");
        check(fs.contains("rvm"), "declares field rvm");
        check(fs.contains("samplerTask"), "declares field samplerTask");
        check(fs.contains("timer"), "declares field timer");
        check(fs.contains("updateBuffer"), "declares field updateBuffer");
        check(hasCtor(c, "sun.jvmstat.monitor.remote.RemoteVm", "sun.jvmstat.monitor.VmIdentifier", "java.util.Timer", "int"), "declares ctor(sun.jvmstat.monitor.remote.RemoteVm,sun.jvmstat.monitor.VmIdentifier,java.util.Timer,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
