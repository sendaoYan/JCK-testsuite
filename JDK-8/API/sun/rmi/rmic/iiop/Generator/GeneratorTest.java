/*
 * @test
 * @summary sun.rmi.rmic.iiop.Generator conformance: hierarchy and declared members via reflection.
 * @run main GeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GeneratorTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.Generator");
        check(c.getName().equals("sun.rmi.rmic.iiop.Generator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.rmi.rmic.Generator"), "implements sun.rmi.rmic.Generator");
        check(in.contains("sun.rmi.rmic.iiop.Constants"), "implements sun.rmi.rmic.iiop.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("compileJavaSourceFile"), "declares compileJavaSourceFile");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generateOutputFiles"), "declares generateOutputFiles");
        check(ms.contains("getFileFor"), "declares getFileFor");
        check(ms.contains("getFileNameExtensionFor"), "declares getFileNameExtensionFor");
        check(ms.contains("getOutputId"), "declares getOutputId");
        check(ms.contains("getOutputTypesFor"), "declares getOutputTypesFor");
        check(ms.contains("getTopType"), "declares getTopType");
        check(ms.contains("newInstance"), "declares newInstance");
        check(ms.contains("parseArgs"), "declares parseArgs");
        check(ms.contains("parseNonConforming"), "declares parseNonConforming");
        check(ms.contains("requireNewInstance"), "declares requireNewInstance");
        check(ms.contains("requiresGeneration"), "declares requiresGeneration");
        check(ms.contains("writeOutputFor"), "declares writeOutputFor");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("alwaysGenerate"), "declares field alwaysGenerate");
        check(fs.contains("contextStack"), "declares field contextStack");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("idl"), "declares field idl");
        check(fs.contains("trace"), "declares field trace");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
