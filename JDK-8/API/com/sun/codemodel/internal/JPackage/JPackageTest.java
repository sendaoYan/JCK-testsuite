/*
 * @test
 * @summary com.sun.codemodel.internal.JPackage conformance: hierarchy and declared members via reflection.
 * @run main JPackageTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JPackageTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JPackage");
        check(c.getName().equals("com.sun.codemodel.internal.JPackage"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JAnnotatable"), "implements com.sun.codemodel.internal.JAnnotatable");
        check(in.contains("com.sun.codemodel.internal.JClassContainer"), "implements com.sun.codemodel.internal.JClassContainer");
        check(in.contains("com.sun.codemodel.internal.JDeclaration"), "implements com.sun.codemodel.internal.JDeclaration");
        check(in.contains("com.sun.codemodel.internal.JDocCommentable"), "implements com.sun.codemodel.internal.JDocCommentable");
        check(in.contains("com.sun.codemodel.internal.JGenerable"), "implements com.sun.codemodel.internal.JGenerable");
        check(in.contains("java.lang.Comparable"), "implements java.lang.Comparable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_annotationTypeDeclaration"), "declares _annotationTypeDeclaration");
        check(ms.contains("_class"), "declares _class");
        check(ms.contains("_enum"), "declares _enum");
        check(ms.contains("_getClass"), "declares _getClass");
        check(ms.contains("_interface"), "declares _interface");
        check(ms.contains("addResourceFile"), "declares addResourceFile");
        check(ms.contains("annotate"), "declares annotate");
        check(ms.contains("annotate2"), "declares annotate2");
        check(ms.contains("annotations"), "declares annotations");
        check(ms.contains("build"), "declares build");
        check(ms.contains("classes"), "declares classes");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("countArtifacts"), "declares countArtifacts");
        check(ms.contains("createJavaSourceFileWriter"), "declares createJavaSourceFileWriter");
        check(ms.contains("declare"), "declares declare");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getPackage"), "declares getPackage");
        check(ms.contains("hasResourceFile"), "declares hasResourceFile");
        check(ms.contains("isClass"), "declares isClass");
        check(ms.contains("isDefined"), "declares isDefined");
        check(ms.contains("isPackage"), "declares isPackage");
        check(ms.contains("isUnnamed"), "declares isUnnamed");
        check(ms.contains("javadoc"), "declares javadoc");
        check(ms.contains("name"), "declares name");
        check(ms.contains("owner"), "declares owner");
        check(ms.contains("parent"), "declares parent");
        check(ms.contains("parentContainer"), "declares parentContainer");
        check(ms.contains("propertyFiles"), "declares propertyFiles");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("subPackage"), "declares subPackage");
        check(ms.contains("toPath"), "declares toPath");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotations"), "declares field annotations");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("jdoc"), "declares field jdoc");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("owner"), "declares field owner");
        check(fs.contains("resources"), "declares field resources");
        check(fs.contains("upperCaseClassMap"), "declares field upperCaseClassMap");
        check(hasCtor(c, "java.lang.String", "com.sun.codemodel.internal.JCodeModel"), "declares ctor(java.lang.String,com.sun.codemodel.internal.JCodeModel)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
