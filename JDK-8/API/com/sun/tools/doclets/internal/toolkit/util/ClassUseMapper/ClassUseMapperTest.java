/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.ClassUseMapper conformance: hierarchy and declared members via reflection.
 * @run main ClassUseMapperTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassUseMapperTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.ClassUseMapper");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.ClassUseMapper"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("addAll"), "declares addAll");
        check(ms.contains("addTypeParameterToMap"), "declares addTypeParameterToMap");
        check(ms.contains("classSet"), "declares classSet");
        check(ms.contains("implementingClasses"), "declares implementingClasses");
        check(ms.contains("mapAnnotations"), "declares mapAnnotations");
        check(ms.contains("mapExecutable"), "declares mapExecutable");
        check(ms.contains("mapTypeParameters"), "declares mapTypeParameters");
        check(ms.contains("packageSet"), "declares packageSet");
        check(ms.contains("refList"), "declares refList");
        check(ms.contains("subclasses"), "declares subclasses");
        check(ms.contains("subinterfaces"), "declares subinterfaces");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotationToFieldDoc"), "declares field annotationToFieldDoc");
        check(fs.contains("classToClass"), "declares field classToClass");
        check(fs.contains("classToClassAnnotations"), "declares field classToClassAnnotations");
        check(fs.contains("classToClassTypeParam"), "declares field classToClassTypeParam");
        check(fs.contains("classToConstructorAnnotations"), "declares field classToConstructorAnnotations");
        check(fs.contains("classToConstructorArgs"), "declares field classToConstructorArgs");
        check(fs.contains("classToConstructorDocArgTypeParam"), "declares field classToConstructorDocArgTypeParam");
        check(fs.contains("classToConstructorParamAnnotation"), "declares field classToConstructorParamAnnotation");
        check(fs.contains("classToConstructorThrows"), "declares field classToConstructorThrows");
        check(fs.contains("classToExecMemberDocAnnotations"), "declares field classToExecMemberDocAnnotations");
        check(fs.contains("classToExecMemberDocArgTypeParam"), "declares field classToExecMemberDocArgTypeParam");
        check(fs.contains("classToExecMemberDocParamAnnotation"), "declares field classToExecMemberDocParamAnnotation");
        check(fs.contains("classToExecMemberDocReturnTypeParam"), "declares field classToExecMemberDocReturnTypeParam");
        check(fs.contains("classToExecMemberDocTypeParam"), "declares field classToExecMemberDocTypeParam");
        check(fs.contains("classToField"), "declares field classToField");
        check(fs.contains("classToFieldDocTypeParam"), "declares field classToFieldDocTypeParam");
        check(fs.contains("classToImplementingClass"), "declares field classToImplementingClass");
        check(fs.contains("classToMethodArgs"), "declares field classToMethodArgs");
        check(fs.contains("classToMethodReturn"), "declares field classToMethodReturn");
        check(fs.contains("classToMethodThrows"), "declares field classToMethodThrows");
        check(fs.contains("classToPackage"), "declares field classToPackage");
        check(fs.contains("classToPackageAnnotations"), "declares field classToPackageAnnotations");
        check(fs.contains("classToSubclass"), "declares field classToSubclass");
        check(fs.contains("classToSubinterface"), "declares field classToSubinterface");
        check(fs.contains("classtree"), "declares field classtree");
        check(hasCtor(c, "com.sun.javadoc.RootDoc", "com.sun.tools.doclets.internal.toolkit.util.ClassTree"), "declares ctor(com.sun.javadoc.RootDoc,com.sun.tools.doclets.internal.toolkit.util.ClassTree)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
