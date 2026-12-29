/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.builders.ProfilePackageSummaryBuilder conformance: hierarchy and declared members via reflection.
 * @run main ProfilePackageSummaryBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ProfilePackageSummaryBuilderTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.builders.ProfilePackageSummaryBuilder");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.builders.ProfilePackageSummaryBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder"), "superclass com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("build"), "declares build");
        check(ms.contains("buildAnnotationTypeSummary"), "declares buildAnnotationTypeSummary");
        check(ms.contains("buildClassSummary"), "declares buildClassSummary");
        check(ms.contains("buildContent"), "declares buildContent");
        check(ms.contains("buildEnumSummary"), "declares buildEnumSummary");
        check(ms.contains("buildErrorSummary"), "declares buildErrorSummary");
        check(ms.contains("buildExceptionSummary"), "declares buildExceptionSummary");
        check(ms.contains("buildInterfaceSummary"), "declares buildInterfaceSummary");
        check(ms.contains("buildPackageDescription"), "declares buildPackageDescription");
        check(ms.contains("buildPackageDoc"), "declares buildPackageDoc");
        check(ms.contains("buildPackageTags"), "declares buildPackageTags");
        check(ms.contains("buildSummary"), "declares buildSummary");
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getName"), "declares getName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ROOT"), "declares field ROOT");
        check(fs.contains("contentTree"), "declares field contentTree");
        check(fs.contains("packageDoc"), "declares field packageDoc");
        check(fs.contains("profileName"), "declares field profileName");
        check(fs.contains("profilePackageWriter"), "declares field profilePackageWriter");
        check(fs.contains("profileValue"), "declares field profileValue");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context", "com.sun.javadoc.PackageDoc", "com.sun.tools.doclets.internal.toolkit.ProfilePackageSummaryWriter", "com.sun.tools.javac.jvm.Profile"), "declares ctor(com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context,com.sun.javadoc.PackageDoc,com.sun.tools.doclets.internal.toolkit.ProfilePackageSummaryWriter,com.sun.tools.javac.jvm.Profile)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
