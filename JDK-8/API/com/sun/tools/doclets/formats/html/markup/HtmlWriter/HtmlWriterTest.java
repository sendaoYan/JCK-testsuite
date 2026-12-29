/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.markup.HtmlWriter conformance: hierarchy and declared members via reflection.
 * @run main HtmlWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HtmlWriterTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.markup.HtmlWriter");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.markup.HtmlWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addStyles"), "declares addStyles");
        check(ms.contains("close"), "declares close");
        check(ms.contains("codeText"), "declares codeText");
        check(ms.contains("escapeJavaScriptChars"), "declares escapeJavaScriptChars");
        check(ms.contains("generateMethodTypesScript"), "declares generateMethodTypesScript");
        check(ms.contains("getBody"), "declares getBody");
        check(ms.contains("getFramesetJavaScript"), "declares getFramesetJavaScript");
        check(ms.contains("getModifierTypeHeader"), "declares getModifierTypeHeader");
        check(ms.contains("getNonBreakResource"), "declares getNonBreakResource");
        check(ms.contains("getResource"), "declares getResource");
        check(ms.contains("getSpace"), "declares getSpace");
        check(ms.contains("getTitle"), "declares getTitle");
        check(ms.contains("getWinTitleScript"), "declares getWinTitleScript");
        check(ms.contains("write"), "declares write");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allclassesLabel"), "declares field allclassesLabel");
        check(fs.contains("allpackagesLabel"), "declares field allpackagesLabel");
        check(fs.contains("allprofilesLabel"), "declares field allprofilesLabel");
        check(fs.contains("annotationTypeDetailsLabel"), "declares field annotationTypeDetailsLabel");
        check(fs.contains("classLabel"), "declares field classLabel");
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("constructorDetailsLabel"), "declares field constructorDetailsLabel");
        check(fs.contains("defaultPackageLabel"), "declares field defaultPackageLabel");
        check(fs.contains("deprecatedLabel"), "declares field deprecatedLabel");
        check(fs.contains("deprecatedPhrase"), "declares field deprecatedPhrase");
        check(fs.contains("descfrmClassLabel"), "declares field descfrmClassLabel");
        check(fs.contains("descfrmInterfaceLabel"), "declares field descfrmInterfaceLabel");
        check(fs.contains("descriptionLabel"), "declares field descriptionLabel");
        check(fs.contains("detailLabel"), "declares field detailLabel");
        check(fs.contains("enumConstantsDetailsLabel"), "declares field enumConstantsDetailsLabel");
        check(fs.contains("fieldDetailsLabel"), "declares field fieldDetailsLabel");
        check(fs.contains("file"), "declares field file");
        check(fs.contains("framesLabel"), "declares field framesLabel");
        check(fs.contains("helpLabel"), "declares field helpLabel");
        check(fs.contains("indexLabel"), "declares field indexLabel");
        check(fs.contains("memberDetailsListPrinted"), "declares field memberDetailsListPrinted");
        check(fs.contains("methodDetailsLabel"), "declares field methodDetailsLabel");
        check(fs.contains("modifierTypeHeader"), "declares field modifierTypeHeader");
        check(fs.contains("nextLabel"), "declares field nextLabel");
        check(fs.contains("nextclassLabel"), "declares field nextclassLabel");
        check(fs.contains("nextpackageLabel"), "declares field nextpackageLabel");
        check(fs.contains("nextprofileLabel"), "declares field nextprofileLabel");
        check(fs.contains("noframesLabel"), "declares field noframesLabel");
        check(fs.contains("overridesLabel"), "declares field overridesLabel");
        check(fs.contains("overviewLabel"), "declares field overviewLabel");
        check(fs.contains("packageLabel"), "declares field packageLabel");
        check(fs.contains("packageTableHeader"), "declares field packageTableHeader");
        check(fs.contains("packagesLabel"), "declares field packagesLabel");
        check(fs.contains("prevLabel"), "declares field prevLabel");
        check(fs.contains("prevclassLabel"), "declares field prevclassLabel");
        check(fs.contains("prevpackageLabel"), "declares field prevpackageLabel");
        check(fs.contains("prevprofileLabel"), "declares field prevprofileLabel");
        check(fs.contains("profileLabel"), "declares field profileLabel");
        check(fs.contains("profileTableHeader"), "declares field profileTableHeader");
        check(fs.contains("profilesLabel"), "declares field profilesLabel");
        check(fs.contains("propertyDetailsLabel"), "declares field propertyDetailsLabel");
        check(fs.contains("script"), "declares field script");
        check(fs.contains("seeLabel"), "declares field seeLabel");
        check(fs.contains("specifiedByLabel"), "declares field specifiedByLabel");
        check(fs.contains("summaryLabel"), "declares field summaryLabel");
        check(fs.contains("treeLabel"), "declares field treeLabel");
        check(fs.contains("useLabel"), "declares field useLabel");
        check(fs.contains("useTableSummary"), "declares field useTableSummary");
        check(fs.contains("winTitle"), "declares field winTitle");
        check(fs.contains("writer"), "declares field writer");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.Configuration", "com.sun.tools.doclets.internal.toolkit.util.DocPath"), "declares ctor(com.sun.tools.doclets.internal.toolkit.Configuration,com.sun.tools.doclets.internal.toolkit.util.DocPath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
