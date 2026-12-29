/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.Characteristics conformance: hierarchy and declared members via reflection.
 * @run main CharacteristicsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CharacteristicsTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.Characteristics");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.Characteristics"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IMAGE_FILE_16BIT_MACHINE"), "declares field IMAGE_FILE_16BIT_MACHINE");
        check(fs.contains("IMAGE_FILE_32BIT_MACHINE"), "declares field IMAGE_FILE_32BIT_MACHINE");
        check(fs.contains("IMAGE_FILE_AGGRESSIVE_WS_TRIM"), "declares field IMAGE_FILE_AGGRESSIVE_WS_TRIM");
        check(fs.contains("IMAGE_FILE_BYTES_REVERSED_HI"), "declares field IMAGE_FILE_BYTES_REVERSED_HI");
        check(fs.contains("IMAGE_FILE_BYTES_REVERSED_LO"), "declares field IMAGE_FILE_BYTES_REVERSED_LO");
        check(fs.contains("IMAGE_FILE_DEBUG_STRIPPED"), "declares field IMAGE_FILE_DEBUG_STRIPPED");
        check(fs.contains("IMAGE_FILE_DLL"), "declares field IMAGE_FILE_DLL");
        check(fs.contains("IMAGE_FILE_EXECUTABLE_IMAGE"), "declares field IMAGE_FILE_EXECUTABLE_IMAGE");
        check(fs.contains("IMAGE_FILE_LARGE_ADDRESS_AWARE"), "declares field IMAGE_FILE_LARGE_ADDRESS_AWARE");
        check(fs.contains("IMAGE_FILE_LINE_NUMS_STRIPPED"), "declares field IMAGE_FILE_LINE_NUMS_STRIPPED");
        check(fs.contains("IMAGE_FILE_LOCAL_SYMS_STRIPPED"), "declares field IMAGE_FILE_LOCAL_SYMS_STRIPPED");
        check(fs.contains("IMAGE_FILE_RELOCS_STRIPPED"), "declares field IMAGE_FILE_RELOCS_STRIPPED");
        check(fs.contains("IMAGE_FILE_REMOVABLE_RUN_FROM_SWAP"), "declares field IMAGE_FILE_REMOVABLE_RUN_FROM_SWAP");
        check(fs.contains("IMAGE_FILE_SYSTEM"), "declares field IMAGE_FILE_SYSTEM");
        check(fs.contains("IMAGE_FILE_UP_SYSTEM_ONLY"), "declares field IMAGE_FILE_UP_SYSTEM_ONLY");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
