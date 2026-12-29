/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.WindowsNTSubsystem conformance: hierarchy and declared members via reflection.
 * @run main WindowsNTSubsystemTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WindowsNTSubsystemTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.WindowsNTSubsystem");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.WindowsNTSubsystem"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IMAGE_SUBSYSTEM_EFI_APPLICATION"), "declares field IMAGE_SUBSYSTEM_EFI_APPLICATION");
        check(fs.contains("IMAGE_SUBSYSTEM_EFI_BOOT_SERVICE_DRIVER"), "declares field IMAGE_SUBSYSTEM_EFI_BOOT_SERVICE_DRIVER");
        check(fs.contains("IMAGE_SUBSYSTEM_EFI_RUNTIME_DRIVER"), "declares field IMAGE_SUBSYSTEM_EFI_RUNTIME_DRIVER");
        check(fs.contains("IMAGE_SUBSYSTEM_NATIVE"), "declares field IMAGE_SUBSYSTEM_NATIVE");
        check(fs.contains("IMAGE_SUBSYSTEM_POSIX_CUI"), "declares field IMAGE_SUBSYSTEM_POSIX_CUI");
        check(fs.contains("IMAGE_SUBSYSTEM_UNKNOWN"), "declares field IMAGE_SUBSYSTEM_UNKNOWN");
        check(fs.contains("IMAGE_SUBSYSTEM_WINDOWS_CE_GUI"), "declares field IMAGE_SUBSYSTEM_WINDOWS_CE_GUI");
        check(fs.contains("IMAGE_SUBSYSTEM_WINDOWS_CUI"), "declares field IMAGE_SUBSYSTEM_WINDOWS_CUI");
        check(fs.contains("IMAGE_SUBSYSTEM_WINDOWS_GUI"), "declares field IMAGE_SUBSYSTEM_WINDOWS_GUI");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
