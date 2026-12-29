/*
 * @test
 * @summary sun.tools.javac.Main conformance: hierarchy and declared members via reflection.
 * @run main MainTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MainTest {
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
        Class<?> c = load("sun.tools.javac.Main");
        check(c.getName().equals("sun.tools.javac.Main"), "binary name");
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
        check(ms.contains("compilationPerformedSuccessfully"), "declares compilationPerformedSuccessfully");
        check(ms.contains("compilationReportedErrors"), "declares compilationReportedErrors");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("error"), "declares error");
        check(ms.contains("getExitStatus"), "declares getExitStatus");
        check(ms.contains("getText"), "declares getText");
        check(ms.contains("initResource"), "declares initResource");
        check(ms.contains("main"), "declares main");
        check(ms.contains("output"), "declares output");
        check(ms.contains("usage_error"), "declares usage_error");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EXIT_ABNORMAL"), "declares field EXIT_ABNORMAL");
        check(fs.contains("EXIT_CMDERR"), "declares field EXIT_CMDERR");
        check(fs.contains("EXIT_ERROR"), "declares field EXIT_ERROR");
        check(fs.contains("EXIT_OK"), "declares field EXIT_OK");
        check(fs.contains("EXIT_SYSERR"), "declares field EXIT_SYSERR");
        check(fs.contains("exitStatus"), "declares field exitStatus");
        check(fs.contains("majorVersions"), "declares field majorVersions");
        check(fs.contains("messageRB"), "declares field messageRB");
        check(fs.contains("minorVersions"), "declares field minorVersions");
        check(fs.contains("out"), "declares field out");
        check(fs.contains("program"), "declares field program");
        check(fs.contains("releases"), "declares field releases");
        check(hasCtor(c, "java.io.OutputStream", "java.lang.String"), "declares ctor(java.io.OutputStream,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
