/*
 * @test
 * @summary sun.jvm.hotspot.oops.DataLayout conformance: hierarchy and declared members via reflection.
 * @run main DataLayoutTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DataLayoutTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.DataLayout");
        check(c.getName().equals("sun.jvm.hotspot.oops.DataLayout"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressAt"), "declares addressAt");
        check(ms.contains("bci"), "declares bci");
        check(ms.contains("bciOffset"), "declares bciOffset");
        check(ms.contains("cellAt"), "declares cellAt");
        check(ms.contains("cellOffset"), "declares cellOffset");
        check(ms.contains("computeSizeInBytes"), "declares computeSizeInBytes");
        check(ms.contains("dp"), "declares dp");
        check(ms.contains("flagAt"), "declares flagAt");
        check(ms.contains("flags"), "declares flags");
        check(ms.contains("flagsOffset"), "declares flagsOffset");
        check(ms.contains("getU11"), "declares getU11");
        check(ms.contains("getU22"), "declares getU22");
        check(ms.contains("headerOffset"), "declares headerOffset");
        check(ms.contains("headerSizeInBytes"), "declares headerSizeInBytes");
        check(ms.contains("headerSizeInCells"), "declares headerSizeInCells");
        check(ms.contains("needsArrayLen"), "declares needsArrayLen");
        check(ms.contains("tag"), "declares tag");
        check(ms.contains("tagOffset"), "declares tagOffset");
        check(ms.contains("trapState"), "declares trapState");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bitDataTag"), "declares field bitDataTag");
        check(fs.contains("branchDataTag"), "declares field branchDataTag");
        check(fs.contains("counterDataTag"), "declares field counterDataTag");
        check(fs.contains("counterIncrement"), "declares field counterIncrement");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("firstFlag"), "declares field firstFlag");
        check(fs.contains("flagLimit"), "declares field flagLimit");
        check(fs.contains("flagMask"), "declares field flagMask");
        check(fs.contains("handlized"), "declares field handlized");
        check(fs.contains("jumpDataTag"), "declares field jumpDataTag");
        check(fs.contains("multiBranchDataTag"), "declares field multiBranchDataTag");
        check(fs.contains("noTag"), "declares field noTag");
        check(fs.contains("offset"), "declares field offset");
        check(fs.contains("receiverTypeDataTag"), "declares field receiverTypeDataTag");
        check(fs.contains("retDataTag"), "declares field retDataTag");
        check(fs.contains("trapBits"), "declares field trapBits");
        check(fs.contains("trapMask"), "declares field trapMask");
        check(fs.contains("trapMaskInPlace"), "declares field trapMaskInPlace");
        check(fs.contains("trapShift"), "declares field trapShift");
        check(fs.contains("virtualCallDataTag"), "declares field virtualCallDataTag");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "int"), "declares ctor(sun.jvm.hotspot.debugger.Address,int)");
        check(hasCtor(c, "sun.jvm.hotspot.oops.MethodData", "int"), "declares ctor(sun.jvm.hotspot.oops.MethodData,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
