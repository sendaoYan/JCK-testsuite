/*
 * @test
 * @summary com.sun.tools.javac.util.BasicDiagnosticFormatter conformance: hierarchy and declared members via reflection.
 * @run main BasicDiagnosticFormatterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicDiagnosticFormatterTest {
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
        Class<?> c = load("com.sun.tools.javac.util.BasicDiagnosticFormatter");
        check(c.getName().equals("com.sun.tools.javac.util.BasicDiagnosticFormatter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.util.AbstractDiagnosticFormatter"), "superclass com.sun.tools.javac.util.AbstractDiagnosticFormatter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addSourceLineIfNeeded"), "declares addSourceLineIfNeeded");
        check(ms.contains("formatDiagnostic"), "declares formatDiagnostic");
        check(ms.contains("formatMessage"), "declares formatMessage");
        check(ms.contains("formatMeta"), "declares formatMeta");
        check(ms.contains("getConfiguration"), "declares getConfiguration");
        check(ms.contains("selectFormat"), "declares selectFormat");
        check(hasCtor(c, "com.sun.tools.javac.util.JavacMessages"), "declares ctor(com.sun.tools.javac.util.JavacMessages)");
        check(hasCtor(c, "com.sun.tools.javac.util.Options", "com.sun.tools.javac.util.JavacMessages"), "declares ctor(com.sun.tools.javac.util.Options,com.sun.tools.javac.util.JavacMessages)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
