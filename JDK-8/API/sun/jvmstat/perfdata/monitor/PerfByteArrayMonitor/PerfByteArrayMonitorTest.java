/*
 * @test
 * @summary sun.jvmstat.perfdata.monitor.PerfByteArrayMonitor conformance: hierarchy and declared members via reflection.
 * @run main PerfByteArrayMonitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PerfByteArrayMonitorTest {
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
        Class<?> c = load("sun.jvmstat.perfdata.monitor.PerfByteArrayMonitor");
        check(c.getName().equals("sun.jvmstat.perfdata.monitor.PerfByteArrayMonitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvmstat.monitor.AbstractMonitor"), "superclass sun.jvmstat.monitor.AbstractMonitor");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvmstat.monitor.ByteArrayMonitor"), "implements sun.jvmstat.monitor.ByteArrayMonitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("byteArrayValue"), "declares byteArrayValue");
        check(ms.contains("byteAt"), "declares byteAt");
        check(ms.contains("getMaximumLength"), "declares getMaximumLength");
        check(ms.contains("getValue"), "declares getValue");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bb"), "declares field bb");
        check(hasCtor(c, "java.lang.String", "sun.jvmstat.monitor.Units", "sun.jvmstat.monitor.Variability", "boolean", "java.nio.ByteBuffer", "int"), "declares ctor(java.lang.String,sun.jvmstat.monitor.Units,sun.jvmstat.monitor.Variability,boolean,java.nio.ByteBuffer,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
