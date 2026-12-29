/*
 * @test
 * @summary sun.jvm.hotspot.debugger.sparc.SPARCThreadContext conformance: hierarchy and declared members via reflection.
 * @run main SPARCThreadContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SPARCThreadContextTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.sparc.SPARCThreadContext");
        check(c.getName().equals("sun.jvm.hotspot.debugger.sparc.SPARCThreadContext"), "binary name");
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
        check(fs.contains("NPRGREG"), "declares field NPRGREG");
        check(fs.contains("R_ASI"), "declares field R_ASI");
        check(fs.contains("R_CCR"), "declares field R_CCR");
        check(fs.contains("R_FP"), "declares field R_FP");
        check(fs.contains("R_FPRS"), "declares field R_FPRS");
        check(fs.contains("R_G0"), "declares field R_G0");
        check(fs.contains("R_G1"), "declares field R_G1");
        check(fs.contains("R_G2"), "declares field R_G2");
        check(fs.contains("R_G3"), "declares field R_G3");
        check(fs.contains("R_G4"), "declares field R_G4");
        check(fs.contains("R_G5"), "declares field R_G5");
        check(fs.contains("R_G6"), "declares field R_G6");
        check(fs.contains("R_G7"), "declares field R_G7");
        check(fs.contains("R_I0"), "declares field R_I0");
        check(fs.contains("R_I1"), "declares field R_I1");
        check(fs.contains("R_I2"), "declares field R_I2");
        check(fs.contains("R_I3"), "declares field R_I3");
        check(fs.contains("R_I4"), "declares field R_I4");
        check(fs.contains("R_I5"), "declares field R_I5");
        check(fs.contains("R_I6"), "declares field R_I6");
        check(fs.contains("R_I7"), "declares field R_I7");
        check(fs.contains("R_L0"), "declares field R_L0");
        check(fs.contains("R_L1"), "declares field R_L1");
        check(fs.contains("R_L2"), "declares field R_L2");
        check(fs.contains("R_L3"), "declares field R_L3");
        check(fs.contains("R_L4"), "declares field R_L4");
        check(fs.contains("R_L5"), "declares field R_L5");
        check(fs.contains("R_L6"), "declares field R_L6");
        check(fs.contains("R_L7"), "declares field R_L7");
        check(fs.contains("R_O0"), "declares field R_O0");
        check(fs.contains("R_O1"), "declares field R_O1");
        check(fs.contains("R_O2"), "declares field R_O2");
        check(fs.contains("R_O3"), "declares field R_O3");
        check(fs.contains("R_O4"), "declares field R_O4");
        check(fs.contains("R_O5"), "declares field R_O5");
        check(fs.contains("R_O6"), "declares field R_O6");
        check(fs.contains("R_O7"), "declares field R_O7");
        check(fs.contains("R_PC"), "declares field R_PC");
        check(fs.contains("R_PSR"), "declares field R_PSR");
        check(fs.contains("R_SP"), "declares field R_SP");
        check(fs.contains("R_TBR"), "declares field R_TBR");
        check(fs.contains("R_WIM"), "declares field R_WIM");
        check(fs.contains("R_Y"), "declares field R_Y");
        check(fs.contains("R_nPC"), "declares field R_nPC");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("regNames"), "declares field regNames");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
