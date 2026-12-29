/*
 * @test
 * @summary sun.jvm.hotspot.debugger.cdbg.basic.BasicBitType conformance: hierarchy and declared members via reflection.
 * @run main BasicBitTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicBitTypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.cdbg.basic.BasicBitType");
        check(c.getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicBitType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicIntType"), "superclass sun.jvm.hotspot.debugger.cdbg.basic.BasicIntType");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.BitType"), "implements sun.jvm.hotspot.debugger.cdbg.BitType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asBit"), "declares asBit");
        check(ms.contains("createCVVariant"), "declares createCVVariant");
        check(ms.contains("getOffset"), "declares getOffset");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getSizeInBits"), "declares getSizeInBits");
        check(ms.contains("highBit"), "declares highBit");
        check(ms.contains("isUnsigned"), "declares isUnsigned");
        check(ms.contains("iterateObject"), "declares iterateObject");
        check(ms.contains("maskFor"), "declares maskFor");
        check(ms.contains("resolveTypes"), "declares resolveTypes");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("offset"), "declares field offset");
        check(fs.contains("sizeInBits"), "declares field sizeInBits");
        check(fs.contains("underlyingType"), "declares field underlyingType");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.cdbg.Type", "int", "int"), "declares ctor(sun.jvm.hotspot.debugger.cdbg.Type,int,int)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.cdbg.Type", "int", "int", "int"), "declares ctor(sun.jvm.hotspot.debugger.cdbg.Type,int,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
