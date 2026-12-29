/*
 * @test
 * @summary sun.jvm.hotspot.debugger.aarch64.AARCH64ThreadContext conformance: hierarchy and declared members via reflection.
 * @run main AARCH64ThreadContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AARCH64ThreadContextTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.aarch64.AARCH64ThreadContext");
        check(c.getName().equals("sun.jvm.hotspot.debugger.aarch64.AARCH64ThreadContext"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.ThreadContext"), "implements sun.jvm.hotspot.debugger.ThreadContext");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getNumRegisters"), "declares getNumRegisters");
        check(ms.contains("getRegister"), "declares getRegister");
        check(ms.contains("getRegisterAsAddress"), "declares getRegisterAsAddress");
        check(ms.contains("getRegisterName"), "declares getRegisterName");
        check(ms.contains("getTopFrame"), "declares getTopFrame");
        check(ms.contains("setRegister"), "declares setRegister");
        check(ms.contains("setRegisterAsAddress"), "declares setRegisterAsAddress");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FP"), "declares field FP");
        check(fs.contains("LR"), "declares field LR");
        check(fs.contains("NPRGREG"), "declares field NPRGREG");
        check(fs.contains("PC"), "declares field PC");
        check(fs.contains("R0"), "declares field R0");
        check(fs.contains("R1"), "declares field R1");
        check(fs.contains("R10"), "declares field R10");
        check(fs.contains("R11"), "declares field R11");
        check(fs.contains("R12"), "declares field R12");
        check(fs.contains("R13"), "declares field R13");
        check(fs.contains("R14"), "declares field R14");
        check(fs.contains("R15"), "declares field R15");
        check(fs.contains("R16"), "declares field R16");
        check(fs.contains("R17"), "declares field R17");
        check(fs.contains("R18"), "declares field R18");
        check(fs.contains("R19"), "declares field R19");
        check(fs.contains("R2"), "declares field R2");
        check(fs.contains("R20"), "declares field R20");
        check(fs.contains("R21"), "declares field R21");
        check(fs.contains("R22"), "declares field R22");
        check(fs.contains("R23"), "declares field R23");
        check(fs.contains("R24"), "declares field R24");
        check(fs.contains("R25"), "declares field R25");
        check(fs.contains("R26"), "declares field R26");
        check(fs.contains("R27"), "declares field R27");
        check(fs.contains("R28"), "declares field R28");
        check(fs.contains("R3"), "declares field R3");
        check(fs.contains("R4"), "declares field R4");
        check(fs.contains("R5"), "declares field R5");
        check(fs.contains("R6"), "declares field R6");
        check(fs.contains("R7"), "declares field R7");
        check(fs.contains("R8"), "declares field R8");
        check(fs.contains("R9"), "declares field R9");
        check(fs.contains("SP"), "declares field SP");
        check(fs.contains("data"), "declares field data");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
