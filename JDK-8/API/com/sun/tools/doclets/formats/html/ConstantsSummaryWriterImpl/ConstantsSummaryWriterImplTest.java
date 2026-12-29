/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.ConstantsSummaryWriterImpl conformance: hierarchy and declared members via reflection.
 * @run main ConstantsSummaryWriterImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConstantsSummaryWriterImplTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.ConstantsSummaryWriterImpl");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.ConstantsSummaryWriterImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.HtmlDocletWriter"), "superclass com.sun.tools.doclets.formats.html.HtmlDocletWriter");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.doclets.internal.toolkit.ConstantsSummaryWriter"), "implements com.sun.tools.doclets.internal.toolkit.ConstantsSummaryWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addConstantMember"), "declares addConstantMember");
        check(ms.contains("addConstantMembers"), "declares addConstantMembers");
        check(ms.contains("addFooter"), "declares addFooter");
        check(ms.contains("addLinkToPackageContent"), "declares addLinkToPackageContent");
        check(ms.contains("addPackageName"), "declares addPackageName");
        check(ms.contains("getClassConstantHeader"), "declares getClassConstantHeader");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getConstantMembersHeader"), "declares getConstantMembersHeader");
        check(ms.contains("getConstantSummaries"), "declares getConstantSummaries");
        check(ms.contains("getContentsHeader"), "declares getContentsHeader");
        check(ms.contains("getContentsList"), "declares getContentsList");
        check(ms.contains("getHeader"), "declares getHeader");
        check(ms.contains("getNameColumn"), "declares getNameColumn");
        check(ms.contains("getTypeColumn"), "declares getTypeColumn");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("printDocument"), "declares printDocument");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("constantsTableHeader"), "declares field constantsTableHeader");
        check(fs.contains("constantsTableSummary"), "declares field constantsTableSummary");
        check(fs.contains("currentClassDoc"), "declares field currentClassDoc");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
