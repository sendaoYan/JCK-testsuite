/*
 * @test
 * @summary com.sun.tools.javadoc.Start conformance: hierarchy and declared members via reflection.
 * @run main StartTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StartTest {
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
        Class<?> c = load("com.sun.tools.javadoc.Start");
        check(c.getName().equals("com.sun.tools.javadoc.Start"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javadoc.ToolOption$Helper"), "superclass com.sun.tools.javadoc.ToolOption$Helper");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("Xusage"), "declares Xusage");
        check(ms.contains("begin"), "declares begin");
        check(ms.contains("exit"), "declares exit");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("oneArg"), "declares oneArg");
        check(ms.contains("parseAndExecute"), "declares parseAndExecute");
        check(ms.contains("setDocletInvoker"), "declares setDocletInvoker");
        check(ms.contains("setOption"), "declares setOption");
        check(ms.contains("usage"), "declares usage");
        check(ms.contains("usageError"), "declares usageError");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("apiMode"), "declares field apiMode");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("defaultDocletClassName"), "declares field defaultDocletClassName");
        check(fs.contains("defaultFilter"), "declares field defaultFilter");
        check(fs.contains("docletInvoker"), "declares field docletInvoker");
        check(fs.contains("docletParentClassLoader"), "declares field docletParentClassLoader");
        check(fs.contains("javadocName"), "declares field javadocName");
        check(fs.contains("messager"), "declares field messager");
        check(fs.contains("standardDocletClassName"), "declares field standardDocletClassName");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        check(hasCtor(c, "java.lang.ClassLoader"), "declares ctor(java.lang.ClassLoader)");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.io.PrintWriter", "java.io.PrintWriter", "java.io.PrintWriter", "java.lang.String"), "declares ctor(java.lang.String,java.io.PrintWriter,java.io.PrintWriter,java.io.PrintWriter,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.io.PrintWriter", "java.io.PrintWriter", "java.io.PrintWriter", "java.lang.String", "java.lang.ClassLoader"), "declares ctor(java.lang.String,java.io.PrintWriter,java.io.PrintWriter,java.io.PrintWriter,java.lang.String,java.lang.ClassLoader)");
        check(hasCtor(c, "java.lang.String", "java.lang.ClassLoader"), "declares ctor(java.lang.String,java.lang.ClassLoader)");
        check(hasCtor(c, "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "java.lang.ClassLoader"), "declares ctor(java.lang.String,java.lang.String,java.lang.ClassLoader)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
