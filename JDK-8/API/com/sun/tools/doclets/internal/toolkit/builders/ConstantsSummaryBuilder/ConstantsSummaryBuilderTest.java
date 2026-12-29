/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.builders.ConstantsSummaryBuilder conformance: hierarchy and declared members via reflection.
 * @run main ConstantsSummaryBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConstantsSummaryBuilderTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.builders.ConstantsSummaryBuilder");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.builders.ConstantsSummaryBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder"), "superclass com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("build"), "declares build");
        check(ms.contains("buildClassConstantSummary"), "declares buildClassConstantSummary");
        check(ms.contains("buildConstantMembers"), "declares buildConstantMembers");
        check(ms.contains("buildConstantSummaries"), "declares buildConstantSummaries");
        check(ms.contains("buildConstantSummary"), "declares buildConstantSummary");
        check(ms.contains("buildContents"), "declares buildContents");
        check(ms.contains("buildPackageHeader"), "declares buildPackageHeader");
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("hasConstantField"), "declares hasConstantField");
        check(ms.contains("hasPrintedPackageIndex"), "declares hasPrintedPackageIndex");
        check(ms.contains("parsePackageName"), "declares parsePackageName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MAX_CONSTANT_VALUE_INDEX_LENGTH"), "declares field MAX_CONSTANT_VALUE_INDEX_LENGTH");
        check(fs.contains("ROOT"), "declares field ROOT");
        check(fs.contains("classDocsWithConstFields"), "declares field classDocsWithConstFields");
        check(fs.contains("contentTree"), "declares field contentTree");
        check(fs.contains("currentClass"), "declares field currentClass");
        check(fs.contains("currentPackage"), "declares field currentPackage");
        check(fs.contains("printedPackageHeaders"), "declares field printedPackageHeaders");
        check(fs.contains("writer"), "declares field writer");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context", "com.sun.tools.doclets.internal.toolkit.ConstantsSummaryWriter"), "declares ctor(com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context,com.sun.tools.doclets.internal.toolkit.ConstantsSummaryWriter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
