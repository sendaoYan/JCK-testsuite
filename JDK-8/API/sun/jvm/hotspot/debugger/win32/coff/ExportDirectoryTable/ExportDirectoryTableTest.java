/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.ExportDirectoryTable conformance: hierarchy and declared members via reflection.
 * @run main ExportDirectoryTableTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ExportDirectoryTableTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.ExportDirectoryTable");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.ExportDirectoryTable"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getDLLName"), "declares getDLLName");
        check(ms.contains("getExportAddress"), "declares getExportAddress");
        check(ms.contains("getExportAddressForwarder"), "declares getExportAddressForwarder");
        check(ms.contains("getExportAddressTableRVA"), "declares getExportAddressTableRVA");
        check(ms.contains("getExportFlags"), "declares getExportFlags");
        check(ms.contains("getExportName"), "declares getExportName");
        check(ms.contains("getExportOrdinal"), "declares getExportOrdinal");
        check(ms.contains("getMajorVersion"), "declares getMajorVersion");
        check(ms.contains("getMinorVersion"), "declares getMinorVersion");
        check(ms.contains("getNamePointerTableRVA"), "declares getNamePointerTableRVA");
        check(ms.contains("getNameRVA"), "declares getNameRVA");
        check(ms.contains("getNumberOfAddressTableEntries"), "declares getNumberOfAddressTableEntries");
        check(ms.contains("getNumberOfNamePointers"), "declares getNumberOfNamePointers");
        check(ms.contains("getOrdinalBase"), "declares getOrdinalBase");
        check(ms.contains("getOrdinalTableRVA"), "declares getOrdinalTableRVA");
        check(ms.contains("getTimeDateStamp"), "declares getTimeDateStamp");
        check(ms.contains("isExportAddressForwarder"), "declares isExportAddressForwarder");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
