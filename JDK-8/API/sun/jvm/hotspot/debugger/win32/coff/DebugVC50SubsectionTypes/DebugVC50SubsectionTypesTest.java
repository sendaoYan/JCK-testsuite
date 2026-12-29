/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50SubsectionTypes conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50SubsectionTypesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50SubsectionTypesTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SubsectionTypes");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SubsectionTypes"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("SST_ALIGN_SYM"), "declares field SST_ALIGN_SYM");
        check(fs.contains("SST_FILE_INDEX"), "declares field SST_FILE_INDEX");
        check(fs.contains("SST_GLOBAL_PUB"), "declares field SST_GLOBAL_PUB");
        check(fs.contains("SST_GLOBAL_SYM"), "declares field SST_GLOBAL_SYM");
        check(fs.contains("SST_GLOBAL_TYPES"), "declares field SST_GLOBAL_TYPES");
        check(fs.contains("SST_LIBRARIES"), "declares field SST_LIBRARIES");
        check(fs.contains("SST_MODULE"), "declares field SST_MODULE");
        check(fs.contains("SST_MPC"), "declares field SST_MPC");
        check(fs.contains("SST_OFFSET_MAP_16"), "declares field SST_OFFSET_MAP_16");
        check(fs.contains("SST_OFFSET_MAP_32"), "declares field SST_OFFSET_MAP_32");
        check(fs.contains("SST_PRE_COMP"), "declares field SST_PRE_COMP");
        check(fs.contains("SST_PUBLIC"), "declares field SST_PUBLIC");
        check(fs.contains("SST_PUBLIC_SYM"), "declares field SST_PUBLIC_SYM");
        check(fs.contains("SST_SEG_MAP"), "declares field SST_SEG_MAP");
        check(fs.contains("SST_SEG_NAME"), "declares field SST_SEG_NAME");
        check(fs.contains("SST_SRC_LN_SEG"), "declares field SST_SRC_LN_SEG");
        check(fs.contains("SST_SRC_MODULE"), "declares field SST_SRC_MODULE");
        check(fs.contains("SST_STATIC_SYM"), "declares field SST_STATIC_SYM");
        check(fs.contains("SST_SYMBOLS"), "declares field SST_SYMBOLS");
        check(fs.contains("SST_TYPES"), "declares field SST_TYPES");
        check(fs.contains("SST_UNUSED"), "declares field SST_UNUSED");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
