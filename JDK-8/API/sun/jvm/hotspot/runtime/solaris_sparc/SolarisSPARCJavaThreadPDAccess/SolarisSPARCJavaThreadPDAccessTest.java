/*
 * @test
 * @summary sun.jvm.hotspot.runtime.solaris_sparc.SolarisSPARCJavaThreadPDAccess conformance: hierarchy and declared members via reflection.
 * @run main SolarisSPARCJavaThreadPDAccessTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SolarisSPARCJavaThreadPDAccessTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.solaris_sparc.SolarisSPARCJavaThreadPDAccess");
        check(c.getName().equals("sun.jvm.hotspot.runtime.solaris_sparc.SolarisSPARCJavaThreadPDAccess"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.runtime.JavaThreadPDAccess"), "implements sun.jvm.hotspot.runtime.JavaThreadPDAccess");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getBaseOfStackPointer"), "declares getBaseOfStackPointer");
        check(ms.contains("getCurrentFrameGuess"), "declares getCurrentFrameGuess");
        check(ms.contains("getLastFramePD"), "declares getLastFramePD");
        check(ms.contains("getLastJavaFP"), "declares getLastJavaFP");
        check(ms.contains("getLastJavaPC"), "declares getLastJavaPC");
        check(ms.contains("getLastSP"), "declares getLastSP");
        check(ms.contains("getThreadProxy"), "declares getThreadProxy");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("newRegisterMap"), "declares newRegisterMap");
        check(ms.contains("printInfoOn"), "declares printInfoOn");
        check(ms.contains("printThreadIDOn"), "declares printThreadIDOn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseOfStackPointerField"), "declares field baseOfStackPointerField");
        check(fs.contains("hasFlushed"), "declares field hasFlushed");
        check(fs.contains("isPC"), "declares field isPC");
        check(fs.contains("osThreadField"), "declares field osThreadField");
        check(fs.contains("osThreadThreadIDField"), "declares field osThreadThreadIDField");
        check(fs.contains("postJavaStateField"), "declares field postJavaStateField");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
