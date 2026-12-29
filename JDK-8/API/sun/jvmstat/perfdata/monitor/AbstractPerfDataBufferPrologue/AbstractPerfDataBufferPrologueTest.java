/*
 * @test
 * @summary sun.jvmstat.perfdata.monitor.AbstractPerfDataBufferPrologue conformance: hierarchy and declared members via reflection.
 * @run main AbstractPerfDataBufferPrologueTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractPerfDataBufferPrologueTest {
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
        Class<?> c = load("sun.jvmstat.perfdata.monitor.AbstractPerfDataBufferPrologue");
        check(c.getName().equals("sun.jvmstat.perfdata.monitor.AbstractPerfDataBufferPrologue"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getByteOrder"), "declares getByteOrder");
        check(ms.contains("getMagic"), "declares getMagic");
        check(ms.contains("getMajorVersion"), "declares getMajorVersion");
        check(ms.contains("getMinorVersion"), "declares getMinorVersion");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("isAccessible"), "declares isAccessible");
        check(ms.contains("majorVersionBuffer"), "declares majorVersionBuffer");
        check(ms.contains("minorVersionBuffer"), "declares minorVersionBuffer");
        check(ms.contains("supportsAccessible"), "declares supportsAccessible");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PERFDATA_BIG_ENDIAN"), "declares field PERFDATA_BIG_ENDIAN");
        check(fs.contains("PERFDATA_LITTLE_ENDIAN"), "declares field PERFDATA_LITTLE_ENDIAN");
        check(fs.contains("PERFDATA_MAGIC"), "declares field PERFDATA_MAGIC");
        check(fs.contains("PERFDATA_MAJOR_NAME"), "declares field PERFDATA_MAJOR_NAME");
        check(fs.contains("PERFDATA_MINOR_NAME"), "declares field PERFDATA_MINOR_NAME");
        check(fs.contains("PERFDATA_PROLOG_BYTEORDER_OFFSET"), "declares field PERFDATA_PROLOG_BYTEORDER_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_BYTEORDER_SIZE"), "declares field PERFDATA_PROLOG_BYTEORDER_SIZE");
        check(fs.contains("PERFDATA_PROLOG_MAGIC_OFFSET"), "declares field PERFDATA_PROLOG_MAGIC_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_MAJOR_OFFSET"), "declares field PERFDATA_PROLOG_MAJOR_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_MAJOR_SIZE"), "declares field PERFDATA_PROLOG_MAJOR_SIZE");
        check(fs.contains("PERFDATA_PROLOG_MINOR_OFFSET"), "declares field PERFDATA_PROLOG_MINOR_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_MINOR_SIZE"), "declares field PERFDATA_PROLOG_MINOR_SIZE");
        check(fs.contains("PERFDATA_PROLOG_OFFSET"), "declares field PERFDATA_PROLOG_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_RESERVEDB1_OFFSET"), "declares field PERFDATA_PROLOG_RESERVEDB1_OFFSET");
        check(fs.contains("PERFDATA_PROLOG_RESERVEDB1_SIZE"), "declares field PERFDATA_PROLOG_RESERVEDB1_SIZE");
        check(fs.contains("PERFDATA_PROLOG_SIZE"), "declares field PERFDATA_PROLOG_SIZE");
        check(fs.contains("byteBuffer"), "declares field byteBuffer");
        check(hasCtor(c, "java.nio.ByteBuffer"), "declares ctor(java.nio.ByteBuffer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
