/*
 * @test
 * @summary sun.jvm.hotspot.oops.CellTypeState conformance: hierarchy and declared members via reflection.
 * @run main CellTypeStateTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CellTypeStateTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.CellTypeState");
        check(c.getName().equals("sun.jvm.hotspot.oops.CellTypeState"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canBeAddress"), "declares canBeAddress");
        check(ms.contains("canBeReference"), "declares canBeReference");
        check(ms.contains("canBeUninit"), "declares canBeUninit");
        check(ms.contains("canBeValue"), "declares canBeValue");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("equal"), "declares equal");
        check(ms.contains("equalKind"), "declares equalKind");
        check(ms.contains("getInfo"), "declares getInfo");
        check(ms.contains("getMonitorSource"), "declares getMonitorSource");
        check(ms.contains("isAddress"), "declares isAddress");
        check(ms.contains("isBottom"), "declares isBottom");
        check(ms.contains("isGoodAddress"), "declares isGoodAddress");
        check(ms.contains("isInfoBottom"), "declares isInfoBottom");
        check(ms.contains("isInfoTop"), "declares isInfoTop");
        check(ms.contains("isLive"), "declares isLive");
        check(ms.contains("isLockReference"), "declares isLockReference");
        check(ms.contains("isNonlockReference"), "declares isNonlockReference");
        check(ms.contains("isReference"), "declares isReference");
        check(ms.contains("isUninit"), "declares isUninit");
        check(ms.contains("isValidState"), "declares isValidState");
        check(ms.contains("isValue"), "declares isValue");
        check(ms.contains("makeAddr"), "declares makeAddr");
        check(ms.contains("makeAny"), "declares makeAny");
        check(ms.contains("makeBottom"), "declares makeBottom");
        check(ms.contains("makeLineRef"), "declares makeLineRef");
        check(ms.contains("makeLockRef"), "declares makeLockRef");
        check(ms.contains("makeSlotRef"), "declares makeSlotRef");
        check(ms.contains("makeTop"), "declares makeTop");
        check(ms.contains("merge"), "declares merge");
        check(ms.contains("print"), "declares print");
        check(ms.contains("set"), "declares set");
        check(ms.contains("toChar"), "declares toChar");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_state"), "declares field _state");
        check(fs.contains("addr"), "declares field addr");
        check(fs.contains("addr_bit"), "declares field addr_bit");
        check(fs.contains("addr_conflict"), "declares field addr_conflict");
        check(fs.contains("addr_value"), "declares field addr_value");
        check(fs.contains("bits_mask"), "declares field bits_mask");
        check(fs.contains("bottom"), "declares field bottom");
        check(fs.contains("bottom_value"), "declares field bottom_value");
        check(fs.contains("info_conflict"), "declares field info_conflict");
        check(fs.contains("info_data_mask"), "declares field info_data_mask");
        check(fs.contains("info_mask"), "declares field info_mask");
        check(fs.contains("live_bits_mask"), "declares field live_bits_mask");
        check(fs.contains("not_bottom_info_bit"), "declares field not_bottom_info_bit");
        check(fs.contains("ref"), "declares field ref");
        check(fs.contains("refUninit"), "declares field refUninit");
        check(fs.contains("ref_bit"), "declares field ref_bit");
        check(fs.contains("ref_conflict"), "declares field ref_conflict");
        check(fs.contains("ref_data_mask"), "declares field ref_data_mask");
        check(fs.contains("ref_not_lock_bit"), "declares field ref_not_lock_bit");
        check(fs.contains("ref_slot_bit"), "declares field ref_slot_bit");
        check(fs.contains("ref_value"), "declares field ref_value");
        check(fs.contains("top"), "declares field top");
        check(fs.contains("top_info_bit"), "declares field top_info_bit");
        check(fs.contains("uninit"), "declares field uninit");
        check(fs.contains("uninit_bit"), "declares field uninit_bit");
        check(fs.contains("uninit_value"), "declares field uninit_value");
        check(fs.contains("val_bit"), "declares field val_bit");
        check(fs.contains("val_value"), "declares field val_value");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
