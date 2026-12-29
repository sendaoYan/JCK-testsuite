/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.OptionalHeaderDataDirectories conformance: hierarchy and declared members via reflection.
 * @run main OptionalHeaderDataDirectoriesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionalHeaderDataDirectoriesTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.OptionalHeaderDataDirectories");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.OptionalHeaderDataDirectories"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getArchitecture"), "declares getArchitecture");
        check(ms.contains("getBaseRelocationTable"), "declares getBaseRelocationTable");
        check(ms.contains("getBoundImportTable"), "declares getBoundImportTable");
        check(ms.contains("getCOMPlusRuntimeHeader"), "declares getCOMPlusRuntimeHeader");
        check(ms.contains("getCertificateTable"), "declares getCertificateTable");
        check(ms.contains("getDebug"), "declares getDebug");
        check(ms.contains("getDebugDirectory"), "declares getDebugDirectory");
        check(ms.contains("getDelayImportDescriptor"), "declares getDelayImportDescriptor");
        check(ms.contains("getExceptionTable"), "declares getExceptionTable");
        check(ms.contains("getExportDirectoryTable"), "declares getExportDirectoryTable");
        check(ms.contains("getExportTable"), "declares getExportTable");
        check(ms.contains("getGlobalPtr"), "declares getGlobalPtr");
        check(ms.contains("getImportAddressTable"), "declares getImportAddressTable");
        check(ms.contains("getImportTable"), "declares getImportTable");
        check(ms.contains("getLoadConfigTable"), "declares getLoadConfigTable");
        check(ms.contains("getResourceTable"), "declares getResourceTable");
        check(ms.contains("getTLSTable"), "declares getTLSTable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
