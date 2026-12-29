/*
 * @test
 * @summary com.sun.tools.javac.util.AbstractDiagnosticFormatter conformance: hierarchy and declared members via reflection.
 * @run main AbstractDiagnosticFormatterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractDiagnosticFormatterTest {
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
        Class<?> c = load("com.sun.tools.javac.util.AbstractDiagnosticFormatter");
        check(c.getName().equals("com.sun.tools.javac.util.AbstractDiagnosticFormatter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.api.DiagnosticFormatter"), "implements com.sun.tools.javac.api.DiagnosticFormatter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("displaySource"), "declares displaySource");
        check(ms.contains("expr2String"), "declares expr2String");
        check(ms.contains("format"), "declares format");
        check(ms.contains("formatArgument"), "declares formatArgument");
        check(ms.contains("formatArguments"), "declares formatArguments");
        check(ms.contains("formatDiagnostic"), "declares formatDiagnostic");
        check(ms.contains("formatIterable"), "declares formatIterable");
        check(ms.contains("formatKind"), "declares formatKind");
        check(ms.contains("formatLintCategory"), "declares formatLintCategory");
        check(ms.contains("formatPosition"), "declares formatPosition");
        check(ms.contains("formatSource"), "declares formatSource");
        check(ms.contains("formatSourceLine"), "declares formatSourceLine");
        check(ms.contains("formatSubdiagnostic"), "declares formatSubdiagnostic");
        check(ms.contains("formatSubdiagnostics"), "declares formatSubdiagnostics");
        check(ms.contains("getConfiguration"), "declares getConfiguration");
        check(ms.contains("getPosition"), "declares getPosition");
        check(ms.contains("getPrinter"), "declares getPrinter");
        check(ms.contains("indent"), "declares indent");
        check(ms.contains("indentString"), "declares indentString");
        check(ms.contains("isRaw"), "declares isRaw");
        check(ms.contains("localize"), "declares localize");
        check(ms.contains("setPrinter"), "declares setPrinter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allCaptured"), "declares field allCaptured");
        check(fs.contains("config"), "declares field config");
        check(fs.contains("depth"), "declares field depth");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("printer"), "declares field printer");
        check(hasCtor(c, "com.sun.tools.javac.util.JavacMessages", "com.sun.tools.javac.util.AbstractDiagnosticFormatter$SimpleConfiguration"), "declares ctor(com.sun.tools.javac.util.JavacMessages,com.sun.tools.javac.util.AbstractDiagnosticFormatter$SimpleConfiguration)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
