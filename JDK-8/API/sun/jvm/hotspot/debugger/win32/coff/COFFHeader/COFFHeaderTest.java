/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.COFFHeader conformance: hierarchy and declared members via reflection.
 * @run main COFFHeaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class COFFHeaderTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.COFFHeader");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.COFFHeader"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getCOFFSymbol"), "declares getCOFFSymbol");
        check(ms.contains("getCharacteristics"), "declares getCharacteristics");
        check(ms.contains("getMachineType"), "declares getMachineType");
        check(ms.contains("getNumberOfSections"), "declares getNumberOfSections");
        check(ms.contains("getNumberOfStrings"), "declares getNumberOfStrings");
        check(ms.contains("getNumberOfSymbols"), "declares getNumberOfSymbols");
        check(ms.contains("getOptionalHeader"), "declares getOptionalHeader");
        check(ms.contains("getPointerToSymbolTable"), "declares getPointerToSymbolTable");
        check(ms.contains("getSectionHeader"), "declares getSectionHeader");
        check(ms.contains("getSizeOfOptionalHeader"), "declares getSizeOfOptionalHeader");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("getTimeDateStamp"), "declares getTimeDateStamp");
        check(ms.contains("hasCharacteristic"), "declares hasCharacteristic");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
