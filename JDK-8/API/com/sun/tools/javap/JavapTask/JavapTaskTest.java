/*
 * @test
 * @summary com.sun.tools.javap.JavapTask conformance: hierarchy and declared members via reflection.
 * @run main JavapTaskTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavapTaskTest {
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
        Class<?> c = load("com.sun.tools.javap.JavapTask");
        check(c.getName().equals("com.sun.tools.javap.JavapTask"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javap.DisassemblerTool$DisassemblerTask"), "implements com.sun.tools.javap.DisassemblerTool$DisassemblerTask");
        check(in.contains("com.sun.tools.javap.Messages"), "implements com.sun.tools.javap.Messages");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("call"), "declares call");
        check(ms.contains("createDiagnostic"), "declares createDiagnostic");
        check(ms.contains("getClassFileObject"), "declares getClassFileObject");
        check(ms.contains("getDefaultFileManager"), "declares getDefaultFileManager");
        check(ms.contains("getDiagnosticListenerForStream"), "declares getDiagnosticListenerForStream");
        check(ms.contains("getDiagnosticListenerForWriter"), "declares getDiagnosticListenerForWriter");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getPrintWriterForStream"), "declares getPrintWriterForStream");
        check(ms.contains("getPrintWriterForWriter"), "declares getPrintWriterForWriter");
        check(ms.contains("handleOption"), "declares handleOption");
        check(ms.contains("handleOptions"), "declares handleOptions");
        check(ms.contains("open"), "declares open");
        check(ms.contains("printLines"), "declares printLines");
        check(ms.contains("read"), "declares read");
        check(ms.contains("reportError"), "declares reportError");
        check(ms.contains("reportNote"), "declares reportNote");
        check(ms.contains("reportWarning"), "declares reportWarning");
        check(ms.contains("run"), "declares run");
        check(ms.contains("setClassFile"), "declares setClassFile");
        check(ms.contains("setDiagnosticListener"), "declares setDiagnosticListener");
        check(ms.contains("setLocale"), "declares setLocale");
        check(ms.contains("setLog"), "declares setLog");
        check(ms.contains("setMethod"), "declares setMethod");
        check(ms.contains("showHelp"), "declares showHelp");
        check(ms.contains("showVersion"), "declares showVersion");
        check(ms.contains("version"), "declares version");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeClass"), "declares writeClass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EXIT_ABNORMAL"), "declares field EXIT_ABNORMAL");
        check(fs.contains("EXIT_CMDERR"), "declares field EXIT_CMDERR");
        check(fs.contains("EXIT_ERROR"), "declares field EXIT_ERROR");
        check(fs.contains("EXIT_OK"), "declares field EXIT_OK");
        check(fs.contains("EXIT_SYSERR"), "declares field EXIT_SYSERR");
        check(fs.contains("attributeFactory"), "declares field attributeFactory");
        check(fs.contains("bundles"), "declares field bundles");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("defaultFileManager"), "declares field defaultFileManager");
        check(fs.contains("diagnosticListener"), "declares field diagnosticListener");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("nl"), "declares field nl");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("progname"), "declares field progname");
        check(fs.contains("recognizedOptions"), "declares field recognizedOptions");
        check(fs.contains("task_locale"), "declares field task_locale");
        check(fs.contains("versionRB"), "declares field versionRB");
        check(fs.contains("versionRBName"), "declares field versionRBName");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.io.Writer", "javax.tools.JavaFileManager", "javax.tools.DiagnosticListener"), "declares ctor(java.io.Writer,javax.tools.JavaFileManager,javax.tools.DiagnosticListener)");
        check(hasCtor(c, "java.io.Writer", "javax.tools.JavaFileManager", "javax.tools.DiagnosticListener", "java.lang.Iterable", "java.lang.Iterable"), "declares ctor(java.io.Writer,javax.tools.JavaFileManager,javax.tools.DiagnosticListener,java.lang.Iterable,java.lang.Iterable)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
