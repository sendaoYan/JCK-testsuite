/*
 * @test
 * @summary sun.jvm.hotspot.debugger.linux.aarch64.LinuxAARCH64CFrame conformance: hierarchy and declared members via reflection.
 * @run main LinuxAARCH64CFrameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LinuxAARCH64CFrameTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.linux.aarch64.LinuxAARCH64CFrame");
        check(c.getName().equals("sun.jvm.hotspot.debugger.linux.aarch64.LinuxAARCH64CFrame"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicCFrame"), "superclass sun.jvm.hotspot.debugger.cdbg.basic.BasicCFrame");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("closestSymbolToPC"), "declares closestSymbolToPC");
        check(ms.contains("localVariableBase"), "declares localVariableBase");
        check(ms.contains("pc"), "declares pc");
        check(ms.contains("sender"), "declares sender");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ADDRESS_SIZE"), "declares field ADDRESS_SIZE");
        check(fs.contains("dbg"), "declares field dbg");
        check(fs.contains("fp"), "declares field fp");
        check(fs.contains("pc"), "declares field pc");
        check(fs.contains("sp"), "declares field sp");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.linux.LinuxDebugger", "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.linux.LinuxDebugger,sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
