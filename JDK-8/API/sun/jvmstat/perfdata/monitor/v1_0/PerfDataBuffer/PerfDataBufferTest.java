/*
 * @test
 * @summary sun.jvmstat.perfdata.monitor.v1_0.PerfDataBuffer conformance: hierarchy and declared members via reflection.
 * @run main PerfDataBufferTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PerfDataBufferTest {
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
        Class<?> c = load("sun.jvmstat.perfdata.monitor.v1_0.PerfDataBuffer");
        check(c.getName().equals("sun.jvmstat.perfdata.monitor.v1_0.PerfDataBuffer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvmstat.perfdata.monitor.PerfDataBufferImpl"), "superclass sun.jvmstat.perfdata.monitor.PerfDataBufferImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("buildMonitorMap"), "declares buildMonitorMap");
        check(ms.contains("buildPseudoMonitors"), "declares buildPseudoMonitors");
        check(ms.contains("dumpAll"), "declares dumpAll");
        check(ms.contains("getMonitorStatus"), "declares getMonitorStatus");
        check(ms.contains("getNewMonitors"), "declares getNewMonitors");
        check(ms.contains("getNextMonitorEntry"), "declares getNextMonitorEntry");
        check(ms.contains("kludge"), "declares kludge");
        check(ms.contains("kludgeMantis"), "declares kludgeMantis");
        check(ms.contains("log"), "declares log");
        check(ms.contains("lognl"), "declares lognl");
        check(ms.contains("pollFor"), "declares pollFor");
        check(ms.contains("synchWithTarget"), "declares synchWithTarget");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("EMPTY_LIST"), "declares field EMPTY_LIST");
        check(fs.contains("PERFDATA_DATAATTR_OFFSET"), "declares field PERFDATA_DATAATTR_OFFSET");
        check(fs.contains("PERFDATA_DATAATTR_SIZE"), "declares field PERFDATA_DATAATTR_SIZE");
        check(fs.contains("PERFDATA_DATATYPE_OFFSET"), "declares field PERFDATA_DATATYPE_OFFSET");
        check(fs.contains("PERFDATA_DATATYPE_SIZE"), "declares field PERFDATA_DATATYPE_SIZE");
        check(fs.contains("PERFDATA_DATAUNITS_OFFSET"), "declares field PERFDATA_DATAUNITS_OFFSET");
        check(fs.contains("PERFDATA_DATAUNITS_SIZE"), "declares field PERFDATA_DATAUNITS_SIZE");
        check(fs.contains("PERFDATA_ENTRYLENGTH_OFFSET"), "declares field PERFDATA_ENTRYLENGTH_OFFSET");
        check(fs.contains("PERFDATA_ENTRYLENGTH_SIZE"), "declares field PERFDATA_ENTRYLENGTH_SIZE");
        check(fs.contains("PERFDATA_FLAGS_OFFSET"), "declares field PERFDATA_FLAGS_OFFSET");
        check(fs.contains("PERFDATA_FLAGS_SIZE"), "declares field PERFDATA_FLAGS_SIZE");
        check(fs.contains("PERFDATA_NAMELENGTH_OFFSET"), "declares field PERFDATA_NAMELENGTH_OFFSET");
        check(fs.contains("PERFDATA_NAMELENGTH_SIZE"), "declares field PERFDATA_NAMELENGTH_SIZE");
        check(fs.contains("PERFDATA_NAME_OFFSET"), "declares field PERFDATA_NAME_OFFSET");
        check(fs.contains("PERFDATA_VECTORLENGTH_OFFSET"), "declares field PERFDATA_VECTORLENGTH_OFFSET");
        check(fs.contains("PERFDATA_VECTORLENGTH_SIZE"), "declares field PERFDATA_VECTORLENGTH_SIZE");
        check(fs.contains("insertedMonitors"), "declares field insertedMonitors");
        check(fs.contains("lastModificationTime"), "declares field lastModificationTime");
        check(fs.contains("lastUsed"), "declares field lastUsed");
        check(fs.contains("nextEntry"), "declares field nextEntry");
        check(fs.contains("overflow"), "declares field overflow");
        check(fs.contains("perfDataItem"), "declares field perfDataItem");
        check(fs.contains("pollForEntry"), "declares field pollForEntry");
        check(fs.contains("prologue"), "declares field prologue");
        check(fs.contains("syncWaitMs"), "declares field syncWaitMs");
        check(hasCtor(c, "java.nio.ByteBuffer", "int"), "declares ctor(java.nio.ByteBuffer,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
