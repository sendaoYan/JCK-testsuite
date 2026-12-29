/*
 * @test
 * @summary jdk.nashorn.internal.runtime.NumberToString conformance: hierarchy and declared members via reflection.
 * @run main NumberToStringTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NumberToStringTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.NumberToString");
        check(c.getName().equals("jdk.nashorn.internal.runtime.NumberToString"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bigPowerOf5"), "declares bigPowerOf5");
        check(ms.contains("constructPowerOf5And2"), "declares constructPowerOf5And2");
        check(ms.contains("countSignificantBits"), "declares countSignificantBits");
        check(ms.contains("multiplyPowerOf5And2"), "declares multiplyPowerOf5And2");
        check(ms.contains("roundup"), "declares roundup");
        check(ms.contains("stringFor"), "declares stringFor");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("decimalExponent"), "declares field decimalExponent");
        check(fs.contains("digits"), "declares field digits");
        check(fs.contains("expBias"), "declares field expBias");
        check(fs.contains("expMask"), "declares field expMask");
        check(fs.contains("expOne"), "declares field expOne");
        check(fs.contains("expShift"), "declares field expShift");
        check(fs.contains("fractHOB"), "declares field fractHOB");
        check(fs.contains("fractMask"), "declares field fractMask");
        check(fs.contains("infinityDigits"), "declares field infinityDigits");
        check(fs.contains("isNaN"), "declares field isNaN");
        check(fs.contains("isNegative"), "declares field isNegative");
        check(fs.contains("maxSmallBinExp"), "declares field maxSmallBinExp");
        check(fs.contains("minSmallBinExp"), "declares field minSmallBinExp");
        check(fs.contains("nBitsPowerOf5"), "declares field nBitsPowerOf5");
        check(fs.contains("nDigits"), "declares field nDigits");
        check(fs.contains("nanDigits"), "declares field nanDigits");
        check(fs.contains("powerOf5Cache"), "declares field powerOf5Cache");
        check(fs.contains("powersOf5"), "declares field powersOf5");
        check(fs.contains("zeroes"), "declares field zeroes");
        check(hasCtor(c, "double"), "declares ctor(double)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
