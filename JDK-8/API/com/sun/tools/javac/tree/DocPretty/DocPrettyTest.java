/*
 * @test
 * @summary com.sun.tools.javac.tree.DocPretty conformance: hierarchy and declared members via reflection.
 * @run main DocPrettyTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DocPrettyTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.DocPretty");
        check(c.getName().equals("com.sun.tools.javac.tree.DocPretty"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.source.doctree.DocTreeVisitor"), "implements com.sun.source.doctree.DocTreeVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("print"), "declares print");
        check(ms.contains("printTagName"), "declares printTagName");
        check(ms.contains("println"), "declares println");
        check(ms.contains("visitAttribute"), "declares visitAttribute");
        check(ms.contains("visitAuthor"), "declares visitAuthor");
        check(ms.contains("visitComment"), "declares visitComment");
        check(ms.contains("visitDeprecated"), "declares visitDeprecated");
        check(ms.contains("visitDocComment"), "declares visitDocComment");
        check(ms.contains("visitDocRoot"), "declares visitDocRoot");
        check(ms.contains("visitEndElement"), "declares visitEndElement");
        check(ms.contains("visitEntity"), "declares visitEntity");
        check(ms.contains("visitErroneous"), "declares visitErroneous");
        check(ms.contains("visitIdentifier"), "declares visitIdentifier");
        check(ms.contains("visitInheritDoc"), "declares visitInheritDoc");
        check(ms.contains("visitLink"), "declares visitLink");
        check(ms.contains("visitLiteral"), "declares visitLiteral");
        check(ms.contains("visitOther"), "declares visitOther");
        check(ms.contains("visitParam"), "declares visitParam");
        check(ms.contains("visitReference"), "declares visitReference");
        check(ms.contains("visitReturn"), "declares visitReturn");
        check(ms.contains("visitSee"), "declares visitSee");
        check(ms.contains("visitSerial"), "declares visitSerial");
        check(ms.contains("visitSerialData"), "declares visitSerialData");
        check(ms.contains("visitSerialField"), "declares visitSerialField");
        check(ms.contains("visitSince"), "declares visitSince");
        check(ms.contains("visitStartElement"), "declares visitStartElement");
        check(ms.contains("visitText"), "declares visitText");
        check(ms.contains("visitThrows"), "declares visitThrows");
        check(ms.contains("visitUnknownBlockTag"), "declares visitUnknownBlockTag");
        check(ms.contains("visitUnknownInlineTag"), "declares visitUnknownInlineTag");
        check(ms.contains("visitValue"), "declares visitValue");
        check(ms.contains("visitVersion"), "declares visitVersion");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("lineSep"), "declares field lineSep");
        check(fs.contains("lmargin"), "declares field lmargin");
        check(fs.contains("out"), "declares field out");
        check(hasCtor(c, "java.io.Writer"), "declares ctor(java.io.Writer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
