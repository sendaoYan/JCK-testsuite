/*
 * @test
 * @summary sun.jvm.hotspot.ui.HighPrecisionJScrollBar conformance: hierarchy and declared members via reflection.
 * @run main HighPrecisionJScrollBarTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HighPrecisionJScrollBarTest {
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
        Class<?> c = load("sun.jvm.hotspot.ui.HighPrecisionJScrollBar");
        check(c.getName().equals("sun.jvm.hotspot.ui.HighPrecisionJScrollBar"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.swing.JScrollBar"), "superclass javax.swing.JScrollBar");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addChangeListener"), "declares addChangeListener");
        check(ms.contains("beginUpdate"), "declares beginUpdate");
        check(ms.contains("endUpdate"), "declares endUpdate");
        check(ms.contains("fireStateChanged"), "declares fireStateChanged");
        check(ms.contains("getBlockIncrementHP"), "declares getBlockIncrementHP");
        check(ms.contains("getMaximumHP"), "declares getMaximumHP");
        check(ms.contains("getMinimumHP"), "declares getMinimumHP");
        check(ms.contains("getScaleFactor"), "declares getScaleFactor");
        check(ms.contains("getUnitIncrementHP"), "declares getUnitIncrementHP");
        check(ms.contains("getValueHP"), "declares getValueHP");
        check(ms.contains("getVisibleAmountHP"), "declares getVisibleAmountHP");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("installListener"), "declares installListener");
        check(ms.contains("main"), "declares main");
        check(ms.contains("pageDownOrRight"), "declares pageDownOrRight");
        check(ms.contains("pageUpOrLeft"), "declares pageUpOrLeft");
        check(ms.contains("removeChangeListener"), "declares removeChangeListener");
        check(ms.contains("scaleToHP"), "declares scaleToHP");
        check(ms.contains("scaleToUnderlying"), "declares scaleToUnderlying");
        check(ms.contains("scrollDownOrRight"), "declares scrollDownOrRight");
        check(ms.contains("scrollUpOrLeft"), "declares scrollUpOrLeft");
        check(ms.contains("setBlockIncrementHP"), "declares setBlockIncrementHP");
        check(ms.contains("setMaximumHP"), "declares setMaximumHP");
        check(ms.contains("setMinimumHP"), "declares setMinimumHP");
        check(ms.contains("setRange"), "declares setRange");
        check(ms.contains("setUnitIncrementHP"), "declares setUnitIncrementHP");
        check(ms.contains("setValueHP"), "declares setValueHP");
        check(ms.contains("setVisibleAmountHP"), "declares setVisibleAmountHP");
        check(ms.contains("toHPRange"), "declares toHPRange");
        check(ms.contains("toUnderlyingRange"), "declares toUnderlyingRange");
        check(ms.contains("updateScrollBarValues"), "declares updateScrollBarValues");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BIG_RANGE"), "declares field BIG_RANGE");
        check(fs.contains("BLOCK_INCREMENT"), "declares field BLOCK_INCREMENT");
        check(fs.contains("MAXIMUM"), "declares field MAXIMUM");
        check(fs.contains("MINIMUM"), "declares field MINIMUM");
        check(fs.contains("SCALE"), "declares field SCALE");
        check(fs.contains("UNIT_INCREMENT"), "declares field UNIT_INCREMENT");
        check(fs.contains("blockIncrementHP"), "declares field blockIncrementHP");
        check(fs.contains("changeListeners"), "declares field changeListeners");
        check(fs.contains("down"), "declares field down");
        check(fs.contains("lastValueSeen"), "declares field lastValueSeen");
        check(fs.contains("maximumHP"), "declares field maximumHP");
        check(fs.contains("minimumHP"), "declares field minimumHP");
        check(fs.contains("rangeHP"), "declares field rangeHP");
        check(fs.contains("scaleFactor"), "declares field scaleFactor");
        check(fs.contains("unitIncrementHP"), "declares field unitIncrementHP");
        check(fs.contains("updating"), "declares field updating");
        check(fs.contains("valueHP"), "declares field valueHP");
        check(fs.contains("visibleHP"), "declares field visibleHP");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "int"), "declares ctor(int)");
        check(hasCtor(c, "int", "java.math.BigInteger", "java.math.BigInteger", "java.math.BigInteger"), "declares ctor(int,java.math.BigInteger,java.math.BigInteger,java.math.BigInteger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
