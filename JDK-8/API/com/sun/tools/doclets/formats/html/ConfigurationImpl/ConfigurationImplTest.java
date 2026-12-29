/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.ConfigurationImpl conformance: hierarchy and declared members via reflection.
 * @run main ConfigurationImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConfigurationImplTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.ConfigurationImpl");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.ConfigurationImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.Configuration"), "superclass com.sun.tools.doclets.internal.toolkit.Configuration");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkForDeprecation"), "declares checkForDeprecation");
        check(ms.contains("checkJavaScript"), "declares checkJavaScript");
        check(ms.contains("getDocletSpecificBuildDate"), "declares getDocletSpecificBuildDate");
        check(ms.contains("getDocletSpecificMsg"), "declares getDocletSpecificMsg");
        check(ms.contains("getFileManager"), "declares getFileManager");
        check(ms.contains("getLocale"), "declares getLocale");
        check(ms.contains("getMemberComparator"), "declares getMemberComparator");
        check(ms.contains("getValidClass"), "declares getValidClass");
        check(ms.contains("getWriterFactory"), "declares getWriterFactory");
        check(ms.contains("isAllowScriptInComments"), "declares isAllowScriptInComments");
        check(ms.contains("newContent"), "declares newContent");
        check(ms.contains("optionLength"), "declares optionLength");
        check(ms.contains("setCreateOverview"), "declares setCreateOverview");
        check(ms.contains("setSpecificDocletOptions"), "declares setSpecificDocletOptions");
        check(ms.contains("setTopFile"), "declares setTopFile");
        check(ms.contains("showMessage"), "declares showMessage");
        check(ms.contains("validOptions"), "declares validOptions");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BUILD_DATE"), "declares field BUILD_DATE");
        check(fs.contains("allowScriptInComments"), "declares field allowScriptInComments");
        check(fs.contains("bottom"), "declares field bottom");
        check(fs.contains("classuse"), "declares field classuse");
        check(fs.contains("createindex"), "declares field createindex");
        check(fs.contains("createoverview"), "declares field createoverview");
        check(fs.contains("createtree"), "declares field createtree");
        check(fs.contains("currentcd"), "declares field currentcd");
        check(fs.contains("doclintOpts"), "declares field doclintOpts");
        check(fs.contains("docrootparent"), "declares field docrootparent");
        check(fs.contains("doctitle"), "declares field doctitle");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("footer"), "declares field footer");
        check(fs.contains("header"), "declares field header");
        check(fs.contains("helpfile"), "declares field helpfile");
        check(fs.contains("nodeprecatedlist"), "declares field nodeprecatedlist");
        check(fs.contains("nohelp"), "declares field nohelp");
        check(fs.contains("nonavbar"), "declares field nonavbar");
        check(fs.contains("nooverview"), "declares field nooverview");
        check(fs.contains("overview"), "declares field overview");
        check(fs.contains("packagesheader"), "declares field packagesheader");
        check(fs.contains("splitindex"), "declares field splitindex");
        check(fs.contains("standardmessage"), "declares field standardmessage");
        check(fs.contains("stylesheetfile"), "declares field stylesheetfile");
        check(fs.contains("top"), "declares field top");
        check(fs.contains("topFile"), "declares field topFile");
        check(fs.contains("versionRB"), "declares field versionRB");
        check(fs.contains("versionRBName"), "declares field versionRBName");
        check(fs.contains("windowtitle"), "declares field windowtitle");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
