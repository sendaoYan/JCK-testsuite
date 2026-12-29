/*
 * @test
 * @summary sun.jvm.hotspot.runtime.PerfDataEntry conformance: hierarchy and declared members via reflection.
 * @run main PerfDataEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PerfDataEntryTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.PerfDataEntry");
        check(c.getName().equals("sun.jvm.hotspot.runtime.PerfDataEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("booleanArrayValue"), "declares booleanArrayValue");
        check(ms.contains("booleanValue"), "declares booleanValue");
        check(ms.contains("byteArrayValue"), "declares byteArrayValue");
        check(ms.contains("byteValue"), "declares byteValue");
        check(ms.contains("charArrayValue"), "declares charArrayValue");
        check(ms.contains("charValue"), "declares charValue");
        check(ms.contains("dataOffset"), "declares dataOffset");
        check(ms.contains("dataType"), "declares dataType");
        check(ms.contains("dataUnits"), "declares dataUnits");
        check(ms.contains("dataVariability"), "declares dataVariability");
        check(ms.contains("doubleArrayValue"), "declares doubleArrayValue");
        check(ms.contains("doubleValue"), "declares doubleValue");
        check(ms.contains("entryLength"), "declares entryLength");
        check(ms.contains("flags"), "declares flags");
        check(ms.contains("floatArrayValue"), "declares floatArrayValue");
        check(ms.contains("floatValue"), "declares floatValue");
        check(ms.contains("getHeap"), "declares getHeap");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("intArrayValue"), "declares intArrayValue");
        check(ms.contains("intValue"), "declares intValue");
        check(ms.contains("longArrayValue"), "declares longArrayValue");
        check(ms.contains("longValue"), "declares longValue");
        check(ms.contains("name"), "declares name");
        check(ms.contains("nameOffset"), "declares nameOffset");
        check(ms.contains("shortArrayValue"), "declares shortArrayValue");
        check(ms.contains("shortValue"), "declares shortValue");
        check(ms.contains("supported"), "declares supported");
        check(ms.contains("valueAsString"), "declares valueAsString");
        check(ms.contains("vectorLength"), "declares vectorLength");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("dataOffsetField"), "declares field dataOffsetField");
        check(fs.contains("dataTypeField"), "declares field dataTypeField");
        check(fs.contains("dataUnitsField"), "declares field dataUnitsField");
        check(fs.contains("dataVariabilityField"), "declares field dataVariabilityField");
        check(fs.contains("entryLengthField"), "declares field entryLengthField");
        check(fs.contains("flagsField"), "declares field flagsField");
        check(fs.contains("nameOffsetField"), "declares field nameOffsetField");
        check(fs.contains("vectorLengthField"), "declares field vectorLengthField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
