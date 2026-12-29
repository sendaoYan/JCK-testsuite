/*
 * @test
 * @summary sun.jvm.hotspot.runtime.sparc.SPARCRegisterMap conformance: hierarchy and declared members via reflection.
 * @run main SPARCRegisterMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SPARCRegisterMapTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.sparc.SPARCRegisterMap");
        check(c.getName().equals("sun.jvm.hotspot.runtime.sparc.SPARCRegisterMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.RegisterMap"), "superclass sun.jvm.hotspot.runtime.RegisterMap");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkLocationValid"), "declares checkLocationValid");
        check(ms.contains("clearPD"), "declares clearPD");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("getLocationPD"), "declares getLocationPD");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("initializeFromPD"), "declares initializeFromPD");
        check(ms.contains("initializePD"), "declares initializePD");
        check(ms.contains("isEven"), "declares isEven");
        check(ms.contains("makeIntegerRegsUnsaved"), "declares makeIntegerRegsUnsaved");
        check(ms.contains("shiftIndividualRegisters"), "declares shiftIndividualRegisters");
        check(ms.contains("shiftWindow"), "declares shiftWindow");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("R_G_nums"), "declares field R_G_nums");
        check(fs.contains("R_I_nums"), "declares field R_I_nums");
        check(fs.contains("R_LIO_mask"), "declares field R_LIO_mask");
        check(fs.contains("R_L_nums"), "declares field R_L_nums");
        check(fs.contains("R_O_nums"), "declares field R_O_nums");
        check(fs.contains("badMask"), "declares field badMask");
        check(fs.contains("registerImplNumberOfRegisters"), "declares field registerImplNumberOfRegisters");
        check(fs.contains("sizeofJint"), "declares field sizeofJint");
        check(fs.contains("window"), "declares field window");
        check(fs.contains("youngerWindow"), "declares field youngerWindow");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.JavaThread", "boolean"), "declares ctor(sun.jvm.hotspot.runtime.JavaThread,boolean)");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.RegisterMap"), "declares ctor(sun.jvm.hotspot.runtime.RegisterMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
