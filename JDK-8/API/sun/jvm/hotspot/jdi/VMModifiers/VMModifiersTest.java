/*
 * @test
 * @summary sun.jvm.hotspot.jdi.VMModifiers conformance: hierarchy and declared members via reflection.
 * @run main VMModifiersTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VMModifiersTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.VMModifiers");
        check(c.getName().equals("sun.jvm.hotspot.jdi.VMModifiers"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.runtime.ClassConstants"), "implements sun.jvm.hotspot.runtime.ClassConstants");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSTRACT"), "declares field ABSTRACT");
        check(fs.contains("BRIDGE"), "declares field BRIDGE");
        check(fs.contains("FINAL"), "declares field FINAL");
        check(fs.contains("INTERFACE"), "declares field INTERFACE");
        check(fs.contains("IS_ENUM_CONSTANT"), "declares field IS_ENUM_CONSTANT");
        check(fs.contains("NATIVE"), "declares field NATIVE");
        check(fs.contains("PRIVATE"), "declares field PRIVATE");
        check(fs.contains("PROTECTED"), "declares field PROTECTED");
        check(fs.contains("PUBLIC"), "declares field PUBLIC");
        check(fs.contains("STATIC"), "declares field STATIC");
        check(fs.contains("SYNCHRONIZED"), "declares field SYNCHRONIZED");
        check(fs.contains("SYNTHETIC"), "declares field SYNTHETIC");
        check(fs.contains("TRANSIENT"), "declares field TRANSIENT");
        check(fs.contains("VARARGS"), "declares field VARARGS");
        check(fs.contains("VOLATILE"), "declares field VOLATILE");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
