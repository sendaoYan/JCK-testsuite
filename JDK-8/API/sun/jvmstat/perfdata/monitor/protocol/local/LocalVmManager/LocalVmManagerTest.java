/*
 * @test
 * @summary sun.jvmstat.perfdata.monitor.protocol.local.LocalVmManager conformance: hierarchy and declared members via reflection.
 * @run main LocalVmManagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LocalVmManagerTest {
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
        Class<?> c = load("sun.jvmstat.perfdata.monitor.protocol.local.LocalVmManager");
        check(c.getName().equals("sun.jvmstat.perfdata.monitor.protocol.local.LocalVmManager"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("activeVms"), "declares activeVms");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("fileFilter"), "declares field fileFilter");
        check(fs.contains("fileMatcher"), "declares field fileMatcher");
        check(fs.contains("filePattern"), "declares field filePattern");
        check(fs.contains("tmpFileFilter"), "declares field tmpFileFilter");
        check(fs.contains("tmpFileMatcher"), "declares field tmpFileMatcher");
        check(fs.contains("tmpFilePattern"), "declares field tmpFilePattern");
        check(fs.contains("tmpdir"), "declares field tmpdir");
        check(fs.contains("userFilter"), "declares field userFilter");
        check(fs.contains("userMatcher"), "declares field userMatcher");
        check(fs.contains("userName"), "declares field userName");
        check(fs.contains("userPattern"), "declares field userPattern");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
