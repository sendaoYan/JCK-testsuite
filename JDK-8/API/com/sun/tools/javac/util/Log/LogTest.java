/*
 * @test
 * @summary com.sun.tools.javac.util.Log conformance: hierarchy and declared members via reflection.
 * @run main LogTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LogTest {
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
        Class<?> c = load("com.sun.tools.javac.util.Log");
        check(c.getName().equals("com.sun.tools.javac.util.Log"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.util.AbstractLog"), "superclass com.sun.tools.javac.util.AbstractLog");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("currentSourceFile"), "declares currentSourceFile");
        check(ms.contains("defaultWriter"), "declares defaultWriter");
        check(ms.contains("directError"), "declares directError");
        check(ms.contains("flush"), "declares flush");
        check(ms.contains("format"), "declares format");
        check(ms.contains("getDefaultMaxErrors"), "declares getDefaultMaxErrors");
        check(ms.contains("getDefaultMaxWarnings"), "declares getDefaultMaxWarnings");
        check(ms.contains("getDiagnosticFormatter"), "declares getDiagnosticFormatter");
        check(ms.contains("getIntOption"), "declares getIntOption");
        check(ms.contains("getLocalizedString"), "declares getLocalizedString");
        check(ms.contains("getWriter"), "declares getWriter");
        check(ms.contains("getWriterForDiagnosticType"), "declares getWriterForDiagnosticType");
        check(ms.contains("hasDiagnosticListener"), "declares hasDiagnosticListener");
        check(ms.contains("initOptions"), "declares initOptions");
        check(ms.contains("initRound"), "declares initRound");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("localize"), "declares localize");
        check(ms.contains("popDiagnosticHandler"), "declares popDiagnosticHandler");
        check(ms.contains("printErrLine"), "declares printErrLine");
        check(ms.contains("printLines"), "declares printLines");
        check(ms.contains("printNewline"), "declares printNewline");
        check(ms.contains("printRawError"), "declares printRawError");
        check(ms.contains("printRawLines"), "declares printRawLines");
        check(ms.contains("printVerbose"), "declares printVerbose");
        check(ms.contains("prompt"), "declares prompt");
        check(ms.contains("rawError"), "declares rawError");
        check(ms.contains("rawWarning"), "declares rawWarning");
        check(ms.contains("report"), "declares report");
        check(ms.contains("setDiagnosticFormatter"), "declares setDiagnosticFormatter");
        check(ms.contains("setEndPosTable"), "declares setEndPosTable");
        check(ms.contains("setWriter"), "declares setWriter");
        check(ms.contains("setWriters"), "declares setWriters");
        check(ms.contains("shouldReport"), "declares shouldReport");
        check(ms.contains("strictWarning"), "declares strictWarning");
        check(ms.contains("writeDiagnostic"), "declares writeDiagnostic");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MaxErrors"), "declares field MaxErrors");
        check(fs.contains("MaxWarnings"), "declares field MaxWarnings");
        check(fs.contains("compressedOutput"), "declares field compressedOutput");
        check(fs.contains("diagFormatter"), "declares field diagFormatter");
        check(fs.contains("diagListener"), "declares field diagListener");
        check(fs.contains("diagnosticHandler"), "declares field diagnosticHandler");
        check(fs.contains("dumpOnError"), "declares field dumpOnError");
        check(fs.contains("emitWarnings"), "declares field emitWarnings");
        check(fs.contains("errWriter"), "declares field errWriter");
        check(fs.contains("expectDiagKeys"), "declares field expectDiagKeys");
        check(fs.contains("logKey"), "declares field logKey");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("multipleErrors"), "declares field multipleErrors");
        check(fs.contains("nerrors"), "declares field nerrors");
        check(fs.contains("noticeWriter"), "declares field noticeWriter");
        check(fs.contains("nwarnings"), "declares field nwarnings");
        check(fs.contains("outKey"), "declares field outKey");
        check(fs.contains("promptOnError"), "declares field promptOnError");
        check(fs.contains("recorded"), "declares field recorded");
        check(fs.contains("suppressNotes"), "declares field suppressNotes");
        check(fs.contains("useRawMessages"), "declares field useRawMessages");
        check(fs.contains("warnWriter"), "declares field warnWriter");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "java.io.PrintWriter"), "declares ctor(com.sun.tools.javac.util.Context,java.io.PrintWriter)");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "java.io.PrintWriter", "java.io.PrintWriter", "java.io.PrintWriter"), "declares ctor(com.sun.tools.javac.util.Context,java.io.PrintWriter,java.io.PrintWriter,java.io.PrintWriter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
