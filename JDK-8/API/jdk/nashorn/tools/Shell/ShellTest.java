/*
 * @test
 * @summary jdk.nashorn.tools.Shell conformance: hierarchy and declared members via reflection.
 * @run main ShellTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ShellTest {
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
        Class<?> c = load("jdk.nashorn.tools.Shell");
        check(c.getName().equals("jdk.nashorn.tools.Shell"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("compileScripts"), "declares compileScripts");
        check(ms.contains("main"), "declares main");
        check(ms.contains("makeContext"), "declares makeContext");
        check(ms.contains("preprocessArgs"), "declares preprocessArgs");
        check(ms.contains("readEvalPrint"), "declares readEvalPrint");
        check(ms.contains("run"), "declares run");
        check(ms.contains("runFXScripts"), "declares runFXScripts");
        check(ms.contains("runScripts"), "declares runScripts");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("COMMANDLINE_ERROR"), "declares field COMMANDLINE_ERROR");
        check(fs.contains("COMPILATION_ERROR"), "declares field COMPILATION_ERROR");
        check(fs.contains("INTERNAL_ERROR"), "declares field INTERNAL_ERROR");
        check(fs.contains("IO_ERROR"), "declares field IO_ERROR");
        check(fs.contains("MESSAGE_RESOURCE"), "declares field MESSAGE_RESOURCE");
        check(fs.contains("RUNTIME_ERROR"), "declares field RUNTIME_ERROR");
        check(fs.contains("SUCCESS"), "declares field SUCCESS");
        check(fs.contains("bundle"), "declares field bundle");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
