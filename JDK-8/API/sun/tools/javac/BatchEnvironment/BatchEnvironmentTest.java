/*
 * @test
 * @summary sun.tools.javac.BatchEnvironment conformance: hierarchy and declared members via reflection.
 * @run main BatchEnvironmentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BatchEnvironmentTest {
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
        Class<?> c = load("sun.tools.javac.BatchEnvironment");
        check(c.getName().equals("sun.tools.javac.BatchEnvironment"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.java.Environment"), "superclass sun.tools.java.Environment");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.javac.ErrorConsumer"), "implements sun.tools.javac.ErrorConsumer");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("appendPath"), "declares appendPath");
        check(ms.contains("classExists"), "declares classExists");
        check(ms.contains("classPaths"), "declares classPaths");
        check(ms.contains("create"), "declares create");
        check(ms.contains("error"), "declares error");
        check(ms.contains("errorString"), "declares errorString");
        check(ms.contains("flushErrors"), "declares flushErrors");
        check(ms.contains("getClassDeclaration"), "declares getClassDeclaration");
        check(ms.contains("getClasses"), "declares getClasses");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getMajorVersion"), "declares getMajorVersion");
        check(ms.contains("getMinorVersion"), "declares getMinorVersion");
        check(ms.contains("getPackage"), "declares getPackage");
        check(ms.contains("getcovFile"), "declares getcovFile");
        check(ms.contains("insertError"), "declares insertError");
        check(ms.contains("isExemptPackage"), "declares isExemptPackage");
        check(ms.contains("loadDefinition"), "declares loadDefinition");
        check(ms.contains("loadFile"), "declares loadFile");
        check(ms.contains("loadFileFlags"), "declares loadFileFlags");
        check(ms.contains("makeClassDefinition"), "declares makeClassDefinition");
        check(ms.contains("makeMemberDefinition"), "declares makeMemberDefinition");
        check(ms.contains("needsCompilation"), "declares needsCompilation");
        check(ms.contains("output"), "declares output");
        check(ms.contains("parseFile"), "declares parseFile");
        check(ms.contains("pushError"), "declares pushError");
        check(ms.contains("reportError"), "declares reportError");
        check(ms.contains("setExemptPackages"), "declares setExemptPackages");
        check(ms.contains("shutdown"), "declares shutdown");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("binaryPath"), "declares field binaryPath");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("classesOrdered"), "declares field classesOrdered");
        check(fs.contains("covFile"), "declares field covFile");
        check(fs.contains("deprecationFiles"), "declares field deprecationFiles");
        check(fs.contains("errorConsumer"), "declares field errorConsumer");
        check(fs.contains("errorFileName"), "declares field errorFileName");
        check(fs.contains("errorLimit"), "declares field errorLimit");
        check(fs.contains("errors"), "declares field errors");
        check(fs.contains("errorsPushed"), "declares field errorsPushed");
        check(fs.contains("exemptPackages"), "declares field exemptPackages");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("hitErrorLimit"), "declares field hitErrorLimit");
        check(fs.contains("majorVersion"), "declares field majorVersion");
        check(fs.contains("minorVersion"), "declares field minorVersion");
        check(fs.contains("ndeprecations"), "declares field ndeprecations");
        check(fs.contains("nerrors"), "declares field nerrors");
        check(fs.contains("nwarnings"), "declares field nwarnings");
        check(fs.contains("out"), "declares field out");
        check(fs.contains("packages"), "declares field packages");
        check(fs.contains("sourcePath"), "declares field sourcePath");
        check(hasCtor(c, "java.io.OutputStream", "sun.tools.java.ClassPath"), "declares ctor(java.io.OutputStream,sun.tools.java.ClassPath)");
        check(hasCtor(c, "java.io.OutputStream", "sun.tools.java.ClassPath", "sun.tools.java.ClassPath"), "declares ctor(java.io.OutputStream,sun.tools.java.ClassPath,sun.tools.java.ClassPath)");
        check(hasCtor(c, "java.io.OutputStream", "sun.tools.java.ClassPath", "sun.tools.java.ClassPath", "sun.tools.javac.ErrorConsumer"), "declares ctor(java.io.OutputStream,sun.tools.java.ClassPath,sun.tools.java.ClassPath,sun.tools.javac.ErrorConsumer)");
        check(hasCtor(c, "java.io.OutputStream", "sun.tools.java.ClassPath", "sun.tools.javac.ErrorConsumer"), "declares ctor(java.io.OutputStream,sun.tools.java.ClassPath,sun.tools.javac.ErrorConsumer)");
        check(hasCtor(c, "sun.tools.java.ClassPath"), "declares ctor(sun.tools.java.ClassPath)");
        check(hasCtor(c, "sun.tools.java.ClassPath", "sun.tools.java.ClassPath"), "declares ctor(sun.tools.java.ClassPath,sun.tools.java.ClassPath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
