/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.MachineTypes conformance: hierarchy and declared members via reflection.
 * @run main MachineTypesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MachineTypesTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.MachineTypes");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.MachineTypes"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IMAGE_FILE_MACHINE_ALPHA"), "declares field IMAGE_FILE_MACHINE_ALPHA");
        check(fs.contains("IMAGE_FILE_MACHINE_ALPHA64"), "declares field IMAGE_FILE_MACHINE_ALPHA64");
        check(fs.contains("IMAGE_FILE_MACHINE_ARM"), "declares field IMAGE_FILE_MACHINE_ARM");
        check(fs.contains("IMAGE_FILE_MACHINE_I386"), "declares field IMAGE_FILE_MACHINE_I386");
        check(fs.contains("IMAGE_FILE_MACHINE_IA64"), "declares field IMAGE_FILE_MACHINE_IA64");
        check(fs.contains("IMAGE_FILE_MACHINE_M68K"), "declares field IMAGE_FILE_MACHINE_M68K");
        check(fs.contains("IMAGE_FILE_MACHINE_MIPS16"), "declares field IMAGE_FILE_MACHINE_MIPS16");
        check(fs.contains("IMAGE_FILE_MACHINE_MIPSFPU"), "declares field IMAGE_FILE_MACHINE_MIPSFPU");
        check(fs.contains("IMAGE_FILE_MACHINE_MIPSFPU16"), "declares field IMAGE_FILE_MACHINE_MIPSFPU16");
        check(fs.contains("IMAGE_FILE_MACHINE_POWERPC"), "declares field IMAGE_FILE_MACHINE_POWERPC");
        check(fs.contains("IMAGE_FILE_MACHINE_R10000"), "declares field IMAGE_FILE_MACHINE_R10000");
        check(fs.contains("IMAGE_FILE_MACHINE_R3000"), "declares field IMAGE_FILE_MACHINE_R3000");
        check(fs.contains("IMAGE_FILE_MACHINE_R4000"), "declares field IMAGE_FILE_MACHINE_R4000");
        check(fs.contains("IMAGE_FILE_MACHINE_SH3"), "declares field IMAGE_FILE_MACHINE_SH3");
        check(fs.contains("IMAGE_FILE_MACHINE_SH4"), "declares field IMAGE_FILE_MACHINE_SH4");
        check(fs.contains("IMAGE_FILE_MACHINE_THUMB"), "declares field IMAGE_FILE_MACHINE_THUMB");
        check(fs.contains("IMAGE_FILE_MACHINE_UNKNOWN"), "declares field IMAGE_FILE_MACHINE_UNKNOWN");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
