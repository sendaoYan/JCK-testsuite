/*
 * @test
 * @summary sun.jvm.hotspot.debugger.posix.DSO conformance: hierarchy and declared members via reflection.
 * @run main DSOTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DSOTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.posix.DSO");
        check(c.getName().equals("sun.jvm.hotspot.debugger.posix.DSO"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.LoadObject"), "implements sun.jvm.hotspot.debugger.cdbg.LoadObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("closestSymbolToPC"), "declares closestSymbolToPC");
        check(ms.contains("createClosestSymbol"), "declares createClosestSymbol");
        check(ms.contains("debugInfoForPC"), "declares debugInfoForPC");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getAddressValue"), "declares getAddressValue");
        check(ms.contains("getBase"), "declares getBase");
        check(ms.contains("getDebugInfoDataBase"), "declares getDebugInfoDataBase");
        check(ms.contains("getFile"), "declares getFile");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isDSO"), "declares isDSO");
        check(ms.contains("lineNumberForPC"), "declares lineNumberForPC");
        check(ms.contains("lookupSymbol"), "declares lookupSymbol");
        check(ms.contains("newAddress"), "declares newAddress");
        check(ms.contains("setBase"), "declares setBase");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addr"), "declares field addr");
        check(fs.contains("dso"), "declares field dso");
        check(fs.contains("file"), "declares field file");
        check(fs.contains("filename"), "declares field filename");
        check(fs.contains("size"), "declares field size");
        check(hasCtor(c, "java.lang.String", "long", "sun.jvm.hotspot.debugger.Address"), "declares ctor(java.lang.String,long,sun.jvm.hotspot.debugger.Address)");
        check(hasCtor(c, "long", "sun.jvm.hotspot.debugger.Address"), "declares ctor(long,sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
