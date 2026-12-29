/*
 * @test
 * @summary sun.jvm.hotspot.oops.JumpData conformance: hierarchy and declared members via reflection.
 * @run main JumpDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JumpDataTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.JumpData");
        check(c.getName().equals("sun.jvm.hotspot.oops.JumpData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.ProfileData"), "superclass sun.jvm.hotspot.oops.ProfileData");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("cellCount"), "declares cellCount");
        check(ms.contains("displacement"), "declares displacement");
        check(ms.contains("displacementOffset"), "declares displacementOffset");
        check(ms.contains("printDataOn"), "declares printDataOn");
        check(ms.contains("staticCellCount"), "declares staticCellCount");
        check(ms.contains("taken"), "declares taken");
        check(ms.contains("takenOffset"), "declares takenOffset");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("displacementOffSet"), "declares field displacementOffSet");
        check(fs.contains("jumpCellCount"), "declares field jumpCellCount");
        check(fs.contains("takenOffSet"), "declares field takenOffSet");
        check(hasCtor(c, "sun.jvm.hotspot.oops.DataLayout"), "declares ctor(sun.jvm.hotspot.oops.DataLayout)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
