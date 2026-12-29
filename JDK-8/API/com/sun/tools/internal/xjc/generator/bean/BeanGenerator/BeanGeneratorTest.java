/*
 * @test
 * @summary com.sun.tools.internal.xjc.generator.bean.BeanGenerator conformance: hierarchy and declared members via reflection.
 * @run main BeanGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BeanGeneratorTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.generator.bean.BeanGenerator");
        check(c.getName().equals("com.sun.tools.internal.xjc.generator.bean.BeanGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.outline.Outline"), "implements com.sun.tools.internal.xjc.outline.Outline");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addRuntime"), "declares addRuntime");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generateAdapterIfNecessary"), "declares generateAdapterIfNecessary");
        check(ms.contains("generateAttributeWildcard"), "declares generateAttributeWildcard");
        check(ms.contains("generateClassBody"), "declares generateClassBody");
        check(ms.contains("generateClassDef"), "declares generateClassDef");
        check(ms.contains("generateClassList"), "declares generateClassList");
        check(ms.contains("generateEnumBody"), "declares generateEnumBody");
        check(ms.contains("generateEnumDef"), "declares generateEnumDef");
        check(ms.contains("generateFieldDecl"), "declares generateFieldDecl");
        check(ms.contains("generateStaticClass"), "declares generateStaticClass");
        check(ms.contains("getAllPackageContexts"), "declares getAllPackageContexts");
        check(ms.contains("getClassFactory"), "declares getClassFactory");
        check(ms.contains("getClasses"), "declares getClasses");
        check(ms.contains("getClazz"), "declares getClazz");
        check(ms.contains("getCodeModel"), "declares getCodeModel");
        check(ms.contains("getContainer"), "declares getContainer");
        check(ms.contains("getElement"), "declares getElement");
        check(ms.contains("getEnum"), "declares getEnum");
        check(ms.contains("getEnums"), "declares getEnums");
        check(ms.contains("getErrorReceiver"), "declares getErrorReceiver");
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("getModel"), "declares getModel");
        check(ms.contains("getPackageContext"), "declares getPackageContext");
        check(ms.contains("getShortName"), "declares getShortName");
        check(ms.contains("getUsedPackages"), "declares getUsedPackages");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("writeTypeName"), "declares writeTypeName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("codeModel"), "declares field codeModel");
        check(fs.contains("codeModelClassFactory"), "declares field codeModelClassFactory");
        check(fs.contains("elements"), "declares field elements");
        check(fs.contains("enums"), "declares field enums");
        check(fs.contains("errorReceiver"), "declares field errorReceiver");
        check(fs.contains("exposedContainerBuilder"), "declares field exposedContainerBuilder");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("generatedRuntime"), "declares field generatedRuntime");
        check(fs.contains("implContainerBuilder"), "declares field implContainerBuilder");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("packageContexts"), "declares field packageContexts");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "com.sun.tools.internal.xjc.ErrorReceiver"), "declares ctor(com.sun.tools.internal.xjc.model.Model,com.sun.tools.internal.xjc.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
