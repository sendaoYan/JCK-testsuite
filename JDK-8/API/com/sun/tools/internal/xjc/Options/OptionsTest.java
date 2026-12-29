/*
 * @test
 * @summary com.sun.tools.internal.xjc.Options conformance: hierarchy and declared members via reflection.
 * @run main OptionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionsTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.Options");
        check(c.getName().equals("com.sun.tools.internal.xjc.Options"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("absolutize"), "declares absolutize");
        check(ms.contains("addBindFile"), "declares addBindFile");
        check(ms.contains("addBindFileRecursive"), "declares addBindFileRecursive");
        check(ms.contains("addCatalog"), "declares addCatalog");
        check(ms.contains("addFile"), "declares addFile");
        check(ms.contains("addGrammar"), "declares addGrammar");
        check(ms.contains("addGrammarRecursive"), "declares addGrammarRecursive");
        check(ms.contains("addRecursive"), "declares addRecursive");
        check(ms.contains("createCodeWriter"), "declares createCodeWriter");
        check(ms.contains("fileToInputSource"), "declares fileToInputSource");
        check(ms.contains("findServices"), "declares findServices");
        check(ms.contains("getAllPlugins"), "declares getAllPlugins");
        check(ms.contains("getBindFiles"), "declares getBindFiles");
        check(ms.contains("getBuildID"), "declares getBuildID");
        check(ms.contains("getFieldRendererFactory"), "declares getFieldRendererFactory");
        check(ms.contains("getGrammars"), "declares getGrammars");
        check(ms.contains("getNameConverter"), "declares getNameConverter");
        check(ms.contains("getPrologComment"), "declares getPrologComment");
        check(ms.contains("getSchemaLanguage"), "declares getSchemaLanguage");
        check(ms.contains("getUserClassLoader"), "declares getUserClassLoader");
        check(ms.contains("guessSchemaLanguage"), "declares guessSchemaLanguage");
        check(ms.contains("isExtensionMode"), "declares isExtensionMode");
        check(ms.contains("normalizeSystemId"), "declares normalizeSystemId");
        check(ms.contains("parseArgument"), "declares parseArgument");
        check(ms.contains("parseArguments"), "declares parseArguments");
        check(ms.contains("parseProxy"), "declares parseProxy");
        check(ms.contains("requireArgument"), "declares requireArgument");
        check(ms.contains("scanEpisodeFile"), "declares scanEpisodeFile");
        check(ms.contains("setFieldRendererFactory"), "declares setFieldRendererFactory");
        check(ms.contains("setNameConverter"), "declares setNameConverter");
        check(ms.contains("setSchemaLanguage"), "declares setSchemaLanguage");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EXTENSION"), "declares field EXTENSION");
        check(fs.contains("STRICT"), "declares field STRICT");
        check(fs.contains("activePlugins"), "declares field activePlugins");
        check(fs.contains("allPlugins"), "declares field allPlugins");
        check(fs.contains("automaticNameConflictResolution"), "declares field automaticNameConflictResolution");
        check(fs.contains("bindFiles"), "declares field bindFiles");
        check(fs.contains("classNameAllocator"), "declares field classNameAllocator");
        check(fs.contains("classpaths"), "declares field classpaths");
        check(fs.contains("compatibilityMode"), "declares field compatibilityMode");
        check(fs.contains("contentForWildcard"), "declares field contentForWildcard");
        check(fs.contains("debugMode"), "declares field debugMode");
        check(fs.contains("defaultPackage"), "declares field defaultPackage");
        check(fs.contains("defaultPackage2"), "declares field defaultPackage2");
        check(fs.contains("disableXmlSecurity"), "declares field disableXmlSecurity");
        check(fs.contains("enableIntrospection"), "declares field enableIntrospection");
        check(fs.contains("encoding"), "declares field encoding");
        check(fs.contains("entityResolver"), "declares field entityResolver");
        check(fs.contains("fieldRendererFactory"), "declares field fieldRendererFactory");
        check(fs.contains("fieldRendererFactoryOwner"), "declares field fieldRendererFactoryOwner");
        check(fs.contains("grammars"), "declares field grammars");
        check(fs.contains("logger"), "declares field logger");
        check(fs.contains("nameConverter"), "declares field nameConverter");
        check(fs.contains("nameConverterOwner"), "declares field nameConverterOwner");
        check(fs.contains("noFileHeader"), "declares field noFileHeader");
        check(fs.contains("packageLevelAnnotations"), "declares field packageLevelAnnotations");
        check(fs.contains("pluginLoadFailure"), "declares field pluginLoadFailure");
        check(fs.contains("pluginURIs"), "declares field pluginURIs");
        check(fs.contains("proxyAuth"), "declares field proxyAuth");
        check(fs.contains("proxyHost"), "declares field proxyHost");
        check(fs.contains("proxyPort"), "declares field proxyPort");
        check(fs.contains("quiet"), "declares field quiet");
        check(fs.contains("readOnly"), "declares field readOnly");
        check(fs.contains("runtime14"), "declares field runtime14");
        check(fs.contains("schemaLanguage"), "declares field schemaLanguage");
        check(fs.contains("strictCheck"), "declares field strictCheck");
        check(fs.contains("target"), "declares field target");
        check(fs.contains("targetDir"), "declares field targetDir");
        check(fs.contains("verbose"), "declares field verbose");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
