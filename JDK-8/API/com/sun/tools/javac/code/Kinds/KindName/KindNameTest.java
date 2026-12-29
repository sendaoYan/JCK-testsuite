/*
 * @test
 * @summary com.sun.tools.javac.code.Kinds.KindName conformance: hierarchy and declared members via reflection.
 * @run main KindNameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class KindNameTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Kinds$KindName");
        check(c.getName().equals("com.sun.tools.javac.code.Kinds$KindName"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.api.Formattable"), "implements com.sun.tools.javac.api.Formattable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANNOTATION"), "declares field ANNOTATION");
        check(fs.contains("BOUND"), "declares field BOUND");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("CONSTRUCTOR"), "declares field CONSTRUCTOR");
        check(fs.contains("ENUM"), "declares field ENUM");
        check(fs.contains("INSTANCE_INIT"), "declares field INSTANCE_INIT");
        check(fs.contains("INTERFACE"), "declares field INTERFACE");
        check(fs.contains("METHOD"), "declares field METHOD");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("STATIC"), "declares field STATIC");
        check(fs.contains("STATIC_INIT"), "declares field STATIC_INIT");
        check(fs.contains("TYPEVAR"), "declares field TYPEVAR");
        check(fs.contains("VAL"), "declares field VAL");
        check(fs.contains("VAR"), "declares field VAR");
        check(fs.contains("name"), "declares field name");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
