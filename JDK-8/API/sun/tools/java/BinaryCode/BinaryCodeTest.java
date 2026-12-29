/*
 * @test
 * @summary sun.tools.java.BinaryCode conformance: hierarchy and declared members via reflection.
 * @run main BinaryCodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BinaryCodeTest {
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
        Class<?> c = load("sun.tools.java.BinaryCode");
        check(c.getName().equals("sun.tools.java.BinaryCode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAttributes"), "declares getAttributes");
        check(ms.contains("getCode"), "declares getCode");
        check(ms.contains("getExceptionHandlers"), "declares getExceptionHandlers");
        check(ms.contains("getMaxLocals"), "declares getMaxLocals");
        check(ms.contains("getMaxStack"), "declares getMaxStack");
        check(ms.contains("load"), "declares load");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("atts"), "declares field atts");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("cpool"), "declares field cpool");
        check(fs.contains("exceptionHandlers"), "declares field exceptionHandlers");
        check(fs.contains("maxLocals"), "declares field maxLocals");
        check(fs.contains("maxStack"), "declares field maxStack");
        check(hasCtor(c, "[B", "sun.tools.java.BinaryConstantPool", "sun.tools.java.Environment"), "declares ctor([B,sun.tools.java.BinaryConstantPool,sun.tools.java.Environment)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
