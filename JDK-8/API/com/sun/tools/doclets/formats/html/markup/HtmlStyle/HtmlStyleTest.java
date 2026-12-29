/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.markup.HtmlStyle conformance: hierarchy and declared members via reflection.
 * @run main HtmlStyleTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HtmlStyleTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.markup.HtmlStyle");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.markup.HtmlStyle"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("aboutLanguage"), "declares field aboutLanguage");
        check(fs.contains("activeTableTab"), "declares field activeTableTab");
        check(fs.contains("altColor"), "declares field altColor");
        check(fs.contains("bar"), "declares field bar");
        check(fs.contains("block"), "declares field block");
        check(fs.contains("blockList"), "declares field blockList");
        check(fs.contains("blockListLast"), "declares field blockListLast");
        check(fs.contains("bottomNav"), "declares field bottomNav");
        check(fs.contains("classUseContainer"), "declares field classUseContainer");
        check(fs.contains("colFirst"), "declares field colFirst");
        check(fs.contains("colLast"), "declares field colLast");
        check(fs.contains("colOne"), "declares field colOne");
        check(fs.contains("constantValuesContainer"), "declares field constantValuesContainer");
        check(fs.contains("constantsSummary"), "declares field constantsSummary");
        check(fs.contains("contentContainer"), "declares field contentContainer");
        check(fs.contains("deprecatedContent"), "declares field deprecatedContent");
        check(fs.contains("deprecatedLabel"), "declares field deprecatedLabel");
        check(fs.contains("deprecatedSummary"), "declares field deprecatedSummary");
        check(fs.contains("deprecationComment"), "declares field deprecationComment");
        check(fs.contains("descfrmTypeLabel"), "declares field descfrmTypeLabel");
        check(fs.contains("description"), "declares field description");
        check(fs.contains("details"), "declares field details");
        check(fs.contains("docSummary"), "declares field docSummary");
        check(fs.contains("emphasizedPhrase"), "declares field emphasizedPhrase");
        check(fs.contains("footer"), "declares field footer");
        check(fs.contains("header"), "declares field header");
        check(fs.contains("horizontal"), "declares field horizontal");
        check(fs.contains("indexContainer"), "declares field indexContainer");
        check(fs.contains("indexHeader"), "declares field indexHeader");
        check(fs.contains("inheritance"), "declares field inheritance");
        check(fs.contains("interfaceName"), "declares field interfaceName");
        check(fs.contains("legalCopy"), "declares field legalCopy");
        check(fs.contains("memberNameLabel"), "declares field memberNameLabel");
        check(fs.contains("memberNameLink"), "declares field memberNameLink");
        check(fs.contains("memberSummary"), "declares field memberSummary");
        check(fs.contains("nameValue"), "declares field nameValue");
        check(fs.contains("navBarCell1Rev"), "declares field navBarCell1Rev");
        check(fs.contains("navList"), "declares field navList");
        check(fs.contains("overrideSpecifyLabel"), "declares field overrideSpecifyLabel");
        check(fs.contains("overviewSummary"), "declares field overviewSummary");
        check(fs.contains("packageHierarchyLabel"), "declares field packageHierarchyLabel");
        check(fs.contains("paramLabel"), "declares field paramLabel");
        check(fs.contains("returnLabel"), "declares field returnLabel");
        check(fs.contains("rowColor"), "declares field rowColor");
        check(fs.contains("seeLabel"), "declares field seeLabel");
        check(fs.contains("serializedFormContainer"), "declares field serializedFormContainer");
        check(fs.contains("simpleTagLabel"), "declares field simpleTagLabel");
        check(fs.contains("skipNav"), "declares field skipNav");
        check(fs.contains("sourceContainer"), "declares field sourceContainer");
        check(fs.contains("sourceLineNo"), "declares field sourceLineNo");
        check(fs.contains("subNav"), "declares field subNav");
        check(fs.contains("subNavList"), "declares field subNavList");
        check(fs.contains("subTitle"), "declares field subTitle");
        check(fs.contains("summary"), "declares field summary");
        check(fs.contains("tabEnd"), "declares field tabEnd");
        check(fs.contains("tableTab"), "declares field tableTab");
        check(fs.contains("throwsLabel"), "declares field throwsLabel");
        check(fs.contains("title"), "declares field title");
        check(fs.contains("topNav"), "declares field topNav");
        check(fs.contains("typeNameLabel"), "declares field typeNameLabel");
        check(fs.contains("typeNameLink"), "declares field typeNameLink");
        check(fs.contains("typeSummary"), "declares field typeSummary");
        check(fs.contains("useSummary"), "declares field useSummary");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
