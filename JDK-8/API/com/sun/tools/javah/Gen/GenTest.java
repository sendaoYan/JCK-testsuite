/*
 * @test
 * @summary com.sun.tools.javah.Gen conformance: hierarchy and declared members via reflection.
 * @run main GenTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GenTest {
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
        Class<?> c = load("com.sun.tools.javah.Gen");
        check(c.getName().equals("com.sun.tools.javah.Gen"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("baseFileName"), "declares baseFileName");
        check(ms.contains("cppGuardBegin"), "declares cppGuardBegin");
        check(ms.contains("cppGuardEnd"), "declares cppGuardEnd");
        check(ms.contains("defineForStatic"), "declares defineForStatic");
        check(ms.contains("getAllFields"), "declares getAllFields");
        check(ms.contains("getFileObject"), "declares getFileObject");
        check(ms.contains("getFileSuffix"), "declares getFileSuffix");
        check(ms.contains("getIncludes"), "declares getIncludes");
        check(ms.contains("guardBegin"), "declares guardBegin");
        check(ms.contains("guardEnd"), "declares guardEnd");
        check(ms.contains("readBytes"), "declares readBytes");
        check(ms.contains("run"), "declares run");
        check(ms.contains("setClasses"), "declares setClasses");
        check(ms.contains("setFileManager"), "declares setFileManager");
        check(ms.contains("setForce"), "declares setForce");
        check(ms.contains("setOutFile"), "declares setOutFile");
        check(ms.contains("setProcessingEnvironment"), "declares setProcessingEnvironment");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("wrapWriter"), "declares wrapWriter");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeFileTop"), "declares writeFileTop");
        check(ms.contains("writeIfChanged"), "declares writeIfChanged");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("elems"), "declares field elems");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("force"), "declares field force");
        check(fs.contains("isWindows"), "declares field isWindows");
        check(fs.contains("lineSep"), "declares field lineSep");
        check(fs.contains("mangler"), "declares field mangler");
        check(fs.contains("outFile"), "declares field outFile");
        check(fs.contains("processingEnvironment"), "declares field processingEnvironment");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("util"), "declares field util");
        check(hasCtor(c, "com.sun.tools.javah.Util"), "declares ctor(com.sun.tools.javah.Util)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
