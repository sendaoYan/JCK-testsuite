/*
 * @test
 * @summary sun.jvm.hotspot.memory.Universe conformance: hierarchy and declared members via reflection.
 * @run main UniverseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UniverseTest {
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
        Class<?> c = load("sun.jvm.hotspot.memory.Universe");
        check(c.getName().equals("sun.jvm.hotspot.memory.Universe"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("basicTypeClassesDo"), "declares basicTypeClassesDo");
        check(ms.contains("elementTypeShouldBeAligned"), "declares elementTypeShouldBeAligned");
        check(ms.contains("fieldTypeShouldBeAligned"), "declares fieldTypeShouldBeAligned");
        check(ms.contains("getNarrowKlassBase"), "declares getNarrowKlassBase");
        check(ms.contains("getNarrowKlassShift"), "declares getNarrowKlassShift");
        check(ms.contains("getNarrowOopBase"), "declares getNarrowOopBase");
        check(ms.contains("getNarrowOopShift"), "declares getNarrowOopShift");
        check(ms.contains("heap"), "declares heap");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isIn"), "declares isIn");
        check(ms.contains("isInReserved"), "declares isInReserved");
        check(ms.contains("mainThreadGroup"), "declares mainThreadGroup");
        check(ms.contains("narrowOopModeToString"), "declares narrowOopModeToString");
        check(ms.contains("newOop"), "declares newOop");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("systemThreadGroup"), "declares systemThreadGroup");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("boolArrayKlassField"), "declares field boolArrayKlassField");
        check(fs.contains("byteArrayKlassField"), "declares field byteArrayKlassField");
        check(fs.contains("charArrayKlassField"), "declares field charArrayKlassField");
        check(fs.contains("collectedHeapField"), "declares field collectedHeapField");
        check(fs.contains("doubleArrayKlassField"), "declares field doubleArrayKlassField");
        check(fs.contains("heapConstructor"), "declares field heapConstructor");
        check(fs.contains("intArrayKlassField"), "declares field intArrayKlassField");
        check(fs.contains("longArrayKlassField"), "declares field longArrayKlassField");
        check(fs.contains("mainThreadGroupField"), "declares field mainThreadGroupField");
        check(fs.contains("narrowKlassBaseField"), "declares field narrowKlassBaseField");
        check(fs.contains("narrowKlassShiftField"), "declares field narrowKlassShiftField");
        check(fs.contains("narrowOopBaseField"), "declares field narrowOopBaseField");
        check(fs.contains("narrowOopShiftField"), "declares field narrowOopShiftField");
        check(fs.contains("shortArrayKlassField"), "declares field shortArrayKlassField");
        check(fs.contains("singleArrayKlassField"), "declares field singleArrayKlassField");
        check(fs.contains("systemThreadGroupField"), "declares field systemThreadGroupField");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
