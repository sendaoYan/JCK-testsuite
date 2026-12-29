/*
 * @test
 * @summary com.sun.tools.javac.util.JCDiagnostic conformance: hierarchy and declared members via reflection.
 * @run main JCDiagnosticTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JCDiagnosticTest {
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
        Class<?> c = load("com.sun.tools.javac.util.JCDiagnostic");
        check(c.getName().equals("com.sun.tools.javac.util.JCDiagnostic"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.tools.Diagnostic"), "implements javax.tools.Diagnostic");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fragment"), "declares fragment");
        check(ms.contains("getArgs"), "declares getArgs");
        check(ms.contains("getCode"), "declares getCode");
        check(ms.contains("getColumnNumber"), "declares getColumnNumber");
        check(ms.contains("getDiagnosticPosition"), "declares getDiagnosticPosition");
        check(ms.contains("getDiagnosticSource"), "declares getDiagnosticSource");
        check(ms.contains("getEndPosition"), "declares getEndPosition");
        check(ms.contains("getFragmentFormatter"), "declares getFragmentFormatter");
        check(ms.contains("getIntEndPosition"), "declares getIntEndPosition");
        check(ms.contains("getIntPosition"), "declares getIntPosition");
        check(ms.contains("getIntStartPosition"), "declares getIntStartPosition");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getLineNumber"), "declares getLineNumber");
        check(ms.contains("getLintCategory"), "declares getLintCategory");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getPosition"), "declares getPosition");
        check(ms.contains("getPrefix"), "declares getPrefix");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("getStartPosition"), "declares getStartPosition");
        check(ms.contains("getSubdiagnostics"), "declares getSubdiagnostics");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("hasLintCategory"), "declares hasLintCategory");
        check(ms.contains("isFlagSet"), "declares isFlagSet");
        check(ms.contains("isMandatory"), "declares isMandatory");
        check(ms.contains("isMultiline"), "declares isMultiline");
        check(ms.contains("setFlag"), "declares setFlag");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("args"), "declares field args");
        check(fs.contains("defaultFormatter"), "declares field defaultFormatter");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("fragmentFormatter"), "declares field fragmentFormatter");
        check(fs.contains("key"), "declares field key");
        check(fs.contains("lintCategory"), "declares field lintCategory");
        check(fs.contains("position"), "declares field position");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("sourcePosition"), "declares field sourcePosition");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "com.sun.tools.javac.api.DiagnosticFormatter", "com.sun.tools.javac.util.JCDiagnostic$DiagnosticType", "com.sun.tools.javac.code.Lint$LintCategory", "java.util.Set", "com.sun.tools.javac.util.DiagnosticSource", "com.sun.tools.javac.util.JCDiagnostic$DiagnosticPosition", "java.lang.String", "[Ljava.lang.Object;"), "declares ctor(com.sun.tools.javac.api.DiagnosticFormatter,com.sun.tools.javac.util.JCDiagnostic$DiagnosticType,com.sun.tools.javac.code.Lint$LintCategory,java.util.Set,com.sun.tools.javac.util.DiagnosticSource,com.sun.tools.javac.util.JCDiagnostic$DiagnosticPosition,java.lang.String,[Ljava.lang.Object;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
