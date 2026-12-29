/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.TagletWriterImpl conformance: hierarchy and declared members via reflection.
 * @run main TagletWriterImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TagletWriterImplTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.TagletWriterImpl");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.TagletWriterImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter"), "superclass com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("appendSeparatorIfNotEmpty"), "declares appendSeparatorIfNotEmpty");
        check(ms.contains("codeTagOutput"), "declares codeTagOutput");
        check(ms.contains("commentTagsToOutput"), "declares commentTagsToOutput");
        check(ms.contains("configuration"), "declares configuration");
        check(ms.contains("deprecatedTagOutput"), "declares deprecatedTagOutput");
        check(ms.contains("getDocRootOutput"), "declares getDocRootOutput");
        check(ms.contains("getMsgRetriever"), "declares getMsgRetriever");
        check(ms.contains("getOutputInstance"), "declares getOutputInstance");
        check(ms.contains("getParamHeader"), "declares getParamHeader");
        check(ms.contains("getThrowsHeader"), "declares getThrowsHeader");
        check(ms.contains("literalTagOutput"), "declares literalTagOutput");
        check(ms.contains("paramTagOutput"), "declares paramTagOutput");
        check(ms.contains("propertyTagOutput"), "declares propertyTagOutput");
        check(ms.contains("returnTagOutput"), "declares returnTagOutput");
        check(ms.contains("seeTagOutput"), "declares seeTagOutput");
        check(ms.contains("simpleTagOutput"), "declares simpleTagOutput");
        check(ms.contains("throwsTagOutput"), "declares throwsTagOutput");
        check(ms.contains("valueTagOutput"), "declares valueTagOutput");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("htmlWriter"), "declares field htmlWriter");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.HtmlDocletWriter", "boolean"), "declares ctor(com.sun.tools.doclets.formats.html.HtmlDocletWriter,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
