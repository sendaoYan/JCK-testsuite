/*
 * @test
 * @summary com.sun.tools.javac.file.JavacFileManager conformance: hierarchy and declared members via reflection.
 * @run main JavacFileManagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacFileManagerTest {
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
        Class<?> c = load("com.sun.tools.javac.file.JavacFileManager");
        check(c.getName().equals("com.sun.tools.javac.file.JavacFileManager"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.util.BaseFileManager"), "superclass com.sun.tools.javac.util.BaseFileManager");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.tools.StandardJavaFileManager"), "implements javax.tools.StandardJavaFileManager");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("caseMapCheck"), "declares caseMapCheck");
        check(ms.contains("close"), "declares close");
        check(ms.contains("flush"), "declares flush");
        check(ms.contains("getClassLoader"), "declares getClassLoader");
        check(ms.contains("getClassOutDir"), "declares getClassOutDir");
        check(ms.contains("getDefaultEncodingName"), "declares getDefaultEncodingName");
        check(ms.contains("getFileForInput"), "declares getFileForInput");
        check(ms.contains("getFileForOutput"), "declares getFileForOutput");
        check(ms.contains("getJavaFileForInput"), "declares getJavaFileForInput");
        check(ms.contains("getJavaFileForOutput"), "declares getJavaFileForOutput");
        check(ms.contains("getJavaFileObjects"), "declares getJavaFileObjects");
        check(ms.contains("getJavaFileObjectsFromFiles"), "declares getJavaFileObjectsFromFiles");
        check(ms.contains("getJavaFileObjectsFromStrings"), "declares getJavaFileObjectsFromStrings");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getRegularFile"), "declares getRegularFile");
        check(ms.contains("getRelativeName"), "declares getRelativeName");
        check(ms.contains("getSourceOutDir"), "declares getSourceOutDir");
        check(ms.contains("hasLocation"), "declares hasLocation");
        check(ms.contains("inferBinaryName"), "declares inferBinaryName");
        check(ms.contains("isDefaultBootClassPath"), "declares isDefaultBootClassPath");
        check(ms.contains("isRelativeUri"), "declares isRelativeUri");
        check(ms.contains("isSameFile"), "declares isSameFile");
        check(ms.contains("isValidFile"), "declares isValidFile");
        check(ms.contains("isValidName"), "declares isValidName");
        check(ms.contains("list"), "declares list");
        check(ms.contains("listArchive"), "declares listArchive");
        check(ms.contains("listContainer"), "declares listContainer");
        check(ms.contains("listDirectory"), "declares listDirectory");
        check(ms.contains("openArchive"), "declares openArchive");
        check(ms.contains("preRegister"), "declares preRegister");
        check(ms.contains("printAscii"), "declares printAscii");
        check(ms.contains("setContext"), "declares setContext");
        check(ms.contains("setLocation"), "declares setLocation");
        check(ms.contains("setSymbolFileEnabled"), "declares setSymbolFileEnabled");
        check(ms.contains("testName"), "declares testName");
        check(ms.contains("toArray"), "declares toArray");
        check(ms.contains("validateClassName"), "declares validateClassName");
        check(ms.contains("validatePackageName"), "declares validatePackageName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("archives"), "declares field archives");
        check(fs.contains("contextUseOptimizedZip"), "declares field contextUseOptimizedZip");
        check(fs.contains("defaultEncodingName"), "declares field defaultEncodingName");
        check(fs.contains("fileSystemIsCaseSensitive"), "declares field fileSystemIsCaseSensitive");
        check(fs.contains("fsInfo"), "declares field fsInfo");
        check(fs.contains("mmappedIO"), "declares field mmappedIO");
        check(fs.contains("sortFiles"), "declares field sortFiles");
        check(fs.contains("sourceOrClass"), "declares field sourceOrClass");
        check(fs.contains("symbolFileEnabled"), "declares field symbolFileEnabled");
        check(fs.contains("symbolFileLocation"), "declares field symbolFileLocation");
        check(fs.contains("symbolFilePrefix"), "declares field symbolFilePrefix");
        check(fs.contains("zipFileIndexCache"), "declares field zipFileIndexCache");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "boolean", "java.nio.charset.Charset"), "declares ctor(com.sun.tools.javac.util.Context,boolean,java.nio.charset.Charset)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
