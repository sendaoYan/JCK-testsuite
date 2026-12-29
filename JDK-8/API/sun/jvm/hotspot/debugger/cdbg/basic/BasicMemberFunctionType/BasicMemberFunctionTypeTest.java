/*
 * @test
 * @summary sun.jvm.hotspot.debugger.cdbg.basic.BasicMemberFunctionType conformance: hierarchy and declared members via reflection.
 * @run main BasicMemberFunctionTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicMemberFunctionTypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.cdbg.basic.BasicMemberFunctionType");
        check(c.getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicMemberFunctionType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicFunctionType"), "superclass sun.jvm.hotspot.debugger.cdbg.basic.BasicFunctionType");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.MemberFunctionType"), "implements sun.jvm.hotspot.debugger.cdbg.MemberFunctionType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asMemberFunction"), "declares asMemberFunction");
        check(ms.contains("createCVVariant"), "declares createCVVariant");
        check(ms.contains("getContainingClass"), "declares getContainingClass");
        check(ms.contains("getThisAdjust"), "declares getThisAdjust");
        check(ms.contains("getThisType"), "declares getThisType");
        check(ms.contains("iterateObject"), "declares iterateObject");
        check(ms.contains("resolveTypes"), "declares resolveTypes");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("containingClass"), "declares field containingClass");
        check(fs.contains("thisAdjust"), "declares field thisAdjust");
        check(fs.contains("thisType"), "declares field thisType");
        check(hasCtor(c, "java.lang.String", "int", "sun.jvm.hotspot.debugger.cdbg.Type", "sun.jvm.hotspot.debugger.cdbg.Type", "sun.jvm.hotspot.debugger.cdbg.Type", "long"), "declares ctor(java.lang.String,int,sun.jvm.hotspot.debugger.cdbg.Type,sun.jvm.hotspot.debugger.cdbg.Type,sun.jvm.hotspot.debugger.cdbg.Type,long)");
        check(hasCtor(c, "java.lang.String", "int", "sun.jvm.hotspot.debugger.cdbg.Type", "sun.jvm.hotspot.debugger.cdbg.Type", "sun.jvm.hotspot.debugger.cdbg.Type", "long", "int"), "declares ctor(java.lang.String,int,sun.jvm.hotspot.debugger.cdbg.Type,sun.jvm.hotspot.debugger.cdbg.Type,sun.jvm.hotspot.debugger.cdbg.Type,long,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
