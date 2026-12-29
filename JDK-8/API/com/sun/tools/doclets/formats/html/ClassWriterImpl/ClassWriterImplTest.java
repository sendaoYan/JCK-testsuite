/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.ClassWriterImpl conformance: hierarchy and declared members via reflection.
 * @run main ClassWriterImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassWriterImplTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.ClassWriterImpl");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.ClassWriterImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.SubWriterHolderWriter"), "superclass com.sun.tools.doclets.formats.html.SubWriterHolderWriter");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.doclets.internal.toolkit.ClassWriter"), "implements com.sun.tools.doclets.internal.toolkit.ClassWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClassDeprecationInfo"), "declares addClassDeprecationInfo");
        check(ms.contains("addClassDescription"), "declares addClassDescription");
        check(ms.contains("addClassSignature"), "declares addClassSignature");
        check(ms.contains("addClassTagInfo"), "declares addClassTagInfo");
        check(ms.contains("addClassTree"), "declares addClassTree");
        check(ms.contains("addFooter"), "declares addFooter");
        check(ms.contains("addFunctionalInterfaceInfo"), "declares addFunctionalInterfaceInfo");
        check(ms.contains("addImplementedInterfacesInfo"), "declares addImplementedInterfacesInfo");
        check(ms.contains("addInterfaceUsageInfo"), "declares addInterfaceUsageInfo");
        check(ms.contains("addNavGap"), "declares addNavGap");
        check(ms.contains("addNestedClassInfo"), "declares addNestedClassInfo");
        check(ms.contains("addSubClassInfo"), "declares addSubClassInfo");
        check(ms.contains("addSubInterfacesInfo"), "declares addSubInterfacesInfo");
        check(ms.contains("addSummaryDetailLinks"), "declares addSummaryDetailLinks");
        check(ms.contains("addSuperInterfacesInfo"), "declares addSuperInterfacesInfo");
        check(ms.contains("addTypeParamInfo"), "declares addTypeParamInfo");
        check(ms.contains("getClassContentHeader"), "declares getClassContentHeader");
        check(ms.contains("getClassDoc"), "declares getClassDoc");
        check(ms.contains("getClassInfo"), "declares getClassInfo");
        check(ms.contains("getClassInfoTreeHeader"), "declares getClassInfoTreeHeader");
        check(ms.contains("getClassInheritenceTree"), "declares getClassInheritenceTree");
        check(ms.contains("getClassLinks"), "declares getClassLinks");
        check(ms.contains("getHeader"), "declares getHeader");
        check(ms.contains("getNavDetailLinks"), "declares getNavDetailLinks");
        check(ms.contains("getNavLinkClass"), "declares getNavLinkClass");
        check(ms.contains("getNavLinkClassUse"), "declares getNavLinkClassUse");
        check(ms.contains("getNavLinkNext"), "declares getNavLinkNext");
        check(ms.contains("getNavLinkPackage"), "declares getNavLinkPackage");
        check(ms.contains("getNavLinkPrevious"), "declares getNavLinkPrevious");
        check(ms.contains("getNavLinkTree"), "declares getNavLinkTree");
        check(ms.contains("getNavSummaryLinks"), "declares getNavSummaryLinks");
        check(ms.contains("getTreeForClassHelper"), "declares getTreeForClassHelper");
        check(ms.contains("isFunctionalInterface"), "declares isFunctionalInterface");
        check(ms.contains("printDocument"), "declares printDocument");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classDoc"), "declares field classDoc");
        check(fs.contains("classtree"), "declares field classtree");
        check(fs.contains("next"), "declares field next");
        check(fs.contains("prev"), "declares field prev");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.javadoc.ClassDoc", "com.sun.javadoc.ClassDoc", "com.sun.javadoc.ClassDoc", "com.sun.tools.doclets.internal.toolkit.util.ClassTree"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.javadoc.ClassDoc,com.sun.javadoc.ClassDoc,com.sun.javadoc.ClassDoc,com.sun.tools.doclets.internal.toolkit.util.ClassTree)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
