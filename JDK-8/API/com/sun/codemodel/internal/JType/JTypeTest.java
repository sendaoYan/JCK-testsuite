/*
 * @test
 * @summary com.sun.codemodel.internal.JType conformance: hierarchy and declared members via reflection.
 * @run main JTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JTypeTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JType");
        check(c.getName().equals("com.sun.codemodel.internal.JType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JGenerable"), "implements com.sun.codemodel.internal.JGenerable");
        check(in.contains("java.lang.Comparable"), "implements java.lang.Comparable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("array"), "declares array");
        check(ms.contains("binaryName"), "declares binaryName");
        check(ms.contains("boxify"), "declares boxify");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("elementType"), "declares elementType");
        check(ms.contains("erasure"), "declares erasure");
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isReference"), "declares isReference");
        check(ms.contains("name"), "declares name");
        check(ms.contains("owner"), "declares owner");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("unboxify"), "declares unboxify");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
