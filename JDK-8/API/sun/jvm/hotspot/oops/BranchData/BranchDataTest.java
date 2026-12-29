/*
 * @test
 * @summary sun.jvm.hotspot.oops.BranchData conformance: hierarchy and declared members via reflection.
 * @run main BranchDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BranchDataTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.BranchData");
        check(c.getName().equals("sun.jvm.hotspot.oops.BranchData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.JumpData"), "superclass sun.jvm.hotspot.oops.JumpData");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("branchDataSize"), "declares branchDataSize");
        check(ms.contains("cellCount"), "declares cellCount");
        check(ms.contains("notTaken"), "declares notTaken");
        check(ms.contains("notTakenOffset"), "declares notTakenOffset");
        check(ms.contains("printDataOn"), "declares printDataOn");
        check(ms.contains("staticCellCount"), "declares staticCellCount");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("branchCellCount"), "declares field branchCellCount");
        check(fs.contains("notTakenOffSet"), "declares field notTakenOffSet");
        check(hasCtor(c, "sun.jvm.hotspot.oops.DataLayout"), "declares ctor(sun.jvm.hotspot.oops.DataLayout)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
