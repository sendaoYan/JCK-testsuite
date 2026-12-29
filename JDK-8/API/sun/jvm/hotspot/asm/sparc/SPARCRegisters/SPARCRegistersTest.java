/*
 * @test
 * @summary sun.jvm.hotspot.asm.sparc.SPARCRegisters conformance: hierarchy and declared members via reflection.
 * @run main SPARCRegistersTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SPARCRegistersTest {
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
        Class<?> c = load("sun.jvm.hotspot.asm.sparc.SPARCRegisters");
        check(c.getName().equals("sun.jvm.hotspot.asm.sparc.SPARCRegisters"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getNumRegisters"), "declares getNumRegisters");
        check(ms.contains("getRegister"), "declares getRegister");
        check(ms.contains("getRegisterName"), "declares getRegisterName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FP"), "declares field FP");
        check(fs.contains("G0"), "declares field G0");
        check(fs.contains("G1"), "declares field G1");
        check(fs.contains("G2"), "declares field G2");
        check(fs.contains("G3"), "declares field G3");
        check(fs.contains("G4"), "declares field G4");
        check(fs.contains("G5"), "declares field G5");
        check(fs.contains("G6"), "declares field G6");
        check(fs.contains("G7"), "declares field G7");
        check(fs.contains("I0"), "declares field I0");
        check(fs.contains("I1"), "declares field I1");
        check(fs.contains("I2"), "declares field I2");
        check(fs.contains("I3"), "declares field I3");
        check(fs.contains("I4"), "declares field I4");
        check(fs.contains("I5"), "declares field I5");
        check(fs.contains("I6"), "declares field I6");
        check(fs.contains("I7"), "declares field I7");
        check(fs.contains("IdispatchAddress"), "declares field IdispatchAddress");
        check(fs.contains("IdispatchTables"), "declares field IdispatchTables");
        check(fs.contains("IsavedSP"), "declares field IsavedSP");
        check(fs.contains("IsizeCalleeParms"), "declares field IsizeCalleeParms");
        check(fs.contains("L0"), "declares field L0");
        check(fs.contains("L1"), "declares field L1");
        check(fs.contains("L2"), "declares field L2");
        check(fs.contains("L3"), "declares field L3");
        check(fs.contains("L4"), "declares field L4");
        check(fs.contains("L5"), "declares field L5");
        check(fs.contains("L6"), "declares field L6");
        check(fs.contains("L7"), "declares field L7");
        check(fs.contains("Lbcp"), "declares field Lbcp");
        check(fs.contains("Lbyte_code"), "declares field Lbyte_code");
        check(fs.contains("LcpoolCache"), "declares field LcpoolCache");
        check(fs.contains("Lesp"), "declares field Lesp");
        check(fs.contains("Llocals"), "declares field Llocals");
        check(fs.contains("Lmethod"), "declares field Lmethod");
        check(fs.contains("Lmonitors"), "declares field Lmonitors");
        check(fs.contains("Lscratch"), "declares field Lscratch");
        check(fs.contains("Lscratch2"), "declares field Lscratch2");
        check(fs.contains("NUM_REGISTERS"), "declares field NUM_REGISTERS");
        check(fs.contains("O0"), "declares field O0");
        check(fs.contains("O1"), "declares field O1");
        check(fs.contains("O2"), "declares field O2");
        check(fs.contains("O3"), "declares field O3");
        check(fs.contains("O4"), "declares field O4");
        check(fs.contains("O5"), "declares field O5");
        check(fs.contains("O6"), "declares field O6");
        check(fs.contains("O7"), "declares field O7");
        check(fs.contains("OparamAddr"), "declares field OparamAddr");
        check(fs.contains("SP"), "declares field SP");
        check(fs.contains("registerNames"), "declares field registerNames");
        check(fs.contains("registers"), "declares field registers");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
