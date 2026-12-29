/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.COFFSymbol conformance: hierarchy and declared members via reflection.
 * @run main COFFSymbolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class COFFSymbolTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.COFFSymbol");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.COFFSymbol"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAuxBfEfRecord"), "declares getAuxBfEfRecord");
        check(ms.contains("getAuxFileRecord"), "declares getAuxFileRecord");
        check(ms.contains("getAuxFunctionDefinitionRecord"), "declares getAuxFunctionDefinitionRecord");
        check(ms.contains("getAuxSectionDefinitionsRecord"), "declares getAuxSectionDefinitionsRecord");
        check(ms.contains("getAuxWeakExternalRecord"), "declares getAuxWeakExternalRecord");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNumberOfAuxSymbols"), "declares getNumberOfAuxSymbols");
        check(ms.contains("getOffset"), "declares getOffset");
        check(ms.contains("getSectionNumber"), "declares getSectionNumber");
        check(ms.contains("getStorageClass"), "declares getStorageClass");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("isBfOrEfSymbol"), "declares isBfOrEfSymbol");
        check(ms.contains("isFile"), "declares isFile");
        check(ms.contains("isFunctionDefinition"), "declares isFunctionDefinition");
        check(ms.contains("isSectionDefinition"), "declares isSectionDefinition");
        check(ms.contains("isWeakExternal"), "declares isWeakExternal");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
