/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.AnnotationTypeOptionalMemberWriterImpl conformance: hierarchy and declared members via reflection.
 * @run main AnnotationTypeOptionalMemberWriterImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnnotationTypeOptionalMemberWriterImplTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.AnnotationTypeOptionalMemberWriterImpl");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.AnnotationTypeOptionalMemberWriterImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.AnnotationTypeRequiredMemberWriterImpl"), "superclass com.sun.tools.doclets.formats.html.AnnotationTypeRequiredMemberWriterImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.doclets.internal.toolkit.AnnotationTypeOptionalMemberWriter"), "implements com.sun.tools.doclets.internal.toolkit.AnnotationTypeOptionalMemberWriter");
        check(in.contains("com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter"), "implements com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addDefaultValueInfo"), "declares addDefaultValueInfo");
        check(ms.contains("addSummaryAnchor"), "declares addSummaryAnchor");
        check(ms.contains("addSummaryLabel"), "declares addSummaryLabel");
        check(ms.contains("close"), "declares close");
        check(ms.contains("getCaption"), "declares getCaption");
        check(ms.contains("getMemberSummaryHeader"), "declares getMemberSummaryHeader");
        check(ms.contains("getNavSummaryLink"), "declares getNavSummaryLink");
        check(ms.contains("getSummaryTableHeader"), "declares getSummaryTableHeader");
        check(ms.contains("getTableSummary"), "declares getTableSummary");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.SubWriterHolderWriter", "com.sun.javadoc.AnnotationTypeDoc"), "declares ctor(com.sun.tools.doclets.formats.html.SubWriterHolderWriter,com.sun.javadoc.AnnotationTypeDoc)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
