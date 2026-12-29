/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.ForkingFilter conformance: hierarchy and declared members via reflection.
 * @run main ForkingFilterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ForkingFilterTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.ForkingFilter");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.ForkingFilter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("org.xml.sax.helpers.XMLFilterImpl"), "superclass org.xml.sax.helpers.XMLFilterImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("characters"), "declares characters");
        check(ms.contains("endDocument"), "declares endDocument");
        check(ms.contains("endElement"), "declares endElement");
        check(ms.contains("endPrefixMapping"), "declares endPrefixMapping");
        check(ms.contains("getDocumentLocator"), "declares getDocumentLocator");
        check(ms.contains("getSideHandler"), "declares getSideHandler");
        check(ms.contains("ignorableWhitespace"), "declares ignorableWhitespace");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("setDocumentLocator"), "declares setDocumentLocator");
        check(ms.contains("startDocument"), "declares startDocument");
        check(ms.contains("startElement"), "declares startElement");
        check(ms.contains("startForking"), "declares startForking");
        check(ms.contains("startPrefixMapping"), "declares startPrefixMapping");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("depth"), "declares field depth");
        check(fs.contains("loc"), "declares field loc");
        check(fs.contains("namespaces"), "declares field namespaces");
        check(fs.contains("side"), "declares field side");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "org.xml.sax.ContentHandler"), "declares ctor(org.xml.sax.ContentHandler)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
