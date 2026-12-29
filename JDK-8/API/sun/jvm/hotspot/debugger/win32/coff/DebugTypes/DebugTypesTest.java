/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugTypes conformance: hierarchy and declared members via reflection.
 * @run main DebugTypesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugTypesTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugTypes");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugTypes"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IMAGE_DEBUG_TYPE_BORLAND"), "declares field IMAGE_DEBUG_TYPE_BORLAND");
        check(fs.contains("IMAGE_DEBUG_TYPE_CODEVIEW"), "declares field IMAGE_DEBUG_TYPE_CODEVIEW");
        check(fs.contains("IMAGE_DEBUG_TYPE_COFF"), "declares field IMAGE_DEBUG_TYPE_COFF");
        check(fs.contains("IMAGE_DEBUG_TYPE_EXCEPTION"), "declares field IMAGE_DEBUG_TYPE_EXCEPTION");
        check(fs.contains("IMAGE_DEBUG_TYPE_FIXUP"), "declares field IMAGE_DEBUG_TYPE_FIXUP");
        check(fs.contains("IMAGE_DEBUG_TYPE_FPO"), "declares field IMAGE_DEBUG_TYPE_FPO");
        check(fs.contains("IMAGE_DEBUG_TYPE_MISC"), "declares field IMAGE_DEBUG_TYPE_MISC");
        check(fs.contains("IMAGE_DEBUG_TYPE_OMAP_FROM_SRC"), "declares field IMAGE_DEBUG_TYPE_OMAP_FROM_SRC");
        check(fs.contains("IMAGE_DEBUG_TYPE_OMAP_TO_SRC"), "declares field IMAGE_DEBUG_TYPE_OMAP_TO_SRC");
        check(fs.contains("IMAGE_DEBUG_TYPE_UNKNOWN"), "declares field IMAGE_DEBUG_TYPE_UNKNOWN");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
