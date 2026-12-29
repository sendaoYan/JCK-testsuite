/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.internalizer.VersionChecker conformance: hierarchy and declared members via reflection.
 * @run main VersionCheckerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VersionCheckerTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.internalizer.VersionChecker");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.internalizer.VersionChecker"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("org.xml.sax.helpers.XMLFilterImpl"), "superclass org.xml.sax.helpers.XMLFilterImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("endDocument"), "declares endDocument");
        check(ms.contains("setDocumentLocator"), "declares setDocumentLocator");
        check(ms.contains("startElement"), "declares startElement");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("VERSIONS"), "declares field VERSIONS");
        check(fs.contains("locator"), "declares field locator");
        check(fs.contains("rootTagStart"), "declares field rootTagStart");
        check(fs.contains("seenBindings"), "declares field seenBindings");
        check(fs.contains("seenRoot"), "declares field seenRoot");
        check(fs.contains("version"), "declares field version");
        check(hasCtor(c, "org.xml.sax.ContentHandler", "org.xml.sax.ErrorHandler", "org.xml.sax.EntityResolver"), "declares ctor(org.xml.sax.ContentHandler,org.xml.sax.ErrorHandler,org.xml.sax.EntityResolver)");
        check(hasCtor(c, "org.xml.sax.XMLReader"), "declares ctor(org.xml.sax.XMLReader)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
