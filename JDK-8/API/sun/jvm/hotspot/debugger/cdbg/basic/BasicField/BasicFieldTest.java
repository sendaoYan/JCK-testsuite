/*
 * @test
 * @summary sun.jvm.hotspot.debugger.cdbg.basic.BasicField conformance: hierarchy and declared members via reflection.
 * @run main BasicFieldTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicFieldTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.cdbg.basic.BasicField");
        check(c.getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicField"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.Field"), "implements sun.jvm.hotspot.debugger.cdbg.Field");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAccessControl"), "declares getAccessControl");
        check(ms.contains("getAddress"), "declares getAddress");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getOffset"), "declares getOffset");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("resolveTypes"), "declares resolveTypes");
        check(ms.contains("setAddress"), "declares setAddress");
        check(ms.contains("setOffset"), "declares setOffset");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("accessControl"), "declares field accessControl");
        check(fs.contains("address"), "declares field address");
        check(fs.contains("isStatic"), "declares field isStatic");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("offset"), "declares field offset");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "java.lang.String", "sun.jvm.hotspot.debugger.cdbg.Type", "int", "boolean"), "declares ctor(java.lang.String,sun.jvm.hotspot.debugger.cdbg.Type,int,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
