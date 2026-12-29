/*
 * @test
 * @summary com.sun.nio.zipfs.ZipPath conformance: hierarchy and declared members via reflection.
 * @run main ZipPathTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ZipPathTest {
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
        Class<?> c = load("com.sun.nio.zipfs.ZipPath");
        check(c.getName().equals("com.sun.nio.zipfs.ZipPath"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.nio.file.Path"), "implements java.nio.file.Path");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkAccess"), "declares checkAccess");
        check(ms.contains("checkPath"), "declares checkPath");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("copyToTarget"), "declares copyToTarget");
        check(ms.contains("createDirectory"), "declares createDirectory");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("deleteIfExists"), "declares deleteIfExists");
        check(ms.contains("endsWith"), "declares endsWith");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("equalsNameAt"), "declares equalsNameAt");
        check(ms.contains("exists"), "declares exists");
        check(ms.contains("getAttributes"), "declares getAttributes");
        check(ms.contains("getFileName"), "declares getFileName");
        check(ms.contains("getFileStore"), "declares getFileStore");
        check(ms.contains("getFileSystem"), "declares getFileSystem");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameCount"), "declares getNameCount");
        check(ms.contains("getParent"), "declares getParent");
        check(ms.contains("getResolved"), "declares getResolved");
        check(ms.contains("getResolvedPath"), "declares getResolvedPath");
        check(ms.contains("getRoot"), "declares getRoot");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("initOffsets"), "declares initOffsets");
        check(ms.contains("isAbsolute"), "declares isAbsolute");
        check(ms.contains("isHidden"), "declares isHidden");
        check(ms.contains("isSameFile"), "declares isSameFile");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("move"), "declares move");
        check(ms.contains("newByteChannel"), "declares newByteChannel");
        check(ms.contains("newDirectoryStream"), "declares newDirectoryStream");
        check(ms.contains("newFileChannel"), "declares newFileChannel");
        check(ms.contains("newInputStream"), "declares newInputStream");
        check(ms.contains("newOutputStream"), "declares newOutputStream");
        check(ms.contains("normalize"), "declares normalize");
        check(ms.contains("readAttributes"), "declares readAttributes");
        check(ms.contains("register"), "declares register");
        check(ms.contains("relativize"), "declares relativize");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("resolve0"), "declares resolve0");
        check(ms.contains("resolveSibling"), "declares resolveSibling");
        check(ms.contains("setAttribute"), "declares setAttribute");
        check(ms.contains("setTimes"), "declares setTimes");
        check(ms.contains("startsWith"), "declares startsWith");
        check(ms.contains("subpath"), "declares subpath");
        check(ms.contains("toAbsolutePath"), "declares toAbsolutePath");
        check(ms.contains("toFile"), "declares toFile");
        check(ms.contains("toRealPath"), "declares toRealPath");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toUri"), "declares toUri");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("hashcode"), "declares field hashcode");
        check(fs.contains("offsets"), "declares field offsets");
        check(fs.contains("path"), "declares field path");
        check(fs.contains("resolved"), "declares field resolved");
        check(fs.contains("zfs"), "declares field zfs");
        check(hasCtor(c, "com.sun.nio.zipfs.ZipFileSystem", "[B"), "declares ctor(com.sun.nio.zipfs.ZipFileSystem,[B)");
        check(hasCtor(c, "com.sun.nio.zipfs.ZipFileSystem", "[B", "boolean"), "declares ctor(com.sun.nio.zipfs.ZipFileSystem,[B,boolean)");
        check(hasCtor(c, "com.sun.nio.zipfs.ZipFileSystem", "java.lang.String"), "declares ctor(com.sun.nio.zipfs.ZipFileSystem,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
