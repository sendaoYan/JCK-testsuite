/*
 * @test
 * @summary com.sun.tools.javac.util.DiagnosticSource conformance: hierarchy and declared members via reflection.
 * @run main DiagnosticSourceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DiagnosticSourceTest {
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
        Class<?> c = load("com.sun.tools.javac.util.DiagnosticSource");
        check(c.getName().equals("com.sun.tools.javac.util.DiagnosticSource"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("findLine"), "declares findLine");
        check(ms.contains("getColumnNumber"), "declares getColumnNumber");
        check(ms.contains("getEndPosTable"), "declares getEndPosTable");
        check(ms.contains("getFile"), "declares getFile");
        check(ms.contains("getLine"), "declares getLine");
        check(ms.contains("getLineNumber"), "declares getLineNumber");
        check(ms.contains("initBuf"), "declares initBuf");
        check(ms.contains("setEndPosTable"), "declares setEndPosTable");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NO_SOURCE"), "declares field NO_SOURCE");
        check(fs.contains("buf"), "declares field buf");
        check(fs.contains("bufLen"), "declares field bufLen");
        check(fs.contains("endPosTable"), "declares field endPosTable");
        check(fs.contains("fileObject"), "declares field fileObject");
        check(fs.contains("line"), "declares field line");
        check(fs.contains("lineStart"), "declares field lineStart");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("refBuf"), "declares field refBuf");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "javax.tools.JavaFileObject", "com.sun.tools.javac.util.AbstractLog"), "declares ctor(javax.tools.JavaFileObject,com.sun.tools.javac.util.AbstractLog)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
