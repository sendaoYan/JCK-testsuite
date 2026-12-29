/*
 * @test
 * @summary com.sun.tools.javac.util.RichDiagnosticFormatter conformance: hierarchy and declared members via reflection.
 * @run main RichDiagnosticFormatterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RichDiagnosticFormatterTest {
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
        Class<?> c = load("com.sun.tools.javac.util.RichDiagnosticFormatter");
        check(c.getName().equals("com.sun.tools.javac.util.RichDiagnosticFormatter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.util.ForwardingDiagnosticFormatter"), "superclass com.sun.tools.javac.util.ForwardingDiagnosticFormatter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("format"), "declares format");
        check(ms.contains("formatMessage"), "declares formatMessage");
        check(ms.contains("getConfiguration"), "declares getConfiguration");
        check(ms.contains("getRichPrinter"), "declares getRichPrinter");
        check(ms.contains("getWhereClauses"), "declares getWhereClauses");
        check(ms.contains("indexOf"), "declares indexOf");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("preprocessArgument"), "declares preprocessArgument");
        check(ms.contains("preprocessDiagnostic"), "declares preprocessDiagnostic");
        check(ms.contains("preprocessSymbol"), "declares preprocessSymbol");
        check(ms.contains("preprocessType"), "declares preprocessType");
        check(ms.contains("setRichPrinter"), "declares setRichPrinter");
        check(ms.contains("unique"), "declares unique");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("diags"), "declares field diags");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("nameSimplifier"), "declares field nameSimplifier");
        check(fs.contains("printer"), "declares field printer");
        check(fs.contains("symbolPreprocessor"), "declares field symbolPreprocessor");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("typePreprocessor"), "declares field typePreprocessor");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("whereClauses"), "declares field whereClauses");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
