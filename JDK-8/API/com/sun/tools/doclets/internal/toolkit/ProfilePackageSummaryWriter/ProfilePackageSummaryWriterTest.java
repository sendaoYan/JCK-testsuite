/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.ProfilePackageSummaryWriter conformance: hierarchy and declared members via reflection.
 * @run main ProfilePackageSummaryWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ProfilePackageSummaryWriterTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.ProfilePackageSummaryWriter");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.ProfilePackageSummaryWriter"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClassesSummary"), "declares addClassesSummary");
        check(ms.contains("addPackageDescription"), "declares addPackageDescription");
        check(ms.contains("addPackageFooter"), "declares addPackageFooter");
        check(ms.contains("addPackageTags"), "declares addPackageTags");
        check(ms.contains("close"), "declares close");
        check(ms.contains("getContentHeader"), "declares getContentHeader");
        check(ms.contains("getPackageHeader"), "declares getPackageHeader");
        check(ms.contains("getSummaryHeader"), "declares getSummaryHeader");
        check(ms.contains("printDocument"), "declares printDocument");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
