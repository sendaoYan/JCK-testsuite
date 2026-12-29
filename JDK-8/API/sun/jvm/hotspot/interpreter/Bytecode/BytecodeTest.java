/*
 * @test
 * @summary sun.jvm.hotspot.interpreter.Bytecode conformance: hierarchy and declared members via reflection.
 * @run main BytecodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BytecodeTest {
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
        Class<?> c = load("sun.jvm.hotspot.interpreter.Bytecode");
        check(c.getName().equals("sun.jvm.hotspot.interpreter.Bytecode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("alignedOffset"), "declares alignedOffset");
        check(ms.contains("bci"), "declares bci");
        check(ms.contains("can_use_native_byte_order"), "declares can_use_native_byte_order");
        check(ms.contains("code"), "declares code");
        check(ms.contains("getBytecodeName"), "declares getBytecodeName");
        check(ms.contains("getIndexU1"), "declares getIndexU1");
        check(ms.contains("getIndexU1Cpcache"), "declares getIndexU1Cpcache");
        check(ms.contains("getIndexU2"), "declares getIndexU2");
        check(ms.contains("getIndexU2Cpcache"), "declares getIndexU2Cpcache");
        check(ms.contains("getIndexU4"), "declares getIndexU4");
        check(ms.contains("getJavaBytecodeName"), "declares getJavaBytecodeName");
        check(ms.contains("getJavaLength"), "declares getJavaLength");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("hasIndexU4"), "declares hasIndexU4");
        check(ms.contains("javaByteAt"), "declares javaByteAt");
        check(ms.contains("javaCode"), "declares javaCode");
        check(ms.contains("javaShortAt"), "declares javaShortAt");
        check(ms.contains("javaSignedWordAt"), "declares javaSignedWordAt");
        check(ms.contains("method"), "declares method");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bci"), "declares field bci");
        check(fs.contains("comma"), "declares field comma");
        check(fs.contains("jintSize"), "declares field jintSize");
        check(fs.contains("method"), "declares field method");
        check(fs.contains("spaces"), "declares field spaces");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Method", "int"), "declares ctor(sun.jvm.hotspot.oops.Method,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
