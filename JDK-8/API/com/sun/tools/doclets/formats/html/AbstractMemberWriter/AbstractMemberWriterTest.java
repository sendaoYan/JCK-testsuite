/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.AbstractMemberWriter conformance: hierarchy and declared members via reflection.
 * @run main AbstractMemberWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractMemberWriterTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.AbstractMemberWriter");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.AbstractMemberWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addComment"), "declares addComment");
        check(ms.contains("addDeprecatedAPI"), "declares addDeprecatedAPI");
        check(ms.contains("addDeprecatedInfo"), "declares addDeprecatedInfo");
        check(ms.contains("addInheritedMemberSummary"), "declares addInheritedMemberSummary");
        check(ms.contains("addInheritedSummaryAnchor"), "declares addInheritedSummaryAnchor");
        check(ms.contains("addInheritedSummaryLabel"), "declares addInheritedSummaryLabel");
        check(ms.contains("addInheritedSummaryLink"), "declares addInheritedSummaryLink");
        check(ms.contains("addMemberSummary"), "declares addMemberSummary");
        check(ms.contains("addModifier"), "declares addModifier");
        check(ms.contains("addModifierAndType"), "declares addModifierAndType");
        check(ms.contains("addModifiers"), "declares addModifiers");
        check(ms.contains("addName"), "declares addName");
        check(ms.contains("addNavDetailLink"), "declares addNavDetailLink");
        check(ms.contains("addNavSummaryLink"), "declares addNavSummaryLink");
        check(ms.contains("addSummaryAnchor"), "declares addSummaryAnchor");
        check(ms.contains("addSummaryLabel"), "declares addSummaryLabel");
        check(ms.contains("addSummaryLink"), "declares addSummaryLink");
        check(ms.contains("addSummaryType"), "declares addSummaryType");
        check(ms.contains("addUseInfo"), "declares addUseInfo");
        check(ms.contains("eligibleMembers"), "declares eligibleMembers");
        check(ms.contains("getCaption"), "declares getCaption");
        check(ms.contains("getDeprecatedLink"), "declares getDeprecatedLink");
        check(ms.contains("getHead"), "declares getHead");
        check(ms.contains("getInheritedSummaryHeader"), "declares getInheritedSummaryHeader");
        check(ms.contains("getInheritedSummaryLinksTree"), "declares getInheritedSummaryLinksTree");
        check(ms.contains("getMemberTree"), "declares getMemberTree");
        check(ms.contains("getNavSummaryLink"), "declares getNavSummaryLink");
        check(ms.contains("getSummaryTableHeader"), "declares getSummaryTableHeader");
        check(ms.contains("getSummaryTableTree"), "declares getSummaryTableTree");
        check(ms.contains("getTableSummary"), "declares getTableSummary");
        check(ms.contains("isInherited"), "declares isInherited");
        check(ms.contains("makeSpace"), "declares makeSpace");
        check(ms.contains("modifierString"), "declares modifierString");
        check(ms.contains("name"), "declares name");
        check(ms.contains("serialWarning"), "declares serialWarning");
        check(ms.contains("setSummaryColumnStyle"), "declares setSummaryColumnStyle");
        check(ms.contains("showTabs"), "declares showTabs");
        check(ms.contains("typeString"), "declares typeString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classdoc"), "declares field classdoc");
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("methodTypes"), "declares field methodTypes");
        check(fs.contains("methodTypesOr"), "declares field methodTypesOr");
        check(fs.contains("nodepr"), "declares field nodepr");
        check(fs.contains("printedSummaryHeader"), "declares field printedSummaryHeader");
        check(fs.contains("typeMap"), "declares field typeMap");
        check(fs.contains("writer"), "declares field writer");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.SubWriterHolderWriter"), "declares ctor(com.sun.tools.doclets.formats.html.SubWriterHolderWriter)");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.SubWriterHolderWriter", "com.sun.javadoc.ClassDoc"), "declares ctor(com.sun.tools.doclets.formats.html.SubWriterHolderWriter,com.sun.javadoc.ClassDoc)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
