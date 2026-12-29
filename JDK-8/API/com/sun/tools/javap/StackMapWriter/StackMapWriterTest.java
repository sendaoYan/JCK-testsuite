/*
 * @test
 * @summary com.sun.tools.javap.StackMapWriter conformance: hierarchy and declared members via reflection.
 * @run main StackMapWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StackMapWriterTest {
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
        Class<?> c = load("com.sun.tools.javap.StackMapWriter");
        check(c.getName().equals("com.sun.tools.javap.StackMapWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javap.InstructionDetailWriter"), "superclass com.sun.tools.javap.InstructionDetailWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("print"), "declares print");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("setStackMap"), "declares setStackMap");
        check(ms.contains("writeDetails"), "declares writeDetails");
        check(ms.contains("writeInitialDetails"), "declares writeInitialDetails");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classWriter"), "declares field classWriter");
        check(fs.contains("empty"), "declares field empty");
        check(fs.contains("map"), "declares field map");
        check(hasCtor(c, "com.sun.tools.javap.Context"), "declares ctor(com.sun.tools.javap.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
