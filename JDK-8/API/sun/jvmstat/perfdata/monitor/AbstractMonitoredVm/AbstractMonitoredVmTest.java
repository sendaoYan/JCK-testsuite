/*
 * @test
 * @summary sun.jvmstat.perfdata.monitor.AbstractMonitoredVm conformance: hierarchy and declared members via reflection.
 * @run main AbstractMonitoredVmTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractMonitoredVmTest {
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
        Class<?> c = load("sun.jvmstat.perfdata.monitor.AbstractMonitoredVm");
        check(c.getName().equals("sun.jvmstat.perfdata.monitor.AbstractMonitoredVm"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvmstat.monitor.remote.BufferedMonitoredVm"), "implements sun.jvmstat.monitor.remote.BufferedMonitoredVm");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addVmListener"), "declares addVmListener");
        check(ms.contains("clearLastException"), "declares clearLastException");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("findByName"), "declares findByName");
        check(ms.contains("findByPattern"), "declares findByPattern");
        check(ms.contains("getBytes"), "declares getBytes");
        check(ms.contains("getCapacity"), "declares getCapacity");
        check(ms.contains("getInterval"), "declares getInterval");
        check(ms.contains("getLastException"), "declares getLastException");
        check(ms.contains("getMonitorStatus"), "declares getMonitorStatus");
        check(ms.contains("getVmIdentifier"), "declares getVmIdentifier");
        check(ms.contains("isErrored"), "declares isErrored");
        check(ms.contains("removeVmListener"), "declares removeVmListener");
        check(ms.contains("setInterval"), "declares setInterval");
        check(ms.contains("setLastException"), "declares setLastException");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("interval"), "declares field interval");
        check(fs.contains("pdb"), "declares field pdb");
        check(fs.contains("vmid"), "declares field vmid");
        check(hasCtor(c, "sun.jvmstat.monitor.VmIdentifier", "int"), "declares ctor(sun.jvmstat.monitor.VmIdentifier,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
