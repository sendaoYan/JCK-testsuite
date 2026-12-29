/*
 * @test
 * @summary com.sun.tools.internal.ws.wscompile.Options conformance: hierarchy and declared members via reflection.
 * @run main OptionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wscompile.Options");
        check(c.getName().equals("com.sun.tools.internal.ws.wscompile.Options"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFile"), "declares addFile");
        check(ms.contains("addGeneratedFile"), "declares addGeneratedFile");
        check(ms.contains("deleteGeneratedFiles"), "declares deleteGeneratedFiles");
        check(ms.contains("disableXmlSecurity"), "declares disableXmlSecurity");
        check(ms.contains("fileToURL"), "declares fileToURL");
        check(ms.contains("getClassLoader"), "declares getClassLoader");
        check(ms.contains("getGeneratedFiles"), "declares getGeneratedFiles");
        check(ms.contains("getJavacOptions"), "declares getJavacOptions");
        check(ms.contains("isExtensionMode"), "declares isExtensionMode");
        check(ms.contains("parseArguments"), "declares parseArguments");
        check(ms.contains("pathToURLs"), "declares pathToURLs");
        check(ms.contains("removeGeneratedFiles"), "declares removeGeneratedFiles");
        check(ms.contains("requireArgument"), "declares requireArgument");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EXTENSION"), "declares field EXTENSION");
        check(fs.contains("STRICT"), "declares field STRICT");
        check(fs.contains("classLoader"), "declares field classLoader");
        check(fs.contains("classpath"), "declares field classpath");
        check(fs.contains("compatibilityMode"), "declares field compatibilityMode");
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("debugMode"), "declares field debugMode");
        check(fs.contains("destDir"), "declares field destDir");
        check(fs.contains("disableXmlSecurity"), "declares field disableXmlSecurity");
        check(fs.contains("encoding"), "declares field encoding");
        check(fs.contains("filer"), "declares field filer");
        check(fs.contains("generatedFiles"), "declares field generatedFiles");
        check(fs.contains("javacOptions"), "declares field javacOptions");
        check(fs.contains("keep"), "declares field keep");
        check(fs.contains("nocompile"), "declares field nocompile");
        check(fs.contains("quiet"), "declares field quiet");
        check(fs.contains("sourceDir"), "declares field sourceDir");
        check(fs.contains("target"), "declares field target");
        check(fs.contains("verbose"), "declares field verbose");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
