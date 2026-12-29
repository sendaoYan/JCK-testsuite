/*
 * @test
 * @summary com.sun.tools.javac.jvm.JNIWriter conformance: hierarchy and declared members via reflection.
 * @run main JNIWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JNIWriterTest {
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
        Class<?> c = load("com.sun.tools.javac.jvm.JNIWriter");
        check(c.getName().equals("com.sun.tools.javac.jvm.JNIWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("cppGuardBegin"), "declares cppGuardBegin");
        check(ms.contains("cppGuardEnd"), "declares cppGuardEnd");
        check(ms.contains("defineForStatic"), "declares defineForStatic");
        check(ms.contains("fileTop"), "declares fileTop");
        check(ms.contains("getAllFields"), "declares getAllFields");
        check(ms.contains("guardBegin"), "declares guardBegin");
        check(ms.contains("guardEnd"), "declares guardEnd");
        check(ms.contains("includes"), "declares includes");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("jniType"), "declares jniType");
        check(ms.contains("lazyInit"), "declares lazyInit");
        check(ms.contains("needsHeader"), "declares needsHeader");
        check(ms.contains("print"), "declares print");
        check(ms.contains("println"), "declares println");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeMethods"), "declares writeMethods");
        check(ms.contains("writeStatics"), "declares writeStatics");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("checkAll"), "declares field checkAll");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("elements"), "declares field elements");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("isWindows"), "declares field isWindows");
        check(fs.contains("jniWriterKey"), "declares field jniWriterKey");
        check(fs.contains("lineSep"), "declares field lineSep");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("mangler"), "declares field mangler");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("verbose"), "declares field verbose");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
