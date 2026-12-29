/*
 * @test
 * @summary com.sun.tools.corba.se.idl.Compile conformance: hierarchy and declared members via reflection.
 * @run main CompileTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompileTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.Compile");
        check(c.getName().equals("com.sun.tools.corba.se.idl.Compile"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("displayVersion"), "declares displayVersion");
        check(ms.contains("factories"), "declares factories");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("init"), "declares init");
        check(ms.contains("initFactories"), "declares initFactories");
        check(ms.contains("initGenerators"), "declares initGenerators");
        check(ms.contains("main"), "declares main");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("registerPragma"), "declares registerPragma");
        check(ms.contains("start"), "declares start");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("arguments"), "declares field arguments");
        check(fs.contains("emitList"), "declares field emitList");
        check(fs.contains("exprFactory"), "declares field exprFactory");
        check(fs.contains("genFactory"), "declares field genFactory");
        check(fs.contains("includeEntries"), "declares field includeEntries");
        check(fs.contains("includes"), "declares field includes");
        check(fs.contains("keywords"), "declares field keywords");
        check(fs.contains("noPragma"), "declares field noPragma");
        check(fs.contains("noop"), "declares field noop");
        check(fs.contains("overrideNames"), "declares field overrideNames");
        check(fs.contains("parser"), "declares field parser");
        check(fs.contains("preprocessor"), "declares field preprocessor");
        check(fs.contains("symbolTable"), "declares field symbolTable");
        check(fs.contains("symtabFactory"), "declares field symtabFactory");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
