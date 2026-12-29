/*
 * @test
 * @summary sun.jvm.hotspot.debugger.ia64.IA64ThreadContext conformance: hierarchy and declared members via reflection.
 * @run main IA64ThreadContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IA64ThreadContextTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.ia64.IA64ThreadContext");
        check(c.getName().equals("sun.jvm.hotspot.debugger.ia64.IA64ThreadContext"), "binary name");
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
        check(fs.contains("AP_BSPSTORE"), "declares field AP_BSPSTORE");
        check(fs.contains("AP_CCV"), "declares field AP_CCV");
        check(fs.contains("AP_DCR"), "declares field AP_DCR");
        check(fs.contains("AP_EC"), "declares field AP_EC");
        check(fs.contains("AP_LC"), "declares field AP_LC");
        check(fs.contains("AP_PFS"), "declares field AP_PFS");
        check(fs.contains("AP_RNAT"), "declares field AP_RNAT");
        check(fs.contains("AP_RSC"), "declares field AP_RSC");
        check(fs.contains("AP_UNAT"), "declares field AP_UNAT");
        check(fs.contains("AR_BSP"), "declares field AR_BSP");
        check(fs.contains("BR0"), "declares field BR0");
        check(fs.contains("BR1"), "declares field BR1");
        check(fs.contains("BR2"), "declares field BR2");
        check(fs.contains("BR3"), "declares field BR3");
        check(fs.contains("BR4"), "declares field BR4");
        check(fs.contains("BR5"), "declares field BR5");
        check(fs.contains("BR6"), "declares field BR6");
        check(fs.contains("BR7"), "declares field BR7");
        check(fs.contains("BR_RP"), "declares field BR_RP");
        check(fs.contains("DB_D0"), "declares field DB_D0");
        check(fs.contains("DB_D1"), "declares field DB_D1");
        check(fs.contains("DB_D2"), "declares field DB_D2");
        check(fs.contains("DB_D3"), "declares field DB_D3");
        check(fs.contains("DB_D4"), "declares field DB_D4");
        check(fs.contains("DB_D5"), "declares field DB_D5");
        check(fs.contains("DB_D6"), "declares field DB_D6");
        check(fs.contains("DB_D7"), "declares field DB_D7");
        check(fs.contains("DB_I0"), "declares field DB_I0");
        check(fs.contains("DB_I1"), "declares field DB_I1");
        check(fs.contains("DB_I2"), "declares field DB_I2");
        check(fs.contains("DB_I3"), "declares field DB_I3");
        check(fs.contains("DB_I4"), "declares field DB_I4");
        check(fs.contains("DB_I5"), "declares field DB_I5");
        check(fs.contains("DB_I6"), "declares field DB_I6");
        check(fs.contains("DB_I7"), "declares field DB_I7");
        check(fs.contains("GR0"), "declares field GR0");
        check(fs.contains("GR1"), "declares field GR1");
        check(fs.contains("GR10"), "declares field GR10");
        check(fs.contains("GR11"), "declares field GR11");
        check(fs.contains("GR12"), "declares field GR12");
        check(fs.contains("GR13"), "declares field GR13");
        check(fs.contains("GR14"), "declares field GR14");
        check(fs.contains("GR15"), "declares field GR15");
        check(fs.contains("GR16"), "declares field GR16");
        check(fs.contains("GR17"), "declares field GR17");
        check(fs.contains("GR18"), "declares field GR18");
        check(fs.contains("GR19"), "declares field GR19");
        check(fs.contains("GR2"), "declares field GR2");
        check(fs.contains("GR20"), "declares field GR20");
        check(fs.contains("GR21"), "declares field GR21");
        check(fs.contains("GR22"), "declares field GR22");
        check(fs.contains("GR23"), "declares field GR23");
        check(fs.contains("GR24"), "declares field GR24");
        check(fs.contains("GR25"), "declares field GR25");
        check(fs.contains("GR26"), "declares field GR26");
        check(fs.contains("GR27"), "declares field GR27");
        check(fs.contains("GR28"), "declares field GR28");
        check(fs.contains("GR29"), "declares field GR29");
        check(fs.contains("GR3"), "declares field GR3");
        check(fs.contains("GR30"), "declares field GR30");
        check(fs.contains("GR31"), "declares field GR31");
        check(fs.contains("GR4"), "declares field GR4");
        check(fs.contains("GR5"), "declares field GR5");
        check(fs.contains("GR6"), "declares field GR6");
        check(fs.contains("GR7"), "declares field GR7");
        check(fs.contains("GR8"), "declares field GR8");
        check(fs.contains("GR9"), "declares field GR9");
        check(fs.contains("INT_NATS"), "declares field INT_NATS");
        check(fs.contains("NPRGREG"), "declares field NPRGREG");
        check(fs.contains("PREDS"), "declares field PREDS");
        check(fs.contains("RS_BSP"), "declares field RS_BSP");
        check(fs.contains("RS_BSPSTORE"), "declares field RS_BSPSTORE");
        check(fs.contains("RS_PFS"), "declares field RS_PFS");
        check(fs.contains("RS_RNAT"), "declares field RS_RNAT");
        check(fs.contains("RS_RSC"), "declares field RS_RSC");
        check(fs.contains("SP"), "declares field SP");
        check(fs.contains("ST_IFS"), "declares field ST_IFS");
        check(fs.contains("ST_IIP"), "declares field ST_IIP");
        check(fs.contains("ST_IPSR"), "declares field ST_IPSR");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("regNames"), "declares field regNames");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
