/*
 * @test
 * @summary com.sun.codemodel.internal.JMods conformance: hierarchy and declared members via reflection.
 * @run main JModsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JModsTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JMods");
        check(c.getName().equals("com.sun.codemodel.internal.JMods"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JGenerable"), "implements com.sun.codemodel.internal.JGenerable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("check"), "declares check");
        check(ms.contains("forClass"), "declares forClass");
        check(ms.contains("forField"), "declares forField");
        check(ms.contains("forInterface"), "declares forInterface");
        check(ms.contains("forMethod"), "declares forMethod");
        check(ms.contains("forVar"), "declares forVar");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isNative"), "declares isNative");
        check(ms.contains("isSynchronized"), "declares isSynchronized");
        check(ms.contains("setFinal"), "declares setFinal");
        check(ms.contains("setFlag"), "declares setFlag");
        check(ms.contains("setPrivate"), "declares setPrivate");
        check(ms.contains("setProtected"), "declares setProtected");
        check(ms.contains("setPublic"), "declares setPublic");
        check(ms.contains("setSynchronized"), "declares setSynchronized");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("FIELD"), "declares field FIELD");
        check(fs.contains("INTERFACE"), "declares field INTERFACE");
        check(fs.contains("METHOD"), "declares field METHOD");
        check(fs.contains("VAR"), "declares field VAR");
        check(fs.contains("mods"), "declares field mods");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
