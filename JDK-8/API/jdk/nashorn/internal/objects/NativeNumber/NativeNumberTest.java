/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeNumber conformance: hierarchy and declared members via reflection.
 * @run main NativeNumberTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeNumberTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeNumber");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeNumber"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("constructor"), "declares constructor");
        check(ms.contains("doubleValue"), "declares doubleValue");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("fixExponent"), "declares fixExponent");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getNumberValue"), "declares getNumberValue");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("lookupPrimitive"), "declares lookupPrimitive");
        check(ms.contains("protoFilter"), "declares protoFilter");
        check(ms.contains("safeToString"), "declares safeToString");
        check(ms.contains("toExponential"), "declares toExponential");
        check(ms.contains("toFixed"), "declares toFixed");
        check(ms.contains("toLocaleString"), "declares toLocaleString");
        check(ms.contains("toPrecision"), "declares toPrecision");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("wrapFilter"), "declares wrapFilter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("MAX_VALUE"), "declares field MAX_VALUE");
        check(fs.contains("MIN_VALUE"), "declares field MIN_VALUE");
        check(fs.contains("NEGATIVE_INFINITY"), "declares field NEGATIVE_INFINITY");
        check(fs.contains("NaN"), "declares field NaN");
        check(fs.contains("POSITIVE_INFINITY"), "declares field POSITIVE_INFINITY");
        check(fs.contains("PROTOFILTER"), "declares field PROTOFILTER");
        check(fs.contains("WRAPFILTER"), "declares field WRAPFILTER");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "double"), "declares ctor(double)");
        check(hasCtor(c, "double", "jdk.nashorn.internal.objects.Global"), "declares ctor(double,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "double", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.PropertyMap"), "declares ctor(double,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.PropertyMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
