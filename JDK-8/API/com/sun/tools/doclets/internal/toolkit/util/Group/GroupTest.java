/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.Group conformance: hierarchy and declared members via reflection.
 * @run main GroupTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GroupTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.Group");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.Group"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkPackageGroups"), "declares checkPackageGroups");
        check(ms.contains("foundGroupFormat"), "declares foundGroupFormat");
        check(ms.contains("getGroupList"), "declares getGroupList");
        check(ms.contains("getPkgList"), "declares getPkgList");
        check(ms.contains("groupPackages"), "declares groupPackages");
        check(ms.contains("regExpGroupName"), "declares regExpGroupName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("groupList"), "declares field groupList");
        check(fs.contains("pkgNameGroupMap"), "declares field pkgNameGroupMap");
        check(fs.contains("regExpGroupMap"), "declares field regExpGroupMap");
        check(fs.contains("sortedRegExpList"), "declares field sortedRegExpList");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.Configuration"), "declares ctor(com.sun.tools.doclets.internal.toolkit.Configuration)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
