/*
 * @test
 * @summary com.sun.tools.javac.comp.Enter conformance: hierarchy and declared members via reflection.
 * @run main EnterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EnterTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.Enter");
        check(c.getName().equals("com.sun.tools.javac.comp.Enter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree$Visitor"), "superclass com.sun.tools.javac.tree.JCTree$Visitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("classEnter"), "declares classEnter");
        check(ms.contains("classEnv"), "declares classEnv");
        check(ms.contains("classNameMatchesFileName"), "declares classNameMatchesFileName");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("duplicateClass"), "declares duplicateClass");
        check(ms.contains("enterScope"), "declares enterScope");
        check(ms.contains("getClassEnv"), "declares getClassEnv");
        check(ms.contains("getEnv"), "declares getEnv");
        check(ms.contains("getTopLevelEnv"), "declares getTopLevelEnv");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("main"), "declares main");
        check(ms.contains("topLevelEnv"), "declares topLevelEnv");
        check(ms.contains("visitClassDef"), "declares visitClassDef");
        check(ms.contains("visitTopLevel"), "declares visitTopLevel");
        check(ms.contains("visitTree"), "declares visitTree");
        check(ms.contains("visitTypeParameter"), "declares visitTypeParameter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotate"), "declares field annotate");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("enterKey"), "declares field enterKey");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("lint"), "declares field lint");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("make"), "declares field make");
        check(fs.contains("memberEnter"), "declares field memberEnter");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("pkginfoOpt"), "declares field pkginfoOpt");
        check(fs.contains("predefClassDef"), "declares field predefClassDef");
        check(fs.contains("reader"), "declares field reader");
        check(fs.contains("result"), "declares field result");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("todo"), "declares field todo");
        check(fs.contains("typeEnvs"), "declares field typeEnvs");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("uncompleted"), "declares field uncompleted");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
