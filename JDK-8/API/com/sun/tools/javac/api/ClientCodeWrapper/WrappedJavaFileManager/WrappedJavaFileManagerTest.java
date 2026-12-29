/*
 * @test
 * @summary com.sun.tools.javac.api.ClientCodeWrapper.WrappedJavaFileManager conformance: hierarchy and declared members via reflection.
 * @run main WrappedJavaFileManagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WrappedJavaFileManagerTest {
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
        Class<?> c = load("com.sun.tools.javac.api.ClientCodeWrapper$WrappedJavaFileManager");
        check(c.getName().equals("com.sun.tools.javac.api.ClientCodeWrapper$WrappedJavaFileManager"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.tools.JavaFileManager"), "implements javax.tools.JavaFileManager");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("close"), "declares close");
        check(ms.contains("flush"), "declares flush");
        check(ms.contains("getClassLoader"), "declares getClassLoader");
        check(ms.contains("getFileForInput"), "declares getFileForInput");
        check(ms.contains("getFileForOutput"), "declares getFileForOutput");
        check(ms.contains("getJavaFileForInput"), "declares getJavaFileForInput");
        check(ms.contains("getJavaFileForOutput"), "declares getJavaFileForOutput");
        check(ms.contains("handleOption"), "declares handleOption");
        check(ms.contains("hasLocation"), "declares hasLocation");
        check(ms.contains("inferBinaryName"), "declares inferBinaryName");
        check(ms.contains("isSameFile"), "declares isSameFile");
        check(ms.contains("isSupportedOption"), "declares isSupportedOption");
        check(ms.contains("list"), "declares list");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("clientJavaFileManager"), "declares field clientJavaFileManager");
        check(hasCtor(c, "com.sun.tools.javac.api.ClientCodeWrapper", "javax.tools.JavaFileManager"), "declares ctor(com.sun.tools.javac.api.ClientCodeWrapper,javax.tools.JavaFileManager)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
