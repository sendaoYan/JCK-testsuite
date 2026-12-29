/*
 * @test
 * @summary com.sun.codemodel.internal.JDefinedClass conformance: hierarchy and declared members via reflection.
 * @run main JDefinedClassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JDefinedClassTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JDefinedClass");
        check(c.getName().equals("com.sun.codemodel.internal.JDefinedClass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JClass"), "superclass com.sun.codemodel.internal.JClass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JAnnotatable"), "implements com.sun.codemodel.internal.JAnnotatable");
        check(in.contains("com.sun.codemodel.internal.JClassContainer"), "implements com.sun.codemodel.internal.JClassContainer");
        check(in.contains("com.sun.codemodel.internal.JDeclaration"), "implements com.sun.codemodel.internal.JDeclaration");
        check(in.contains("com.sun.codemodel.internal.JDocCommentable"), "implements com.sun.codemodel.internal.JDocCommentable");
        check(in.contains("com.sun.codemodel.internal.JGenerifiable"), "implements com.sun.codemodel.internal.JGenerifiable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_annotationTypeDeclaration"), "declares _annotationTypeDeclaration");
        check(ms.contains("_class"), "declares _class");
        check(ms.contains("_enum"), "declares _enum");
        check(ms.contains("_extends"), "declares _extends");
        check(ms.contains("_implements"), "declares _implements");
        check(ms.contains("_interface"), "declares _interface");
        check(ms.contains("_package"), "declares _package");
        check(ms.contains("annotate"), "declares annotate");
        check(ms.contains("annotate2"), "declares annotate2");
        check(ms.contains("annotations"), "declares annotations");
        check(ms.contains("binaryName"), "declares binaryName");
        check(ms.contains("classes"), "declares classes");
        check(ms.contains("constructor"), "declares constructor");
        check(ms.contains("constructors"), "declares constructors");
        check(ms.contains("declare"), "declares declare");
        check(ms.contains("declareBody"), "declares declareBody");
        check(ms.contains("direct"), "declares direct");
        check(ms.contains("enumConstant"), "declares enumConstant");
        check(ms.contains("field"), "declares field");
        check(ms.contains("fields"), "declares fields");
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("generify"), "declares generify");
        check(ms.contains("getClassType"), "declares getClassType");
        check(ms.contains("getClasses"), "declares getClasses");
        check(ms.contains("getConstructor"), "declares getConstructor");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("getPackage"), "declares getPackage");
        check(ms.contains("hide"), "declares hide");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isAnnotationTypeDeclaration"), "declares isAnnotationTypeDeclaration");
        check(ms.contains("isAnonymous"), "declares isAnonymous");
        check(ms.contains("isClass"), "declares isClass");
        check(ms.contains("isHidden"), "declares isHidden");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isPackage"), "declares isPackage");
        check(ms.contains("javadoc"), "declares javadoc");
        check(ms.contains("listClasses"), "declares listClasses");
        check(ms.contains("method"), "declares method");
        check(ms.contains("methods"), "declares methods");
        check(ms.contains("mods"), "declares mods");
        check(ms.contains("name"), "declares name");
        check(ms.contains("outer"), "declares outer");
        check(ms.contains("parentContainer"), "declares parentContainer");
        check(ms.contains("removeField"), "declares removeField");
        check(ms.contains("substituteParams"), "declares substituteParams");
        check(ms.contains("typeParams"), "declares typeParams");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotations"), "declares field annotations");
        check(fs.contains("classType"), "declares field classType");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("constructors"), "declares field constructors");
        check(fs.contains("directBlock"), "declares field directBlock");
        check(fs.contains("enumConstantsByName"), "declares field enumConstantsByName");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("generifiable"), "declares field generifiable");
        check(fs.contains("hideFile"), "declares field hideFile");
        check(fs.contains("init"), "declares field init");
        check(fs.contains("interfaces"), "declares field interfaces");
        check(fs.contains("jdoc"), "declares field jdoc");
        check(fs.contains("metadata"), "declares field metadata");
        check(fs.contains("methods"), "declares field methods");
        check(fs.contains("mods"), "declares field mods");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("outer"), "declares field outer");
        check(fs.contains("superClass"), "declares field superClass");
        check(hasCtor(c, "com.sun.codemodel.internal.JClassContainer", "int", "java.lang.String", "com.sun.codemodel.internal.ClassType"), "declares ctor(com.sun.codemodel.internal.JClassContainer,int,java.lang.String,com.sun.codemodel.internal.ClassType)");
        check(hasCtor(c, "com.sun.codemodel.internal.JCodeModel", "int", "java.lang.String"), "declares ctor(com.sun.codemodel.internal.JCodeModel,int,java.lang.String)");
        check(hasCtor(c, "int", "java.lang.String", "com.sun.codemodel.internal.JClassContainer", "com.sun.codemodel.internal.JCodeModel"), "declares ctor(int,java.lang.String,com.sun.codemodel.internal.JClassContainer,com.sun.codemodel.internal.JCodeModel)");
        check(hasCtor(c, "int", "java.lang.String", "com.sun.codemodel.internal.JClassContainer", "com.sun.codemodel.internal.JCodeModel", "com.sun.codemodel.internal.ClassType"), "declares ctor(int,java.lang.String,com.sun.codemodel.internal.JClassContainer,com.sun.codemodel.internal.JCodeModel,com.sun.codemodel.internal.ClassType)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
