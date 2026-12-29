/*
 * @test
 * @summary com.sun.tools.javah.JavahTask conformance: hierarchy and declared members via reflection.
 * @run main JavahTaskTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavahTaskTest {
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
        Class<?> c = load("com.sun.tools.javah.JavahTask");
        check(c.getName().equals("com.sun.tools.javah.JavahTask"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javah.NativeHeaderTool$NativeHeaderTask"), "implements com.sun.tools.javah.NativeHeaderTool$NativeHeaderTask");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("call"), "declares call");
        check(ms.contains("createDiagnostic"), "declares createDiagnostic");
        check(ms.contains("expandAtArgs"), "declares expandAtArgs");
        check(ms.contains("getDefaultFileManager"), "declares getDefaultFileManager");
        check(ms.contains("getDiagnosticListenerForStream"), "declares getDiagnosticListenerForStream");
        check(ms.contains("getDiagnosticListenerForWriter"), "declares getDiagnosticListenerForWriter");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getPrintWriterForStream"), "declares getPrintWriterForStream");
        check(ms.contains("getPrintWriterForWriter"), "declares getPrintWriterForWriter");
        check(ms.contains("handleOption"), "declares handleOption");
        check(ms.contains("handleOptions"), "declares handleOptions");
        check(ms.contains("pathToFiles"), "declares pathToFiles");
        check(ms.contains("run"), "declares run");
        check(ms.contains("setDiagnosticListener"), "declares setDiagnosticListener");
        check(ms.contains("setLocale"), "declares setLocale");
        check(ms.contains("setLog"), "declares setLog");
        check(ms.contains("showHelp"), "declares showHelp");
        check(ms.contains("showVersion"), "declares showVersion");
        check(ms.contains("version"), "declares version");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bootcp"), "declares field bootcp");
        check(fs.contains("bundles"), "declares field bundles");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("diagnosticListener"), "declares field diagnosticListener");
        check(fs.contains("doubleAlign"), "declares field doubleAlign");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("force"), "declares field force");
        check(fs.contains("fullVersion"), "declares field fullVersion");
        check(fs.contains("help"), "declares field help");
        check(fs.contains("javac_extras"), "declares field javac_extras");
        check(fs.contains("jni"), "declares field jni");
        check(fs.contains("llni"), "declares field llni");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("noArgs"), "declares field noArgs");
        check(fs.contains("odir"), "declares field odir");
        check(fs.contains("ofile"), "declares field ofile");
        check(fs.contains("progname"), "declares field progname");
        check(fs.contains("recognizedOptions"), "declares field recognizedOptions");
        check(fs.contains("task_locale"), "declares field task_locale");
        check(fs.contains("trace"), "declares field trace");
        check(fs.contains("usercp"), "declares field usercp");
        check(fs.contains("verbose"), "declares field verbose");
        check(fs.contains("version"), "declares field version");
        check(fs.contains("versionRB"), "declares field versionRB");
        check(fs.contains("versionRBName"), "declares field versionRBName");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.io.Writer", "javax.tools.JavaFileManager", "javax.tools.DiagnosticListener", "java.lang.Iterable", "java.lang.Iterable"), "declares ctor(java.io.Writer,javax.tools.JavaFileManager,javax.tools.DiagnosticListener,java.lang.Iterable,java.lang.Iterable)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
