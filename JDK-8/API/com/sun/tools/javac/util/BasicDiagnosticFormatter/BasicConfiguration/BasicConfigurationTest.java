/*
 * @test
 * @summary com.sun.tools.javac.util.BasicDiagnosticFormatter.BasicConfiguration conformance: hierarchy and declared members via reflection.
 * @run main BasicConfigurationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicConfigurationTest {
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
        Class<?> c = load("com.sun.tools.javac.util.BasicDiagnosticFormatter$BasicConfiguration");
        check(c.getName().equals("com.sun.tools.javac.util.BasicDiagnosticFormatter$BasicConfiguration"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.util.AbstractDiagnosticFormatter$SimpleConfiguration"), "superclass com.sun.tools.javac.util.AbstractDiagnosticFormatter$SimpleConfiguration");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getFormat"), "declares getFormat");
        check(ms.contains("getIndentation"), "declares getIndentation");
        check(ms.contains("getSourcePosition"), "declares getSourcePosition");
        check(ms.contains("initFormat"), "declares initFormat");
        check(ms.contains("initFormats"), "declares initFormats");
        check(ms.contains("initIndentation"), "declares initIndentation");
        check(ms.contains("initOldFormat"), "declares initOldFormat");
        check(ms.contains("setFormat"), "declares setFormat");
        check(ms.contains("setIndentation"), "declares setIndentation");
        check(ms.contains("setSourcePosition"), "declares setSourcePosition");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("availableFormats"), "declares field availableFormats");
        check(fs.contains("indentationLevels"), "declares field indentationLevels");
        check(fs.contains("sourcePosition"), "declares field sourcePosition");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.javac.util.Options"), "declares ctor(com.sun.tools.javac.util.Options)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
