/*
 * @test
 * @summary com.sun.tools.javac.nio.JavacPathFileManager conformance: hierarchy and declared members via reflection.
 * @run main JavacPathFileManagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacPathFileManagerTest {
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
        Class<?> c = load("com.sun.tools.javac.nio.JavacPathFileManager");
        check(c.getName().equals("com.sun.tools.javac.nio.JavacPathFileManager"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.util.BaseFileManager"), "superclass com.sun.tools.javac.util.BaseFileManager");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.nio.PathFileManager"), "implements com.sun.tools.javac.nio.PathFileManager");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkOutputPath"), "declares checkOutputPath");
        check(ms.contains("close"), "declares close");
        check(ms.contains("flush"), "declares flush");
        check(ms.contains("getBaseName"), "declares getBaseName");
        check(ms.contains("getClassLoader"), "declares getClassLoader");
        check(ms.contains("getDefaultFileSystem"), "declares getDefaultFileSystem");
        check(ms.contains("getFileForInput"), "declares getFileForInput");
        check(ms.contains("getFileForOutput"), "declares getFileForOutput");
        check(ms.contains("getFileSystem"), "declares getFileSystem");
        check(ms.contains("getJavaFileForInput"), "declares getJavaFileForInput");
        check(ms.contains("getJavaFileForOutput"), "declares getJavaFileForOutput");
        check(ms.contains("getJavaFileObjects"), "declares getJavaFileObjects");
        check(ms.contains("getJavaFileObjectsFromPaths"), "declares getJavaFileObjectsFromPaths");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getOutputLocation"), "declares getOutputLocation");
        check(ms.contains("getPath"), "declares getPath");
        check(ms.contains("getRelativePath"), "declares getRelativePath");
        check(ms.contains("hasLocation"), "declares hasLocation");
        check(ms.contains("inferBinaryName"), "declares inferBinaryName");
        check(ms.contains("isDefaultBootClassPath"), "declares isDefaultBootClassPath");
        check(ms.contains("isDirectory"), "declares isDirectory");
        check(ms.contains("isSameFile"), "declares isSameFile");
        check(ms.contains("lazyInitSearchPaths"), "declares lazyInitSearchPaths");
        check(ms.contains("list"), "declares list");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("setContext"), "declares setContext");
        check(ms.contains("setDefaultFileSystem"), "declares setDefaultFileSystem");
        check(ms.contains("setDefaultForLocation"), "declares setDefaultForLocation");
        check(ms.contains("setLocation"), "declares setLocation");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("defaultFileSystem"), "declares field defaultFileSystem");
        check(fs.contains("fileSystems"), "declares field fileSystems");
        check(fs.contains("inited"), "declares field inited");
        check(fs.contains("pathsForLocation"), "declares field pathsForLocation");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "boolean", "java.nio.charset.Charset"), "declares ctor(com.sun.tools.javac.util.Context,boolean,java.nio.charset.Charset)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
