/*
 * @test
 * @summary sun.jvm.hotspot.debugger.linux.LinuxAddress conformance: hierarchy and declared members via reflection.
 * @run main LinuxAddressTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LinuxAddressTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.linux.LinuxAddress");
        check(c.getName().equals("sun.jvm.hotspot.debugger.linux.LinuxAddress"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.Address"), "implements sun.jvm.hotspot.debugger.Address");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addOffsetTo"), "declares addOffsetTo");
        check(ms.contains("addOffsetToAsOopHandle"), "declares addOffsetToAsOopHandle");
        check(ms.contains("andWithMask"), "declares andWithMask");
        check(ms.contains("check"), "declares check");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getAddressAt"), "declares getAddressAt");
        check(ms.contains("getCIntegerAt"), "declares getCIntegerAt");
        check(ms.contains("getCompKlassAddressAt"), "declares getCompKlassAddressAt");
        check(ms.contains("getCompOopAddressAt"), "declares getCompOopAddressAt");
        check(ms.contains("getCompOopHandleAt"), "declares getCompOopHandleAt");
        check(ms.contains("getJBooleanAt"), "declares getJBooleanAt");
        check(ms.contains("getJByteAt"), "declares getJByteAt");
        check(ms.contains("getJCharAt"), "declares getJCharAt");
        check(ms.contains("getJDoubleAt"), "declares getJDoubleAt");
        check(ms.contains("getJFloatAt"), "declares getJFloatAt");
        check(ms.contains("getJIntAt"), "declares getJIntAt");
        check(ms.contains("getJLongAt"), "declares getJLongAt");
        check(ms.contains("getJShortAt"), "declares getJShortAt");
        check(ms.contains("getOopHandleAt"), "declares getOopHandleAt");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("greaterThan"), "declares greaterThan");
        check(ms.contains("greaterThanOrEqual"), "declares greaterThanOrEqual");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("lessThan"), "declares lessThan");
        check(ms.contains("lessThanOrEqual"), "declares lessThanOrEqual");
        check(ms.contains("main"), "declares main");
        check(ms.contains("minus"), "declares minus");
        check(ms.contains("orWithMask"), "declares orWithMask");
        check(ms.contains("setAddressAt"), "declares setAddressAt");
        check(ms.contains("setCIntegerAt"), "declares setCIntegerAt");
        check(ms.contains("setJBooleanAt"), "declares setJBooleanAt");
        check(ms.contains("setJByteAt"), "declares setJByteAt");
        check(ms.contains("setJCharAt"), "declares setJCharAt");
        check(ms.contains("setJDoubleAt"), "declares setJDoubleAt");
        check(ms.contains("setJFloatAt"), "declares setJFloatAt");
        check(ms.contains("setJIntAt"), "declares setJIntAt");
        check(ms.contains("setJLongAt"), "declares setJLongAt");
        check(ms.contains("setJShortAt"), "declares setJShortAt");
        check(ms.contains("setOopHandleAt"), "declares setOopHandleAt");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("xorWithMask"), "declares xorWithMask");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addr"), "declares field addr");
        check(fs.contains("debugger"), "declares field debugger");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.linux.LinuxDebugger", "long"), "declares ctor(sun.jvm.hotspot.debugger.linux.LinuxDebugger,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
