/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.builders.ClassBuilder conformance: hierarchy and declared members via reflection.
 * @run main ClassBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassBuilderTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.builders.ClassBuilder");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.builders.ClassBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder"), "superclass com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("build"), "declares build");
        check(ms.contains("buildClassDescription"), "declares buildClassDescription");
        check(ms.contains("buildClassDoc"), "declares buildClassDoc");
        check(ms.contains("buildClassInfo"), "declares buildClassInfo");
        check(ms.contains("buildClassSignature"), "declares buildClassSignature");
        check(ms.contains("buildClassTagInfo"), "declares buildClassTagInfo");
        check(ms.contains("buildClassTree"), "declares buildClassTree");
        check(ms.contains("buildConstructorDetails"), "declares buildConstructorDetails");
        check(ms.contains("buildDeprecationInfo"), "declares buildDeprecationInfo");
        check(ms.contains("buildEnumConstantsDetails"), "declares buildEnumConstantsDetails");
        check(ms.contains("buildFieldDetails"), "declares buildFieldDetails");
        check(ms.contains("buildFunctionalInterfaceInfo"), "declares buildFunctionalInterfaceInfo");
        check(ms.contains("buildImplementedInterfacesInfo"), "declares buildImplementedInterfacesInfo");
        check(ms.contains("buildInterfaceUsageInfo"), "declares buildInterfaceUsageInfo");
        check(ms.contains("buildMemberDetails"), "declares buildMemberDetails");
        check(ms.contains("buildMemberSummary"), "declares buildMemberSummary");
        check(ms.contains("buildMethodDetails"), "declares buildMethodDetails");
        check(ms.contains("buildNestedClassInfo"), "declares buildNestedClassInfo");
        check(ms.contains("buildPropertyDetails"), "declares buildPropertyDetails");
        check(ms.contains("buildSubClassInfo"), "declares buildSubClassInfo");
        check(ms.contains("buildSubInterfacesInfo"), "declares buildSubInterfacesInfo");
        check(ms.contains("buildSuperInterfacesInfo"), "declares buildSuperInterfacesInfo");
        check(ms.contains("buildTypeParamInfo"), "declares buildTypeParamInfo");
        check(ms.contains("copyDocFiles"), "declares copyDocFiles");
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getName"), "declares getName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ROOT"), "declares field ROOT");
        check(fs.contains("classDoc"), "declares field classDoc");
        check(fs.contains("contentTree"), "declares field contentTree");
        check(fs.contains("isEnum"), "declares field isEnum");
        check(fs.contains("isInterface"), "declares field isInterface");
        check(fs.contains("writer"), "declares field writer");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context", "com.sun.javadoc.ClassDoc", "com.sun.tools.doclets.internal.toolkit.ClassWriter"), "declares ctor(com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context,com.sun.javadoc.ClassDoc,com.sun.tools.doclets.internal.toolkit.ClassWriter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
