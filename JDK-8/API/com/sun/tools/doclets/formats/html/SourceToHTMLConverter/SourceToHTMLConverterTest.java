/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.SourceToHTMLConverter conformance: hierarchy and declared members via reflection.
 * @run main SourceToHTMLConverterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SourceToHTMLConverterTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.SourceToHTMLConverter");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.SourceToHTMLConverter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addBlankLines"), "declares addBlankLines");
        check(ms.contains("addLine"), "declares addLine");
        check(ms.contains("addLineNo"), "declares addLineNo");
        check(ms.contains("convertClass"), "declares convertClass");
        check(ms.contains("convertPackage"), "declares convertPackage");
        check(ms.contains("convertRoot"), "declares convertRoot");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getAnchorName"), "declares getAnchorName");
        check(ms.contains("getHeader"), "declares getHeader");
        check(ms.contains("getStyleSheetProperties"), "declares getStyleSheetProperties");
        check(ms.contains("writeToFile"), "declares writeToFile");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NEW_LINE"), "declares field NEW_LINE");
        check(fs.contains("NUM_BLANK_LINES"), "declares field NUM_BLANK_LINES");
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("outputdir"), "declares field outputdir");
        check(fs.contains("relativePath"), "declares field relativePath");
        check(fs.contains("rootDoc"), "declares field rootDoc");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.javadoc.RootDoc", "com.sun.tools.doclets.internal.toolkit.util.DocPath"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.javadoc.RootDoc,com.sun.tools.doclets.internal.toolkit.util.DocPath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
