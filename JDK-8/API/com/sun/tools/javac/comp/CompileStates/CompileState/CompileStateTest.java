/*
 * @test
 * @summary com.sun.tools.javac.comp.CompileStates.CompileState conformance: hierarchy and declared members via reflection.
 * @run main CompileStateTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompileStateTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.CompileStates$CompileState");
        check(c.getName().equals("com.sun.tools.javac.comp.CompileStates$CompileState"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("isAfter"), "declares isAfter");
        check(ms.contains("max"), "declares max");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATTR"), "declares field ATTR");
        check(fs.contains("ENTER"), "declares field ENTER");
        check(fs.contains("FLOW"), "declares field FLOW");
        check(fs.contains("GENERATE"), "declares field GENERATE");
        check(fs.contains("INIT"), "declares field INIT");
        check(fs.contains("LOWER"), "declares field LOWER");
        check(fs.contains("PARSE"), "declares field PARSE");
        check(fs.contains("PROCESS"), "declares field PROCESS");
        check(fs.contains("TRANSTYPES"), "declares field TRANSTYPES");
        check(fs.contains("UNLAMBDA"), "declares field UNLAMBDA");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int", "int"), "declares ctor(java.lang.String,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
