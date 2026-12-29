/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.ClassUseWriter conformance: hierarchy and declared members via reflection.
 * @run main ClassUseWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassUseWriterTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.ClassUseWriter");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.ClassUseWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.SubWriterHolderWriter"), "superclass com.sun.tools.doclets.formats.html.SubWriterHolderWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClassList"), "declares addClassList");
        check(ms.contains("addClassUse"), "declares addClassUse");
        check(ms.contains("addPackageAnnotationList"), "declares addPackageAnnotationList");
        check(ms.contains("addPackageList"), "declares addPackageList");
        check(ms.contains("addPackageUse"), "declares addPackageUse");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generateClassUseFile"), "declares generateClassUseFile");
        check(ms.contains("getClassUseHeader"), "declares getClassUseHeader");
        check(ms.contains("getNavLinkClass"), "declares getNavLinkClass");
        check(ms.contains("getNavLinkClassUse"), "declares getNavLinkClassUse");
        check(ms.contains("getNavLinkPackage"), "declares getNavLinkPackage");
        check(ms.contains("getNavLinkTree"), "declares getNavLinkTree");
        check(ms.contains("pkgDivide"), "declares pkgDivide");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classSubWriter"), "declares field classSubWriter");
        check(fs.contains("classUseTableSummary"), "declares field classUseTableSummary");
        check(fs.contains("classdoc"), "declares field classdoc");
        check(fs.contains("constrSubWriter"), "declares field constrSubWriter");
        check(fs.contains("constructorUseTableSummary"), "declares field constructorUseTableSummary");
        check(fs.contains("fieldSubWriter"), "declares field fieldSubWriter");
        check(fs.contains("fieldUseTableSummary"), "declares field fieldUseTableSummary");
        check(fs.contains("methodSubWriter"), "declares field methodSubWriter");
        check(fs.contains("methodUseTableSummary"), "declares field methodUseTableSummary");
        check(fs.contains("pkgSet"), "declares field pkgSet");
        check(fs.contains("pkgToClassAnnotations"), "declares field pkgToClassAnnotations");
        check(fs.contains("pkgToClassTypeParameter"), "declares field pkgToClassTypeParameter");
        check(fs.contains("pkgToConstructorAnnotations"), "declares field pkgToConstructorAnnotations");
        check(fs.contains("pkgToConstructorArgTypeParameter"), "declares field pkgToConstructorArgTypeParameter");
        check(fs.contains("pkgToConstructorArgs"), "declares field pkgToConstructorArgs");
        check(fs.contains("pkgToConstructorParameterAnnotations"), "declares field pkgToConstructorParameterAnnotations");
        check(fs.contains("pkgToConstructorThrows"), "declares field pkgToConstructorThrows");
        check(fs.contains("pkgToField"), "declares field pkgToField");
        check(fs.contains("pkgToFieldAnnotations"), "declares field pkgToFieldAnnotations");
        check(fs.contains("pkgToFieldTypeParameter"), "declares field pkgToFieldTypeParameter");
        check(fs.contains("pkgToImplementingClass"), "declares field pkgToImplementingClass");
        check(fs.contains("pkgToMethodAnnotations"), "declares field pkgToMethodAnnotations");
        check(fs.contains("pkgToMethodArgTypeParameter"), "declares field pkgToMethodArgTypeParameter");
        check(fs.contains("pkgToMethodArgs"), "declares field pkgToMethodArgs");
        check(fs.contains("pkgToMethodParameterAnnotations"), "declares field pkgToMethodParameterAnnotations");
        check(fs.contains("pkgToMethodReturn"), "declares field pkgToMethodReturn");
        check(fs.contains("pkgToMethodReturnTypeParameter"), "declares field pkgToMethodReturnTypeParameter");
        check(fs.contains("pkgToMethodThrows"), "declares field pkgToMethodThrows");
        check(fs.contains("pkgToMethodTypeParameter"), "declares field pkgToMethodTypeParameter");
        check(fs.contains("pkgToPackageAnnotations"), "declares field pkgToPackageAnnotations");
        check(fs.contains("pkgToSubclass"), "declares field pkgToSubclass");
        check(fs.contains("pkgToSubinterface"), "declares field pkgToSubinterface");
        check(fs.contains("subclassUseTableSummary"), "declares field subclassUseTableSummary");
        check(fs.contains("subinterfaceUseTableSummary"), "declares field subinterfaceUseTableSummary");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.tools.doclets.internal.toolkit.util.ClassUseMapper", "com.sun.tools.doclets.internal.toolkit.util.DocPath", "com.sun.javadoc.ClassDoc"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.tools.doclets.internal.toolkit.util.ClassUseMapper,com.sun.tools.doclets.internal.toolkit.util.DocPath,com.sun.javadoc.ClassDoc)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
