/*
 * @test
 * @summary com.sun.tools.corba.se.idl.Arguments conformance: hierarchy and declared members via reflection.
 * @run main ArgumentsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArgumentsTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.Arguments");
        check(c.getName().equals("com.sun.tools.corba.se.idl.Arguments"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addIncludePaths"), "declares addIncludePaths");
        check(ms.contains("parseArgs"), "declares parseArgs");
        check(ms.contains("parseOtherArgs"), "declares parseOtherArgs");
        check(ms.contains("setDebugFlags"), "declares setDebugFlags");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("corbaLevel"), "declares field corbaLevel");
        check(fs.contains("cppModule"), "declares field cppModule");
        check(fs.contains("definedSymbols"), "declares field definedSymbols");
        check(fs.contains("emitAll"), "declares field emitAll");
        check(fs.contains("file"), "declares field file");
        check(fs.contains("includePaths"), "declares field includePaths");
        check(fs.contains("keepOldFiles"), "declares field keepOldFiles");
        check(fs.contains("noWarn"), "declares field noWarn");
        check(fs.contains("scannerDebugFlag"), "declares field scannerDebugFlag");
        check(fs.contains("tokenDebugFlag"), "declares field tokenDebugFlag");
        check(fs.contains("verbose"), "declares field verbose");
        check(fs.contains("versionRequest"), "declares field versionRequest");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
