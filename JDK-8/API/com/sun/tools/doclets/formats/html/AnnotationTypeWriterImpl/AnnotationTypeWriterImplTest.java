/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.AnnotationTypeWriterImpl conformance: hierarchy and declared members via reflection.
 * @run main AnnotationTypeWriterImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnnotationTypeWriterImplTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.AnnotationTypeWriterImpl");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.AnnotationTypeWriterImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.SubWriterHolderWriter"), "superclass com.sun.tools.doclets.formats.html.SubWriterHolderWriter");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.doclets.internal.toolkit.AnnotationTypeWriter"), "implements com.sun.tools.doclets.internal.toolkit.AnnotationTypeWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAnnotationTypeDeprecationInfo"), "declares addAnnotationTypeDeprecationInfo");
        check(ms.contains("addAnnotationTypeDescription"), "declares addAnnotationTypeDescription");
        check(ms.contains("addAnnotationTypeSignature"), "declares addAnnotationTypeSignature");
        check(ms.contains("addAnnotationTypeTagInfo"), "declares addAnnotationTypeTagInfo");
        check(ms.contains("addFooter"), "declares addFooter");
        check(ms.contains("addNavGap"), "declares addNavGap");
        check(ms.contains("addNavSummaryLink"), "declares addNavSummaryLink");
        check(ms.contains("addSummaryDetailLinks"), "declares addSummaryDetailLinks");
        check(ms.contains("getAnnotationContentHeader"), "declares getAnnotationContentHeader");
        check(ms.contains("getAnnotationInfo"), "declares getAnnotationInfo");
        check(ms.contains("getAnnotationInfoTreeHeader"), "declares getAnnotationInfoTreeHeader");
        check(ms.contains("getAnnotationTypeDoc"), "declares getAnnotationTypeDoc");
        check(ms.contains("getHeader"), "declares getHeader");
        check(ms.contains("getNavDetailLinks"), "declares getNavDetailLinks");
        check(ms.contains("getNavLinkClass"), "declares getNavLinkClass");
        check(ms.contains("getNavLinkClassUse"), "declares getNavLinkClassUse");
        check(ms.contains("getNavLinkNext"), "declares getNavLinkNext");
        check(ms.contains("getNavLinkPackage"), "declares getNavLinkPackage");
        check(ms.contains("getNavLinkPrevious"), "declares getNavLinkPrevious");
        check(ms.contains("getNavLinkTree"), "declares getNavLinkTree");
        check(ms.contains("getNavSummaryLinks"), "declares getNavSummaryLinks");
        check(ms.contains("printDocument"), "declares printDocument");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotationType"), "declares field annotationType");
        check(fs.contains("next"), "declares field next");
        check(fs.contains("prev"), "declares field prev");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.javadoc.AnnotationTypeDoc", "com.sun.javadoc.Type", "com.sun.javadoc.Type"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.javadoc.AnnotationTypeDoc,com.sun.javadoc.Type,com.sun.javadoc.Type)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
