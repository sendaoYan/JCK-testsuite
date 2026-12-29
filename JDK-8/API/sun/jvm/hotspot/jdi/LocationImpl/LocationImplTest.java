/*
 * @test
 * @summary sun.jvm.hotspot.jdi.LocationImpl conformance: hierarchy and declared members via reflection.
 * @run main LocationImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LocationImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.LocationImpl");
        check(c.getName().equals("sun.jvm.hotspot.jdi.LocationImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.MirrorImpl"), "superclass sun.jvm.hotspot.jdi.MirrorImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.Location"), "implements com.sun.jdi.Location");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addBaseLineInfo"), "declares addBaseLineInfo");
        check(ms.contains("addStratumLineInfo"), "declares addStratumLineInfo");
        check(ms.contains("codeIndex"), "declares codeIndex");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("declaringType"), "declares declaringType");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getBaseLineInfo"), "declares getBaseLineInfo");
        check(ms.contains("getLineInfo"), "declares getLineInfo");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("lineNumber"), "declares lineNumber");
        check(ms.contains("method"), "declares method");
        check(ms.contains("sourceName"), "declares sourceName");
        check(ms.contains("sourcePath"), "declares sourcePath");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseLineInfo"), "declares field baseLineInfo");
        check(fs.contains("codeIndex"), "declares field codeIndex");
        check(fs.contains("declaringType"), "declares field declaringType");
        check(fs.contains("method"), "declares field method");
        check(fs.contains("methodRef"), "declares field methodRef");
        check(fs.contains("otherLineInfo"), "declares field otherLineInfo");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "com.sun.jdi.Method", "long"), "declares ctor(com.sun.jdi.VirtualMachine,com.sun.jdi.Method,long)");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "com.sun.jdi.ReferenceType", "sun.jvm.hotspot.oops.Method", "long"), "declares ctor(com.sun.jdi.VirtualMachine,com.sun.jdi.ReferenceType,sun.jvm.hotspot.oops.Method,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
