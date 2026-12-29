/*
 * @test
 * @summary com.sun.tools.javac.file.ZipFileIndex conformance: hierarchy and declared members via reflection.
 * @run main ZipFileIndexTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ZipFileIndexTest {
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
        Class<?> c = load("com.sun.tools.javac.file.ZipFileIndex");
        check(c.getName().equals("com.sun.tools.javac.file.ZipFileIndex"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkIndex"), "declares checkIndex");
        check(ms.contains("cleanupState"), "declares cleanupState");
        check(ms.contains("close"), "declares close");
        check(ms.contains("closeFile"), "declares closeFile");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("finalize"), "declares finalize");
        check(ms.contains("get2ByteLittleEndian"), "declares get2ByteLittleEndian");
        check(ms.contains("get4ByteLittleEndian"), "declares get4ByteLittleEndian");
        check(ms.contains("getAbsoluteFile"), "declares getAbsoluteFile");
        check(ms.contains("getAllDirectories"), "declares getAllDirectories");
        check(ms.contains("getDirectories"), "declares getDirectories");
        check(ms.contains("getFiles"), "declares getFiles");
        check(ms.contains("getHeader"), "declares getHeader");
        check(ms.contains("getIndexFile"), "declares getIndexFile");
        check(ms.contains("getLastModified"), "declares getLastModified");
        check(ms.contains("getRelativeDirectory"), "declares getRelativeDirectory");
        check(ms.contains("getZipFile"), "declares getZipFile");
        check(ms.contains("getZipFileLastModified"), "declares getZipFileLastModified");
        check(ms.contains("getZipIndexEntry"), "declares getZipIndexEntry");
        check(ms.contains("inflate"), "declares inflate");
        check(ms.contains("isDirectory"), "declares isDirectory");
        check(ms.contains("isOpen"), "declares isOpen");
        check(ms.contains("isUpToDate"), "declares isUpToDate");
        check(ms.contains("length"), "declares length");
        check(ms.contains("openFile"), "declares openFile");
        check(ms.contains("read"), "declares read");
        check(ms.contains("readBytes"), "declares readBytes");
        check(ms.contains("readIndex"), "declares readIndex");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("writeIndex"), "declares writeIndex");
        check(ms.contains("writeZipIndex"), "declares writeZipIndex");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MAX_CHAR"), "declares field MAX_CHAR");
        check(fs.contains("MIN_CHAR"), "declares field MIN_CHAR");
        check(fs.contains("NON_BATCH_MODE"), "declares field NON_BATCH_MODE");
        check(fs.contains("NOT_MODIFIED"), "declares field NOT_MODIFIED");
        check(fs.contains("absFileRef"), "declares field absFileRef");
        check(fs.contains("allDirs"), "declares field allDirs");
        check(fs.contains("directories"), "declares field directories");
        check(fs.contains("entries"), "declares field entries");
        check(fs.contains("hasPopulatedData"), "declares field hasPopulatedData");
        check(fs.contains("inflaterRef"), "declares field inflaterRef");
        check(fs.contains("lastReferenceTimeStamp"), "declares field lastReferenceTimeStamp");
        check(fs.contains("preindexedCacheLocation"), "declares field preindexedCacheLocation");
        check(fs.contains("readFromIndex"), "declares field readFromIndex");
        check(fs.contains("relativeDirectoryCache"), "declares field relativeDirectoryCache");
        check(fs.contains("symbolFilePrefix"), "declares field symbolFilePrefix");
        check(fs.contains("symbolFilePrefixLength"), "declares field symbolFilePrefixLength");
        check(fs.contains("triedToReadIndex"), "declares field triedToReadIndex");
        check(fs.contains("usePreindexedCache"), "declares field usePreindexedCache");
        check(fs.contains("writeIndex"), "declares field writeIndex");
        check(fs.contains("zipFile"), "declares field zipFile");
        check(fs.contains("zipFileLastModified"), "declares field zipFileLastModified");
        check(fs.contains("zipIndexFile"), "declares field zipIndexFile");
        check(fs.contains("zipRandomFile"), "declares field zipRandomFile");
        check(hasCtor(c, "java.io.File", "com.sun.tools.javac.file.RelativePath$RelativeDirectory", "boolean", "boolean", "java.lang.String"), "declares ctor(java.io.File,com.sun.tools.javac.file.RelativePath$RelativeDirectory,boolean,boolean,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
