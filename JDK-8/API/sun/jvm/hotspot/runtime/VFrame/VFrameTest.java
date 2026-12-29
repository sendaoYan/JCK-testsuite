/*
 * @test
 * @summary sun.jvm.hotspot.runtime.VFrame conformance: hierarchy and declared members via reflection.
 * @run main VFrameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VFrameTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.VFrame");
        check(c.getName().equals("sun.jvm.hotspot.runtime.VFrame"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getFrame"), "declares getFrame");
        check(ms.contains("getRegisterMap"), "declares getRegisterMap");
        check(ms.contains("getThread"), "declares getThread");
        check(ms.contains("isCompiledFrame"), "declares isCompiledFrame");
        check(ms.contains("isDeoptimized"), "declares isDeoptimized");
        check(ms.contains("isEntryFrame"), "declares isEntryFrame");
        check(ms.contains("isInterpretedFrame"), "declares isInterpretedFrame");
        check(ms.contains("isJavaFrame"), "declares isJavaFrame");
        check(ms.contains("isTop"), "declares isTop");
        check(ms.contains("javaSender"), "declares javaSender");
        check(ms.contains("mayBeImpreciseDbg"), "declares mayBeImpreciseDbg");
        check(ms.contains("newVFrame"), "declares newVFrame");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("printValue"), "declares printValue");
        check(ms.contains("printValueOn"), "declares printValueOn");
        check(ms.contains("sender"), "declares sender");
        check(ms.contains("top"), "declares top");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("fr"), "declares field fr");
        check(fs.contains("regMap"), "declares field regMap");
        check(fs.contains("thread"), "declares field thread");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.Frame", "sun.jvm.hotspot.runtime.RegisterMap", "sun.jvm.hotspot.runtime.JavaThread"), "declares ctor(sun.jvm.hotspot.runtime.Frame,sun.jvm.hotspot.runtime.RegisterMap,sun.jvm.hotspot.runtime.JavaThread)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
