/*
 * @test
 * @summary com.sun.nio.zipfs.ZipFileSystem conformance: hierarchy and declared members via reflection.
 * @run main ZipFileSystemTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ZipFileSystemTest {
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
    static boolean anyMatch(Set<String> s, String regex) { for (String x : s) if (x.matches(regex)) return true; return false; }
    public static void main(String[] args) throws Exception {
        Class<?> c = load("com.sun.nio.zipfs.ZipFileSystem");
        check(c.getName().equals("com.sun.nio.zipfs.ZipFileSystem"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.nio.file.FileSystem"), "superclass java.nio.file.FileSystem");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addToTree"), "declares addToTree");
        check(ms.contains("beginRead"), "declares beginRead");
        check(ms.contains("beginWrite"), "declares beginWrite");
        check(ms.contains("buildNodeTree"), "declares buildNodeTree");
        check(ms.contains("checkOptions"), "declares checkOptions");
        check(ms.contains("checkParents"), "declares checkParents");
        check(ms.contains("checkWritable"), "declares checkWritable");
        check(ms.contains("close"), "declares close");
        check(ms.contains("copyFile"), "declares copyFile");
        check(ms.contains("copyLOCEntry"), "declares copyLOCEntry");
        check(ms.contains("copyStream"), "declares copyStream");
        check(ms.contains("createDirectory"), "declares createDirectory");
        check(ms.contains("createTempFileInSameDirectoryAs"), "declares createTempFileInSameDirectoryAs");
        check(ms.contains("deleteFile"), "declares deleteFile");
        check(ms.contains("endRead"), "declares endRead");
        check(ms.contains("endWrite"), "declares endWrite");
        check(ms.contains("ensureOpen"), "declares ensureOpen");
        check(ms.contains("exists"), "declares exists");
        check(ms.contains("finalize"), "declares finalize");
        check(ms.contains("findEND"), "declares findEND");
        check(ms.contains("getBytes"), "declares getBytes");
        check(ms.contains("getDataPos"), "declares getDataPos");
        check(ms.contains("getDefaultDir"), "declares getDefaultDir");
        check(ms.contains("getDeflater"), "declares getDeflater");
        check(ms.contains("getEntry0"), "declares getEntry0");
        check(ms.contains("getFileAttributes"), "declares getFileAttributes");
        check(ms.contains("getFileStore"), "declares getFileStore");
        check(ms.contains("getFileStores"), "declares getFileStores");
        check(ms.contains("getInflater"), "declares getInflater");
        check(ms.contains("getInode"), "declares getInode");
        check(ms.contains("getInputStream"), "declares getInputStream");
        check(ms.contains("getOutputStream"), "declares getOutputStream");
        check(ms.contains("getParent"), "declares getParent");
        check(ms.contains("getPath"), "declares getPath");
        check(ms.contains("getPathMatcher"), "declares getPathMatcher");
        check(ms.contains("getPosixAttributes"), "declares getPosixAttributes");
        check(ms.contains("getRootDirectories"), "declares getRootDirectories");
        check(ms.contains("getSeparator"), "declares getSeparator");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("getTempPathForEntry"), "declares getTempPathForEntry");
        check(ms.contains("getUserPrincipalLookupService"), "declares getUserPrincipalLookupService");
        check(ms.contains("getZipFile"), "declares getZipFile");
        check(ms.contains("initCEN"), "declares initCEN");
        check(ms.contains("isDirectory"), "declares isDirectory");
        check(ms.contains("isOpen"), "declares isOpen");
        check(ms.contains("isReadOnly"), "declares isReadOnly");
        check(ms.contains("iteratorOf"), "declares iteratorOf");
        check(ms.contains("newByteChannel"), "declares newByteChannel");
        check(ms.contains("newFileChannel"), "declares newFileChannel");
        check(ms.contains("newInputStream"), "declares newInputStream");
        check(ms.contains("newOutputStream"), "declares newOutputStream");
        check(ms.contains("newWatchService"), "declares newWatchService");
        check(ms.contains("provider"), "declares provider");
        check(anyMatch(ms, "read(Fully|NBytes)?At"), "declares byte-read-at method (readFullyAt/readAt/readNBytesAt)");
        check(ms.contains("releaseDeflater"), "declares releaseDeflater");
        check(ms.contains("releaseInflater"), "declares releaseInflater");
        check(ms.contains("removeFromTree"), "declares removeFromTree");
        check(ms.contains("removeTempPathForEntry"), "declares removeTempPathForEntry");
        check(ms.contains("setTimes"), "declares setTimes");
        check(ms.contains("supportedFileAttributeViews"), "declares supportedFileAttributeViews");
        check(ms.contains("sync"), "declares sync");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toZipPath"), "declares toZipPath");
        check(ms.contains("update"), "declares update");
        check(ms.contains("updateDelete"), "declares updateDelete");
        check(ms.contains("zerror"), "declares zerror");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("GLOB_SYNTAX"), "declares field GLOB_SYNTAX");
        check(fs.contains("LOOKUPKEY"), "declares field LOOKUPKEY");
        check(fs.contains("MAX_FLATER"), "declares field MAX_FLATER");
        check(fs.contains("REGEX_SYNTAX"), "declares field REGEX_SYNTAX");
        check(fs.contains("ROOTPATH"), "declares field ROOTPATH");
        check(fs.contains("cen"), "declares field cen");
        check(fs.contains("ch"), "declares field ch");
        check(fs.contains("createNew"), "declares field createNew");
        check(fs.contains("defaultDir"), "declares field defaultDir");
        check(fs.contains("defaultdir"), "declares field defaultdir");
        check(fs.contains("deflaters"), "declares field deflaters");
        check(fs.contains("end"), "declares field end");
        check(fs.contains("exChClosers"), "declares field exChClosers");
        check(fs.contains("hasUpdate"), "declares field hasUpdate");
        check(fs.contains("inflaters"), "declares field inflaters");
        check(fs.contains("inodes"), "declares field inodes");
        check(fs.contains("isOpen"), "declares field isOpen");
        check(fs.contains("isWindows"), "declares field isWindows");
        check(fs.contains("locpos"), "declares field locpos");
        check(fs.contains("nameEncoding"), "declares field nameEncoding");
        check(fs.contains("provider"), "declares field provider");
        check(fs.contains("readOnly"), "declares field readOnly");
        check(fs.contains("root"), "declares field root");
        check(fs.contains("rwlock"), "declares field rwlock");
        check(fs.contains("streams"), "declares field streams");
        check(fs.contains("supportedFileAttributeViews"), "declares field supportedFileAttributeViews");
        check(fs.contains("tempFileCreationThreshold"), "declares field tempFileCreationThreshold");
        check(fs.contains("tmppaths"), "declares field tmppaths");
        check(fs.contains("useTempFile"), "declares field useTempFile");
        check(fs.contains("zc"), "declares field zc");
        check(fs.contains("zfpath"), "declares field zfpath");
        check(hasCtor(c, "com.sun.nio.zipfs.ZipFileSystemProvider", "java.nio.file.Path", "java.util.Map"), "declares ctor(com.sun.nio.zipfs.ZipFileSystemProvider,java.nio.file.Path,java.util.Map)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
