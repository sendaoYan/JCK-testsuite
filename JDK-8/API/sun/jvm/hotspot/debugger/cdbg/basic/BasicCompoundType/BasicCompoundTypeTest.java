/*
 * @test
 * @summary sun.jvm.hotspot.debugger.cdbg.basic.BasicCompoundType conformance: hierarchy and declared members via reflection.
 * @run main BasicCompoundTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicCompoundTypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.cdbg.basic.BasicCompoundType");
        check(c.getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicCompoundType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicType"), "superclass sun.jvm.hotspot.debugger.cdbg.basic.BasicType");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.CompoundType"), "implements sun.jvm.hotspot.debugger.cdbg.CompoundType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addBaseClass"), "declares addBaseClass");
        check(ms.contains("addField"), "declares addField");
        check(ms.contains("asCompound"), "declares asCompound");
        check(ms.contains("createCVVariant"), "declares createCVVariant");
        check(ms.contains("getBaseClass"), "declares getBaseClass");
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("getNumBaseClasses"), "declares getNumBaseClasses");
        check(ms.contains("getNumFields"), "declares getNumFields");
        check(ms.contains("isClass"), "declares isClass");
        check(ms.contains("isStruct"), "declares isStruct");
        check(ms.contains("isUnion"), "declares isUnion");
        check(ms.contains("iterateObject"), "declares iterateObject");
        check(ms.contains("resolveTypes"), "declares resolveTypes");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseClasses"), "declares field baseClasses");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("kind"), "declares field kind");
        check(hasCtor(c, "java.lang.String", "int", "sun.jvm.hotspot.debugger.cdbg.basic.CompoundTypeKind"), "declares ctor(java.lang.String,int,sun.jvm.hotspot.debugger.cdbg.basic.CompoundTypeKind)");
        check(hasCtor(c, "java.lang.String", "int", "sun.jvm.hotspot.debugger.cdbg.basic.CompoundTypeKind", "int"), "declares ctor(java.lang.String,int,sun.jvm.hotspot.debugger.cdbg.basic.CompoundTypeKind,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
