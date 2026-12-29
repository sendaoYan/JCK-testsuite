/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.Configuration conformance: hierarchy and declared members via reflection.
 * @run main ConfigurationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConfigurationTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.Configuration");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.Configuration"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addToSet"), "declares addToSet");
        check(ms.contains("addTrailingFileSep"), "declares addTrailingFileSep");
        check(ms.contains("checkOutputFileEncoding"), "declares checkOutputFileEncoding");
        check(ms.contains("ensureOutputDirExists"), "declares ensureOutputDirExists");
        check(ms.contains("generalValidOptions"), "declares generalValidOptions");
        check(ms.contains("getBuilderFactory"), "declares getBuilderFactory");
        check(ms.contains("getBuilderXML"), "declares getBuilderXML");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getDocletSpecificBuildDate"), "declares getDocletSpecificBuildDate");
        check(ms.contains("getDocletSpecificMsg"), "declares getDocletSpecificMsg");
        check(ms.contains("getFileManager"), "declares getFileManager");
        check(ms.contains("getLocale"), "declares getLocale");
        check(ms.contains("getMemberComparator"), "declares getMemberComparator");
        check(ms.contains("getResource"), "declares getResource");
        check(ms.contains("getText"), "declares getText");
        check(ms.contains("getWriterFactory"), "declares getWriterFactory");
        check(ms.contains("initPackageArray"), "declares initPackageArray");
        check(ms.contains("initProfiles"), "declares initProfiles");
        check(ms.contains("initTagletManager"), "declares initTagletManager");
        check(ms.contains("isGeneratedDoc"), "declares isGeneratedDoc");
        check(ms.contains("newContent"), "declares newContent");
        check(ms.contains("optionLength"), "declares optionLength");
        check(ms.contains("setOptions"), "declares setOptions");
        check(ms.contains("setSpecificDocletOptions"), "declares setSpecificDocletOptions");
        check(ms.contains("setTabWidth"), "declares setTabWidth");
        check(ms.contains("shouldDocumentProfile"), "declares shouldDocumentProfile");
        check(ms.contains("shouldExcludeDocFileDir"), "declares shouldExcludeDocFileDir");
        check(ms.contains("shouldExcludeQualifier"), "declares shouldExcludeQualifier");
        check(ms.contains("showMessage"), "declares showMessage");
        check(ms.contains("tokenize"), "declares tokenize");
        check(ms.contains("validOptions"), "declares validOptions");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT_BUILDER_XML"), "declares field DEFAULT_BUILDER_XML");
        check(fs.contains("builderFactory"), "declares field builderFactory");
        check(fs.contains("builderXMLPath"), "declares field builderXMLPath");
        check(fs.contains("charset"), "declares field charset");
        check(fs.contains("classDocCatalog"), "declares field classDocCatalog");
        check(fs.contains("copydocfilesubdirs"), "declares field copydocfilesubdirs");
        check(fs.contains("destDirName"), "declares field destDirName");
        check(fs.contains("docFileDestDirName"), "declares field docFileDestDirName");
        check(fs.contains("docencoding"), "declares field docencoding");
        check(fs.contains("encoding"), "declares field encoding");
        check(fs.contains("excludedDocFileDirs"), "declares field excludedDocFileDirs");
        check(fs.contains("excludedQualifiers"), "declares field excludedQualifiers");
        check(fs.contains("extern"), "declares field extern");
        check(fs.contains("group"), "declares field group");
        check(fs.contains("javafx"), "declares field javafx");
        check(fs.contains("keywords"), "declares field keywords");
        check(fs.contains("linksource"), "declares field linksource");
        check(fs.contains("message"), "declares field message");
        check(fs.contains("metakeywords"), "declares field metakeywords");
        check(fs.contains("nocomment"), "declares field nocomment");
        check(fs.contains("nodeprecated"), "declares field nodeprecated");
        check(fs.contains("nosince"), "declares field nosince");
        check(fs.contains("notimestamp"), "declares field notimestamp");
        check(fs.contains("packages"), "declares field packages");
        check(fs.contains("profilePackages"), "declares field profilePackages");
        check(fs.contains("profiles"), "declares field profiles");
        check(fs.contains("profilespath"), "declares field profilespath");
        check(fs.contains("root"), "declares field root");
        check(fs.contains("serialwarn"), "declares field serialwarn");
        check(fs.contains("showProfiles"), "declares field showProfiles");
        check(fs.contains("showauthor"), "declares field showauthor");
        check(fs.contains("showversion"), "declares field showversion");
        check(fs.contains("sourcepath"), "declares field sourcepath");
        check(fs.contains("sourcetab"), "declares field sourcetab");
        check(fs.contains("tabSpaces"), "declares field tabSpaces");
        check(fs.contains("tagletManager"), "declares field tagletManager");
        check(fs.contains("tagletpath"), "declares field tagletpath");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
