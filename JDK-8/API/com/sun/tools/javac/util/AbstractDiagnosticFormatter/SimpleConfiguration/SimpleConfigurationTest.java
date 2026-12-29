/*
 * @test
 * @summary com.sun.tools.javac.util.AbstractDiagnosticFormatter.SimpleConfiguration conformance: hierarchy and declared members via reflection.
 * @run main SimpleConfigurationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SimpleConfigurationTest {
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
        Class<?> c = load("com.sun.tools.javac.util.AbstractDiagnosticFormatter$SimpleConfiguration");
        check(c.getName().equals("com.sun.tools.javac.util.AbstractDiagnosticFormatter$SimpleConfiguration"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.api.DiagnosticFormatter$Configuration"), "implements com.sun.tools.javac.api.DiagnosticFormatter$Configuration");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getMultilineLimit"), "declares getMultilineLimit");
        check(ms.contains("getVisible"), "declares getVisible");
        check(ms.contains("isCaretEnabled"), "declares isCaretEnabled");
        check(ms.contains("setCaretEnabled"), "declares setCaretEnabled");
        check(ms.contains("setMultilineLimit"), "declares setMultilineLimit");
        check(ms.contains("setVisible"), "declares setVisible");
        check(ms.contains("setVisiblePart"), "declares setVisiblePart");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("caretEnabled"), "declares field caretEnabled");
        check(fs.contains("multilineLimits"), "declares field multilineLimits");
        check(fs.contains("visibleParts"), "declares field visibleParts");
        check(hasCtor(c, "com.sun.tools.javac.util.Options", "java.util.Set"), "declares ctor(com.sun.tools.javac.util.Options,java.util.Set)");
        check(hasCtor(c, "java.util.Set"), "declares ctor(java.util.Set)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
