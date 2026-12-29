/*
 * @test
 * @summary com.sun.xml.internal.dtdparser.DTDHandlerBase conformance: hierarchy and declared members via reflection.
 * @run main DTDHandlerBaseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DTDHandlerBaseTest {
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
        Class<?> c = load("com.sun.xml.internal.dtdparser.DTDHandlerBase");
        check(c.getName().equals("com.sun.xml.internal.dtdparser.DTDHandlerBase"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.dtdparser.DTDEventListener"), "implements com.sun.xml.internal.dtdparser.DTDEventListener");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attributeDecl"), "declares attributeDecl");
        check(ms.contains("characters"), "declares characters");
        check(ms.contains("childElement"), "declares childElement");
        check(ms.contains("comment"), "declares comment");
        check(ms.contains("connector"), "declares connector");
        check(ms.contains("endCDATA"), "declares endCDATA");
        check(ms.contains("endContentModel"), "declares endContentModel");
        check(ms.contains("endDTD"), "declares endDTD");
        check(ms.contains("endModelGroup"), "declares endModelGroup");
        check(ms.contains("error"), "declares error");
        check(ms.contains("externalGeneralEntityDecl"), "declares externalGeneralEntityDecl");
        check(ms.contains("externalParameterEntityDecl"), "declares externalParameterEntityDecl");
        check(ms.contains("fatalError"), "declares fatalError");
        check(ms.contains("ignorableWhitespace"), "declares ignorableWhitespace");
        check(ms.contains("internalGeneralEntityDecl"), "declares internalGeneralEntityDecl");
        check(ms.contains("internalParameterEntityDecl"), "declares internalParameterEntityDecl");
        check(ms.contains("mixedElement"), "declares mixedElement");
        check(ms.contains("notationDecl"), "declares notationDecl");
        check(ms.contains("processingInstruction"), "declares processingInstruction");
        check(ms.contains("setDocumentLocator"), "declares setDocumentLocator");
        check(ms.contains("startCDATA"), "declares startCDATA");
        check(ms.contains("startContentModel"), "declares startContentModel");
        check(ms.contains("startDTD"), "declares startDTD");
        check(ms.contains("startModelGroup"), "declares startModelGroup");
        check(ms.contains("unparsedEntityDecl"), "declares unparsedEntityDecl");
        check(ms.contains("warning"), "declares warning");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
