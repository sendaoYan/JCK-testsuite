/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50SegDescEnums conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50SegDescEnumsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50SegDescEnumsTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SegDescEnums");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SegDescEnums"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("SEGMAP_32BIT_MASK"), "declares field SEGMAP_32BIT_MASK");
        check(fs.contains("SEGMAP_ABS_MASK"), "declares field SEGMAP_ABS_MASK");
        check(fs.contains("SEGMAP_EXECUTABLE_MASK"), "declares field SEGMAP_EXECUTABLE_MASK");
        check(fs.contains("SEGMAP_GROUP_MASK"), "declares field SEGMAP_GROUP_MASK");
        check(fs.contains("SEGMAP_READABLE_MASK"), "declares field SEGMAP_READABLE_MASK");
        check(fs.contains("SEGMAP_SEL_MASK"), "declares field SEGMAP_SEL_MASK");
        check(fs.contains("SEGMAP_WRITABLE_MASK"), "declares field SEGMAP_WRITABLE_MASK");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
