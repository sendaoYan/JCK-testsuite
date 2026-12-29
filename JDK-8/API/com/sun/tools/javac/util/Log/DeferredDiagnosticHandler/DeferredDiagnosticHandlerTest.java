/*
 * @test
 * @summary com.sun.tools.javac.util.Log.DeferredDiagnosticHandler conformance: hierarchy and declared members via reflection.
 * @run main DeferredDiagnosticHandlerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DeferredDiagnosticHandlerTest {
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
        Class<?> c = load("com.sun.tools.javac.util.Log$DeferredDiagnosticHandler");
        check(c.getName().equals("com.sun.tools.javac.util.Log$DeferredDiagnosticHandler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.util.Log$DiagnosticHandler"), "superclass com.sun.tools.javac.util.Log$DiagnosticHandler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getDiagnostics"), "declares getDiagnostics");
        check(ms.contains("report"), "declares report");
        check(ms.contains("reportDeferredDiagnostics"), "declares reportDeferredDiagnostics");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("deferred"), "declares field deferred");
        check(fs.contains("filter"), "declares field filter");
        check(hasCtor(c, "com.sun.tools.javac.util.Log"), "declares ctor(com.sun.tools.javac.util.Log)");
        check(hasCtor(c, "com.sun.tools.javac.util.Log", "com.sun.tools.javac.util.Filter"), "declares ctor(com.sun.tools.javac.util.Log,com.sun.tools.javac.util.Filter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
