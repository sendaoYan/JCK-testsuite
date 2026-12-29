/*
 * @test
 * @summary sun.jvm.hotspot.debugger.cdbg.basic.BasicEnumType conformance: hierarchy and declared members via reflection.
 * @run main BasicEnumTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicEnumTypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.cdbg.basic.BasicEnumType");
        check(c.getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicEnumType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicIntType"), "superclass sun.jvm.hotspot.debugger.cdbg.basic.BasicIntType");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.EnumType"), "implements sun.jvm.hotspot.debugger.cdbg.EnumType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addEnum"), "declares addEnum");
        check(ms.contains("asEnum"), "declares asEnum");
        check(ms.contains("createCVVariant"), "declares createCVVariant");
        check(ms.contains("enumNameForValue"), "declares enumNameForValue");
        check(ms.contains("getEnumName"), "declares getEnumName");
        check(ms.contains("getEnumValue"), "declares getEnumValue");
        check(ms.contains("getNumEnumerates"), "declares getNumEnumerates");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("isUnsigned"), "declares isUnsigned");
        check(ms.contains("iterateObject"), "declares iterateObject");
        check(ms.contains("resolveTypes"), "declares resolveTypes");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("enums"), "declares field enums");
        check(fs.contains("underlyingType"), "declares field underlyingType");
        check(hasCtor(c, "java.lang.String", "sun.jvm.hotspot.debugger.cdbg.Type"), "declares ctor(java.lang.String,sun.jvm.hotspot.debugger.cdbg.Type)");
        check(hasCtor(c, "java.lang.String", "sun.jvm.hotspot.debugger.cdbg.Type", "int"), "declares ctor(java.lang.String,sun.jvm.hotspot.debugger.cdbg.Type,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
