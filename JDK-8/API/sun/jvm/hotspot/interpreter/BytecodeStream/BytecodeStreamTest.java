/*
 * @test
 * @summary sun.jvm.hotspot.interpreter.BytecodeStream conformance: hierarchy and declared members via reflection.
 * @run main BytecodeStreamTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BytecodeStreamTest {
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
        Class<?> c = load("sun.jvm.hotspot.interpreter.BytecodeStream");
        check(c.getName().equals("sun.jvm.hotspot.interpreter.BytecodeStream"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bci"), "declares bci");
        check(ms.contains("code"), "declares code");
        check(ms.contains("codeAt"), "declares codeAt");
        check(ms.contains("dest"), "declares dest");
        check(ms.contains("dest_w"), "declares dest_w");
        check(ms.contains("endBCI"), "declares endBCI");
        check(ms.contains("getIndex"), "declares getIndex");
        check(ms.contains("getIndexU1"), "declares getIndexU1");
        check(ms.contains("getIndexU1Cpcache"), "declares getIndexU1Cpcache");
        check(ms.contains("getIndexU2"), "declares getIndexU2");
        check(ms.contains("getIndexU2Cpcache"), "declares getIndexU2Cpcache");
        check(ms.contains("getIndexU4"), "declares getIndexU4");
        check(ms.contains("hasIndexU4"), "declares hasIndexU4");
        check(ms.contains("isActiveBreakpoint"), "declares isActiveBreakpoint");
        check(ms.contains("isLastBytecode"), "declares isLastBytecode");
        check(ms.contains("isWide"), "declares isWide");
        check(ms.contains("method"), "declares method");
        check(ms.contains("next"), "declares next");
        check(ms.contains("nextBCI"), "declares nextBCI");
        check(ms.contains("setInterval"), "declares setInterval");
        check(ms.contains("setNextBCI"), "declares setNextBCI");
        check(ms.contains("setStart"), "declares setStart");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_bci"), "declares field _bci");
        check(fs.contains("_code"), "declares field _code");
        check(fs.contains("_end_bci"), "declares field _end_bci");
        check(fs.contains("_is_wide"), "declares field _is_wide");
        check(fs.contains("_method"), "declares field _method");
        check(fs.contains("_next_bci"), "declares field _next_bci");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Method"), "declares ctor(sun.jvm.hotspot.oops.Method)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
