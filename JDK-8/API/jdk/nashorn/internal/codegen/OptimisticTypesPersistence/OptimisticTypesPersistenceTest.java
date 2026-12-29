/*
 * @test
 * @summary jdk.nashorn.internal.codegen.OptimisticTypesPersistence conformance: hierarchy and declared members via reflection.
 * @run main OptimisticTypesPersistenceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptimisticTypesPersistenceTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.OptimisticTypesPersistence");
        check(c.getName().equals("jdk.nashorn.internal.codegen.OptimisticTypesPersistence"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createBaseCacheDir"), "declares createBaseCacheDir");
        check(ms.contains("createBaseCacheDirPrivileged"), "declares createBaseCacheDirPrivileged");
        check(ms.contains("createCacheDir"), "declares createCacheDir");
        check(ms.contains("createCacheDirPrivileged"), "declares createCacheDirPrivileged");
        check(ms.contains("createLockArray"), "declares createLockArray");
        check(ms.contains("doCleanup"), "declares doCleanup");
        check(ms.contains("exceptionToString"), "declares exceptionToString");
        check(ms.contains("getAllRegularFilesInLastModifiedOrder"), "declares getAllRegularFilesInLastModifiedOrder");
        check(ms.contains("getFileLock"), "declares getFileLock");
        check(ms.contains("getLastModifiedClassFile"), "declares getLastModifiedClassFile");
        check(ms.contains("getLocationDescriptor"), "declares getLocationDescriptor");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("getMaxFiles"), "declares getMaxFiles");
        check(ms.contains("getSystemCacheDir"), "declares getSystemCacheDir");
        check(ms.contains("getVersionDirName"), "declares getVersionDirName");
        check(ms.contains("isSymbolicLink"), "declares isSymbolicLink");
        check(ms.contains("load"), "declares load");
        check(ms.contains("reportError"), "declares reportError");
        check(ms.contains("scheduleCleanup"), "declares scheduleCleanup");
        check(ms.contains("store"), "declares store");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLEANUP_DELAY"), "declares field CLEANUP_DELAY");
        check(fs.contains("DEFAULT_CACHE_SUBDIR_NAME"), "declares field DEFAULT_CACHE_SUBDIR_NAME");
        check(fs.contains("DEFAULT_CLEANUP_DELAY"), "declares field DEFAULT_CLEANUP_DELAY");
        check(fs.contains("DEFAULT_MAX_FILES"), "declares field DEFAULT_MAX_FILES");
        check(fs.contains("ERROR_REPORT_THRESHOLD"), "declares field ERROR_REPORT_THRESHOLD");
        check(fs.contains("MAX_FILES"), "declares field MAX_FILES");
        check(fs.contains("UNLIMITED_FILES"), "declares field UNLIMITED_FILES");
        check(fs.contains("baseCacheDir"), "declares field baseCacheDir");
        check(fs.contains("cacheDir"), "declares field cacheDir");
        check(fs.contains("cleanupTimer"), "declares field cleanupTimer");
        check(fs.contains("lastReportedError"), "declares field lastReportedError");
        check(fs.contains("locks"), "declares field locks");
        check(fs.contains("scheduledCleanup"), "declares field scheduledCleanup");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
