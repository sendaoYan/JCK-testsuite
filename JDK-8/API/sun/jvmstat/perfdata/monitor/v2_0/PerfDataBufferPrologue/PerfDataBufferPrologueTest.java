/*
 * @test
 * @summary sun.jvmstat.perfdata.monitor.v2_0.PerfDataBufferPrologue conformance: hierarchy and declared members via reflection.
 * @run main PerfDataBufferPrologueTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PerfDataBufferPrologueTest {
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
        Class<?> c = load("sun.jvmstat.perfdata.monitor.v2_0.PerfDataBufferPrologue");
        check(c.getName().equals("sun.jvmstat.perfdata.monitor.v2_0.PerfDataBufferPrologue"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvmstat.perfdata.monitor.AbstractPerfDataBufferPrologue"), "superclass sun.jvmstat.perfdata.monitor.AbstractPerfDataBufferPrologue");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getBufferSize"), "declares getBufferSize");
        check(ms.contains("getEntryOffset"), "declares getEntryOffset");
        check(ms.contains("getModificationTimeStamp"), "declares getModificationTimeStamp");
        check(ms.contains("getNumEntries"), "declares getNumEntries");
        check(ms.contains("getOverflow"), "declares getOverflow");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getUsed"), "declares getUsed");
        check(ms.contains("isAccessible"), "declares isAccessible");
        check(ms.contains("modificationTimeStampBuffer"), "declares modificationTimeStampBuffer");
        check(ms.contains("numEntriesBuffer"), "declares numEntriesBuffer");
        check(ms.contains("overflowBuffer"), "declares overflowBuffer");
        check(ms.contains("sizeBuffer"), "declares sizeBuffer");
        check(ms.contains("supportsAccessible"), "declares supportsAccessible");
        check(ms.contains("usedBuffer"), "declares usedBuffer");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PERFDATA_BUFFER_SIZE_NAME"), "declares field PERFDATA_BUFFER_SIZE_NAME");
        check(fs.contains("PERFDATA_BUFFER_USED_NAME"), "declares field PERFDATA_BUFFER_USED_NAME");
        check(fs.contains("PERFDATA_MODTIMESTAMP_NAME"), "declares field PERFDATA_MODTIMESTAMP_NAME");
        check(fs.contains("PERFDATA_NUMENTRIES_NAME"), "declares field PERFDATA_NUMENTRIES_NAME");
        check(fs.contains("PERFDATA_OVERFLOW_NAME"), "declares field PERFDATA_OVERFLOW_NAME");
        check(fs.contains("PERFDATA_PROLOG_ACCESSIBLE_OFFSET"), "declares field PERFDATA_PROLOG_ACCESSIBLE_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_ACCESSIBLE_SIZE"), "declares field PERFDATA_PROLOG_ACCESSIBLE_SIZE");
        check(fs.contains("PERFDATA_PROLOG_ENTRYOFFSET_OFFSET"), "declares field PERFDATA_PROLOG_ENTRYOFFSET_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_ENTRYOFFSET_SIZE"), "declares field PERFDATA_PROLOG_ENTRYOFFSET_SIZE");
        check(fs.contains("PERFDATA_PROLOG_MODTIMESTAMP_OFFSET"), "declares field PERFDATA_PROLOG_MODTIMESTAMP_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_MODTIMESTAMP_SIZE"), "declares field PERFDATA_PROLOG_MODTIMESTAMP_SIZE");
        check(fs.contains("PERFDATA_PROLOG_NUMENTRIES_OFFSET"), "declares field PERFDATA_PROLOG_NUMENTRIES_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_NUMENTRIES_SIZE"), "declares field PERFDATA_PROLOG_NUMENTRIES_SIZE");
        check(fs.contains("PERFDATA_PROLOG_OVERFLOW_OFFSET"), "declares field PERFDATA_PROLOG_OVERFLOW_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_OVERFLOW_SIZE"), "declares field PERFDATA_PROLOG_OVERFLOW_SIZE");
        check(fs.contains("PERFDATA_PROLOG_SIZE"), "declares field PERFDATA_PROLOG_SIZE");
        check(fs.contains("PERFDATA_PROLOG_USED_OFFSET"), "declares field PERFDATA_PROLOG_USED_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_USED_SIZE"), "declares field PERFDATA_PROLOG_USED_SIZE");
        check(fs.contains("SUPPORTED_MAJOR_VERSION"), "declares field SUPPORTED_MAJOR_VERSION");
        check(fs.contains("SUPPORTED_MINOR_VERSION"), "declares field SUPPORTED_MINOR_VERSION");
        check(hasCtor(c, "java.nio.ByteBuffer"), "declares ctor(java.nio.ByteBuffer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
