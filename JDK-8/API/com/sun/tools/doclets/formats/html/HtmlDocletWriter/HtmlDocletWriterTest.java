/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.HtmlDocletWriter conformance: hierarchy and declared members via reflection.
 * @run main HtmlDocletWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HtmlDocletWriterTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.HtmlDocletWriter");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.HtmlDocletWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.markup.HtmlDocWriter"), "superclass com.sun.tools.doclets.formats.html.markup.HtmlDocWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAnnotationInfo"), "declares addAnnotationInfo");
        check(ms.contains("addAnnotations"), "declares addAnnotations");
        check(ms.contains("addBottom"), "declares addBottom");
        check(ms.contains("addClassesSummary"), "declares addClassesSummary");
        check(ms.contains("addCommentTags"), "declares addCommentTags");
        check(ms.contains("addInlineComment"), "declares addInlineComment");
        check(ms.contains("addInlineDeprecatedComment"), "declares addInlineDeprecatedComment");
        check(ms.contains("addMethodInfo"), "declares addMethodInfo");
        check(ms.contains("addNavLinks"), "declares addNavLinks");
        check(ms.contains("addPackageDeprecatedAPI"), "declares addPackageDeprecatedAPI");
        check(ms.contains("addPreQualifiedClassLink"), "declares addPreQualifiedClassLink");
        check(ms.contains("addPreQualifiedStrongClassLink"), "declares addPreQualifiedStrongClassLink");
        check(ms.contains("addReceiverAnnotationInfo"), "declares addReceiverAnnotationInfo");
        check(ms.contains("addSrcLink"), "declares addSrcLink");
        check(ms.contains("addSummaryComment"), "declares addSummaryComment");
        check(ms.contains("addSummaryDeprecatedComment"), "declares addSummaryDeprecatedComment");
        check(ms.contains("addSummaryDetailLinks"), "declares addSummaryDetailLinks");
        check(ms.contains("addTagsInfo"), "declares addTagsInfo");
        check(ms.contains("addTop"), "declares addTop");
        check(ms.contains("annotationValueToContent"), "declares annotationValueToContent");
        check(ms.contains("check"), "declares check");
        check(ms.contains("commentTagsToContent"), "declares commentTagsToContent");
        check(ms.contains("configuration"), "declares configuration");
        check(ms.contains("getAllClassesLinkScript"), "declares getAllClassesLinkScript");
        check(ms.contains("getAnchor"), "declares getAnchor");
        check(ms.contains("getAnnotations"), "declares getAnnotations");
        check(ms.contains("getCrossClassLink"), "declares getCrossClassLink");
        check(ms.contains("getCrossPackageLink"), "declares getCrossPackageLink");
        check(ms.contains("getDocLink"), "declares getDocLink");
        check(ms.contains("getLink"), "declares getLink");
        check(ms.contains("getMarkerAnchor"), "declares getMarkerAnchor");
        check(ms.contains("getNavHideLists"), "declares getNavHideLists");
        check(ms.contains("getNavLinkClass"), "declares getNavLinkClass");
        check(ms.contains("getNavLinkClassIndex"), "declares getNavLinkClassIndex");
        check(ms.contains("getNavLinkClassUse"), "declares getNavLinkClassUse");
        check(ms.contains("getNavLinkContents"), "declares getNavLinkContents");
        check(ms.contains("getNavLinkDeprecated"), "declares getNavLinkDeprecated");
        check(ms.contains("getNavLinkHelp"), "declares getNavLinkHelp");
        check(ms.contains("getNavLinkIndex"), "declares getNavLinkIndex");
        check(ms.contains("getNavLinkMainTree"), "declares getNavLinkMainTree");
        check(ms.contains("getNavLinkNext"), "declares getNavLinkNext");
        check(ms.contains("getNavLinkPackage"), "declares getNavLinkPackage");
        check(ms.contains("getNavLinkPrevious"), "declares getNavLinkPrevious");
        check(ms.contains("getNavLinkTree"), "declares getNavLinkTree");
        check(ms.contains("getNavShowLists"), "declares getNavShowLists");
        check(ms.contains("getPackageLabel"), "declares getPackageLabel");
        check(ms.contains("getPackageLink"), "declares getPackageLink");
        check(ms.contains("getPackageName"), "declares getPackageName");
        check(ms.contains("getPreQualifiedClassLink"), "declares getPreQualifiedClassLink");
        check(ms.contains("getQualifiedClassLink"), "declares getQualifiedClassLink");
        check(ms.contains("getScriptProperties"), "declares getScriptProperties");
        check(ms.contains("getStyleSheetProperties"), "declares getStyleSheetProperties");
        check(ms.contains("getSummaryTableHeader"), "declares getSummaryTableHeader");
        check(ms.contains("getTableCaption"), "declares getTableCaption");
        check(ms.contains("getTagletWriterInstance"), "declares getTagletWriterInstance");
        check(ms.contains("getTargetPackageLink"), "declares getTargetPackageLink");
        check(ms.contains("getTargetProfileLink"), "declares getTargetProfileLink");
        check(ms.contains("getTargetProfilePackageLink"), "declares getTargetProfilePackageLink");
        check(ms.contains("getTypeNameForProfile"), "declares getTypeNameForProfile");
        check(ms.contains("getTypeParameterLinks"), "declares getTypeParameterLinks");
        check(ms.contains("getUserHeaderFooter"), "declares getUserHeaderFooter");
        check(ms.contains("getWindowTitle"), "declares getWindowTitle");
        check(ms.contains("hasSerializationOverviewTags"), "declares hasSerializationOverviewTags");
        check(ms.contains("isAnnotationArray"), "declares isAnnotationArray");
        check(ms.contains("isClassLinkable"), "declares isClassLinkable");
        check(ms.contains("isCoreClass"), "declares isCoreClass");
        check(ms.contains("isHtmlTagLetterOrDigit"), "declares isHtmlTagLetterOrDigit");
        check(ms.contains("isTypeInProfile"), "declares isTypeInProfile");
        check(ms.contains("italicsClassName"), "declares italicsClassName");
        check(ms.contains("pathString"), "declares pathString");
        check(ms.contains("plainOrCode"), "declares plainOrCode");
        check(ms.contains("printHtmlDocument"), "declares printHtmlDocument");
        check(ms.contains("redirectRelativeLinks"), "declares redirectRelativeLinks");
        check(ms.contains("removeNonInlineHtmlTags"), "declares removeNonInlineHtmlTags");
        check(ms.contains("replaceDocRootDir"), "declares replaceDocRootDir");
        check(ms.contains("seeTagToContent"), "declares seeTagToContent");
        check(ms.contains("shouldNotRedirectRelativeLinks"), "declares shouldNotRedirectRelativeLinks");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("blockTags"), "declares field blockTags");
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("docrootPattern"), "declares field docrootPattern");
        check(fs.contains("filename"), "declares field filename");
        check(fs.contains("isAnnotationDocumented"), "declares field isAnnotationDocumented");
        check(fs.contains("isContainerDocumented"), "declares field isContainerDocumented");
        check(fs.contains("path"), "declares field path");
        check(fs.contains("pathToRoot"), "declares field pathToRoot");
        check(fs.contains("printedAnnotationFieldHeading"), "declares field printedAnnotationFieldHeading");
        check(fs.contains("printedAnnotationHeading"), "declares field printedAnnotationHeading");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.tools.doclets.internal.toolkit.util.DocPath"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.tools.doclets.internal.toolkit.util.DocPath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
