/*
 * @test
 * @summary com.sun.tools.javac.file.ZipArchive conformance: hierarchy and declared members via reflection.
 * @run main ZipArchiveTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ZipArchiveTest {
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
        Class<?> c = load("com.sun.tools.javac.file.ZipArchive");
        check(c.getName().equals("com.sun.tools.javac.file.ZipArchive"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.file.JavacFileManager$Archive"), "implements com.sun.tools.javac.file.JavacFileManager$Archive");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addZipEntry"), "declares addZipEntry");
        check(ms.contains("close"), "declares close");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("getAbsoluteFile"), "declares getAbsoluteFile");
        check(ms.contains("getFileObject"), "declares getFileObject");
        check(ms.contains("getFiles"), "declares getFiles");
        check(ms.contains("getSubdirectories"), "declares getSubdirectories");
        check(ms.contains("initMap"), "declares initMap");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("absFileRef"), "declares field absFileRef");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("map"), "declares field map");
        check(fs.contains("zfile"), "declares field zfile");
        check(hasCtor(c, "com.sun.tools.javac.file.JavacFileManager", "java.util.zip.ZipFile"), "declares ctor(com.sun.tools.javac.file.JavacFileManager,java.util.zip.ZipFile)");
        check(hasCtor(c, "com.sun.tools.javac.file.JavacFileManager", "java.util.zip.ZipFile", "boolean"), "declares ctor(com.sun.tools.javac.file.JavacFileManager,java.util.zip.ZipFile,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
