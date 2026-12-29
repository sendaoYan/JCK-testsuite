/*
 * @test
 * @summary com.sun.tools.javac.processing.JavacFiler conformance: hierarchy and declared members via reflection.
 * @run main JavacFilerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacFilerTest {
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
        Class<?> c = load("com.sun.tools.javac.processing.JavacFiler");
        check(c.getName().equals("com.sun.tools.javac.processing.JavacFiler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Closeable"), "implements java.io.Closeable");
        check(in.contains("javax.annotation.processing.Filer"), "implements javax.annotation.processing.Filer");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkFileReopening"), "declares checkFileReopening");
        check(ms.contains("checkName"), "declares checkName");
        check(ms.contains("checkNameAndExistence"), "declares checkNameAndExistence");
        check(ms.contains("clearRoundState"), "declares clearRoundState");
        check(ms.contains("close"), "declares close");
        check(ms.contains("closeFileObject"), "declares closeFileObject");
        check(ms.contains("createClassFile"), "declares createClassFile");
        check(ms.contains("createResource"), "declares createResource");
        check(ms.contains("createSourceFile"), "declares createSourceFile");
        check(ms.contains("createSourceOrClassFile"), "declares createSourceOrClassFile");
        check(ms.contains("displayState"), "declares displayState");
        check(ms.contains("getGeneratedClasses"), "declares getGeneratedClasses");
        check(ms.contains("getGeneratedSourceFileObjects"), "declares getGeneratedSourceFileObjects");
        check(ms.contains("getGeneratedSourceNames"), "declares getGeneratedSourceNames");
        check(ms.contains("getResource"), "declares getResource");
        check(ms.contains("isPackageInfo"), "declares isPackageInfo");
        check(ms.contains("locationCheck"), "declares locationCheck");
        check(ms.contains("newFiles"), "declares newFiles");
        check(ms.contains("newRound"), "declares newRound");
        check(ms.contains("setLastRound"), "declares setLastRound");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("warnIfUnclosedFiles"), "declares warnIfUnclosedFiles");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALREADY_OPENED"), "declares field ALREADY_OPENED");
        check(fs.contains("NOT_FOR_READING"), "declares field NOT_FOR_READING");
        check(fs.contains("NOT_FOR_WRITING"), "declares field NOT_FOR_WRITING");
        check(fs.contains("aggregateGeneratedClassNames"), "declares field aggregateGeneratedClassNames");
        check(fs.contains("aggregateGeneratedSourceNames"), "declares field aggregateGeneratedSourceNames");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("fileObjectHistory"), "declares field fileObjectHistory");
        check(fs.contains("generatedClasses"), "declares field generatedClasses");
        check(fs.contains("generatedSourceFileObjects"), "declares field generatedSourceFileObjects");
        check(fs.contains("generatedSourceNames"), "declares field generatedSourceNames");
        check(fs.contains("lastRound"), "declares field lastRound");
        check(fs.contains("lint"), "declares field lint");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("openTypeNames"), "declares field openTypeNames");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
