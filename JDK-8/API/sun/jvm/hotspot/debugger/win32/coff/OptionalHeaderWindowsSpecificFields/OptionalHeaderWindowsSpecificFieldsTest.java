/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.OptionalHeaderWindowsSpecificFields conformance: hierarchy and declared members via reflection.
 * @run main OptionalHeaderWindowsSpecificFieldsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionalHeaderWindowsSpecificFieldsTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.OptionalHeaderWindowsSpecificFields");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.OptionalHeaderWindowsSpecificFields"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getCheckSum"), "declares getCheckSum");
        check(ms.contains("getDLLCharacteristics"), "declares getDLLCharacteristics");
        check(ms.contains("getFileAlignment"), "declares getFileAlignment");
        check(ms.contains("getImageBase"), "declares getImageBase");
        check(ms.contains("getLoaderFlags"), "declares getLoaderFlags");
        check(ms.contains("getMajorImageVersion"), "declares getMajorImageVersion");
        check(ms.contains("getMajorOperatingSystemVersion"), "declares getMajorOperatingSystemVersion");
        check(ms.contains("getMajorSubsystemVersion"), "declares getMajorSubsystemVersion");
        check(ms.contains("getMinorImageVersion"), "declares getMinorImageVersion");
        check(ms.contains("getMinorOperatingSystemVersion"), "declares getMinorOperatingSystemVersion");
        check(ms.contains("getMinorSubsystemVersion"), "declares getMinorSubsystemVersion");
        check(ms.contains("getNumberOfRvaAndSizes"), "declares getNumberOfRvaAndSizes");
        check(ms.contains("getSectionAlignment"), "declares getSectionAlignment");
        check(ms.contains("getSizeOfHeaders"), "declares getSizeOfHeaders");
        check(ms.contains("getSizeOfHeapCommit"), "declares getSizeOfHeapCommit");
        check(ms.contains("getSizeOfHeapReserve"), "declares getSizeOfHeapReserve");
        check(ms.contains("getSizeOfImage"), "declares getSizeOfImage");
        check(ms.contains("getSizeOfStackCommit"), "declares getSizeOfStackCommit");
        check(ms.contains("getSizeOfStackReserve"), "declares getSizeOfStackReserve");
        check(ms.contains("getSubsystem"), "declares getSubsystem");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
