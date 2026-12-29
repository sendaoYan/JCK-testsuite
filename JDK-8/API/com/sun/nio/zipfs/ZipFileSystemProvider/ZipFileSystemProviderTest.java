/*
 * @test
 * @summary com.sun.nio.zipfs.ZipFileSystemProvider conformance: hierarchy and declared members via reflection.
 * @run main ZipFileSystemProviderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ZipFileSystemProviderTest {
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
        Class<?> c = load("com.sun.nio.zipfs.ZipFileSystemProvider");
        check(c.getName().equals("com.sun.nio.zipfs.ZipFileSystemProvider"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.nio.file.spi.FileSystemProvider"), "superclass java.nio.file.spi.FileSystemProvider");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkAccess"), "declares checkAccess");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("createDirectory"), "declares createDirectory");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("ensureFile"), "declares ensureFile");
        check(ms.contains("getFileAttributeView"), "declares getFileAttributeView");
        check(ms.contains("getFileStore"), "declares getFileStore");
        check(ms.contains("getFileSystem"), "declares getFileSystem");
        check(ms.contains("getPath"), "declares getPath");
        check(ms.contains("getScheme"), "declares getScheme");
        check(ms.contains("isHidden"), "declares isHidden");
        check(ms.contains("isSameFile"), "declares isSameFile");
        check(ms.contains("move"), "declares move");
        check(ms.contains("newAsynchronousFileChannel"), "declares newAsynchronousFileChannel");
        check(ms.contains("newByteChannel"), "declares newByteChannel");
        check(ms.contains("newDirectoryStream"), "declares newDirectoryStream");
        check(ms.contains("newFileChannel"), "declares newFileChannel");
        check(ms.contains("newFileSystem"), "declares newFileSystem");
        check(ms.contains("newInputStream"), "declares newInputStream");
        check(ms.contains("newOutputStream"), "declares newOutputStream");
        check(ms.contains("readAttributes"), "declares readAttributes");
        check(ms.contains("readSymbolicLink"), "declares readSymbolicLink");
        check(ms.contains("removeFileSystem"), "declares removeFileSystem");
        check(ms.contains("setAttribute"), "declares setAttribute");
        check(ms.contains("toZipPath"), "declares toZipPath");
        check(ms.contains("uriToPath"), "declares uriToPath");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("filesystems"), "declares field filesystems");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
