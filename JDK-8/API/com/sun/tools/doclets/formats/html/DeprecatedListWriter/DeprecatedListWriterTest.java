/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.DeprecatedListWriter conformance: hierarchy and declared members via reflection.
 * @run main DeprecatedListWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DeprecatedListWriterTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.DeprecatedListWriter");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.DeprecatedListWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.SubWriterHolderWriter"), "superclass com.sun.tools.doclets.formats.html.SubWriterHolderWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAnchor"), "declares addAnchor");
        check(ms.contains("addIndexLink"), "declares addIndexLink");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generateDeprecatedListFile"), "declares generateDeprecatedListFile");
        check(ms.contains("getContentsList"), "declares getContentsList");
        check(ms.contains("getHeader"), "declares getHeader");
        check(ms.contains("getNavLinkDeprecated"), "declares getNavLinkDeprecated");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANCHORS"), "declares field ANCHORS");
        check(fs.contains("HEADER_KEYS"), "declares field HEADER_KEYS");
        check(fs.contains("HEADING_KEYS"), "declares field HEADING_KEYS");
        check(fs.contains("SUMMARY_KEYS"), "declares field SUMMARY_KEYS");
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("writers"), "declares field writers");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.tools.doclets.internal.toolkit.util.DocPath"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.tools.doclets.internal.toolkit.util.DocPath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
