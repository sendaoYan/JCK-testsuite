/*
 * @test
 * @summary com.sun.xml.internal.dtdparser.DTDEventListener conformance: hierarchy and declared members via reflection.
 * @run main DTDEventListenerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DTDEventListenerTest {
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
        Class<?> c = load("com.sun.xml.internal.dtdparser.DTDEventListener");
        check(c.getName().equals("com.sun.xml.internal.dtdparser.DTDEventListener"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.util.EventListener"), "implements java.util.EventListener");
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
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CHOICE"), "declares field CHOICE");
        check(fs.contains("CONTENT_MODEL_ANY"), "declares field CONTENT_MODEL_ANY");
        check(fs.contains("CONTENT_MODEL_CHILDREN"), "declares field CONTENT_MODEL_CHILDREN");
        check(fs.contains("CONTENT_MODEL_EMPTY"), "declares field CONTENT_MODEL_EMPTY");
        check(fs.contains("CONTENT_MODEL_MIXED"), "declares field CONTENT_MODEL_MIXED");
        check(fs.contains("OCCURENCE_ONCE"), "declares field OCCURENCE_ONCE");
        check(fs.contains("OCCURENCE_ONE_OR_MORE"), "declares field OCCURENCE_ONE_OR_MORE");
        check(fs.contains("OCCURENCE_ZERO_OR_MORE"), "declares field OCCURENCE_ZERO_OR_MORE");
        check(fs.contains("OCCURENCE_ZERO_OR_ONE"), "declares field OCCURENCE_ZERO_OR_ONE");
        check(fs.contains("SEQUENCE"), "declares field SEQUENCE");
        check(fs.contains("USE_FIXED"), "declares field USE_FIXED");
        check(fs.contains("USE_IMPLIED"), "declares field USE_IMPLIED");
        check(fs.contains("USE_NORMAL"), "declares field USE_NORMAL");
        check(fs.contains("USE_REQUIRED"), "declares field USE_REQUIRED");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
