/*
 * @test
 * @summary sun.jvm.hotspot.runtime.JavaThreadPDAccess conformance: hierarchy and declared members via reflection.
 * @run main JavaThreadPDAccessTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaThreadPDAccessTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.JavaThreadPDAccess");
        check(c.getName().equals("sun.jvm.hotspot.runtime.JavaThreadPDAccess"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getBaseOfStackPointer"), "declares getBaseOfStackPointer");
        check(ms.contains("getCurrentFrameGuess"), "declares getCurrentFrameGuess");
        check(ms.contains("getLastFramePD"), "declares getLastFramePD");
        check(ms.contains("getLastJavaFP"), "declares getLastJavaFP");
        check(ms.contains("getLastJavaPC"), "declares getLastJavaPC");
        check(ms.contains("getLastSP"), "declares getLastSP");
        check(ms.contains("getThreadProxy"), "declares getThreadProxy");
        check(ms.contains("newRegisterMap"), "declares newRegisterMap");
        check(ms.contains("printInfoOn"), "declares printInfoOn");
        check(ms.contains("printThreadIDOn"), "declares printThreadIDOn");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
