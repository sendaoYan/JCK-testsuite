/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.builders.AnnotationTypeRequiredMemberBuilder conformance: hierarchy and declared members via reflection.
 * @run main AnnotationTypeRequiredMemberBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnnotationTypeRequiredMemberBuilderTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.builders.AnnotationTypeRequiredMemberBuilder");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.builders.AnnotationTypeRequiredMemberBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.builders.AbstractMemberBuilder"), "superclass com.sun.tools.doclets.internal.toolkit.builders.AbstractMemberBuilder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("buildAnnotationTypeMember"), "declares buildAnnotationTypeMember");
        check(ms.contains("buildAnnotationTypeRequiredMember"), "declares buildAnnotationTypeRequiredMember");
        check(ms.contains("buildDeprecationInfo"), "declares buildDeprecationInfo");
        check(ms.contains("buildMemberComments"), "declares buildMemberComments");
        check(ms.contains("buildSignature"), "declares buildSignature");
        check(ms.contains("buildTagInfo"), "declares buildTagInfo");
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getVisibleMemberMap"), "declares getVisibleMemberMap");
        check(ms.contains("getWriter"), "declares getWriter");
        check(ms.contains("hasMembersToDocument"), "declares hasMembersToDocument");
        check(ms.contains("members"), "declares members");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classDoc"), "declares field classDoc");
        check(fs.contains("currentMemberIndex"), "declares field currentMemberIndex");
        check(fs.contains("members"), "declares field members");
        check(fs.contains("visibleMemberMap"), "declares field visibleMemberMap");
        check(fs.contains("writer"), "declares field writer");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context", "com.sun.javadoc.ClassDoc", "com.sun.tools.doclets.internal.toolkit.AnnotationTypeRequiredMemberWriter", "int"), "declares ctor(com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder$Context,com.sun.javadoc.ClassDoc,com.sun.tools.doclets.internal.toolkit.AnnotationTypeRequiredMemberWriter,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
