/*
 * @test
 * @summary com.sun.nio.zipfs.ZipFileAttributes conformance: hierarchy and declared members via reflection.
 * @run main ZipFileAttributesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ZipFileAttributesTest {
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
        Class<?> c = load("com.sun.nio.zipfs.ZipFileAttributes");
        check(c.getName().equals("com.sun.nio.zipfs.ZipFileAttributes"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.nio.file.attribute.BasicFileAttributes"), "implements java.nio.file.attribute.BasicFileAttributes");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("comment"), "declares comment");
        check(ms.contains("compressedSize"), "declares compressedSize");
        check(ms.contains("crc"), "declares crc");
        check(ms.contains("creationTime"), "declares creationTime");
        check(ms.contains("extra"), "declares extra");
        check(ms.contains("fileKey"), "declares fileKey");
        check(ms.contains("isDirectory"), "declares isDirectory");
        check(ms.contains("isOther"), "declares isOther");
        check(ms.contains("isRegularFile"), "declares isRegularFile");
        check(ms.contains("isSymbolicLink"), "declares isSymbolicLink");
        check(ms.contains("lastAccessTime"), "declares lastAccessTime");
        check(ms.contains("lastModifiedTime"), "declares lastModifiedTime");
        check(ms.contains("method"), "declares method");
        check(ms.contains("size"), "declares size");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("e"), "declares field e");
        check(hasCtor(c, "com.sun.nio.zipfs.ZipFileSystem$Entry"), "declares ctor(com.sun.nio.zipfs.ZipFileSystem$Entry)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
