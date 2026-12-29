/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime conformance: hierarchy and declared members via reflection.
 * @run main NGCCRuntimeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NGCCRuntimeTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource"), "implements com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource");
        check(in.contains("org.xml.sax.ContentHandler"), "implements org.xml.sax.ContentHandler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("characters"), "declares characters");
        check(ms.contains("consumeAttribute"), "declares consumeAttribute");
        check(ms.contains("endDocument"), "declares endDocument");
        check(ms.contains("endElement"), "declares endElement");
        check(ms.contains("endPrefixMapping"), "declares endPrefixMapping");
        check(ms.contains("getAttributeIndex"), "declares getAttributeIndex");
        check(ms.contains("getCurrentAttributes"), "declares getCurrentAttributes");
        check(ms.contains("getLocator"), "declares getLocator");
        check(ms.contains("ignorableWhitespace"), "declares ignorableWhitespace");
        check(ms.contains("onEnterElementConsumed"), "declares onEnterElementConsumed");
        check(ms.contains("onLeaveElementConsumed"), "declares onLeaveElementConsumed");
        check(ms.contains("printIndent"), "declares printIndent");
        check(ms.contains("processList"), "declares processList");
        check(ms.contains("processPendingText"), "declares processPendingText");
        check(ms.contains("processingInstruction"), "declares processingInstruction");
        check(ms.contains("redirectSubtree"), "declares redirectSubtree");
        check(ms.contains("replace"), "declares replace");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("resolveNamespacePrefix"), "declares resolveNamespacePrefix");
        check(ms.contains("sendEnterAttribute"), "declares sendEnterAttribute");
        check(ms.contains("sendEnterElement"), "declares sendEnterElement");
        check(ms.contains("sendLeaveAttribute"), "declares sendLeaveAttribute");
        check(ms.contains("sendLeaveElement"), "declares sendLeaveElement");
        check(ms.contains("sendText"), "declares sendText");
        check(ms.contains("setDocumentLocator"), "declares setDocumentLocator");
        check(ms.contains("setRootHandler"), "declares setRootHandler");
        check(ms.contains("skippedEntity"), "declares skippedEntity");
        check(ms.contains("startDocument"), "declares startDocument");
        check(ms.contains("startElement"), "declares startElement");
        check(ms.contains("startPrefixMapping"), "declares startPrefixMapping");
        check(ms.contains("trace"), "declares trace");
        check(ms.contains("traceln"), "declares traceln");
        check(ms.contains("unexpectedX"), "declares unexpectedX");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IMPOSSIBLE"), "declares field IMPOSSIBLE");
        check(fs.contains("attStack"), "declares field attStack");
        check(fs.contains("currentAtts"), "declares field currentAtts");
        check(fs.contains("currentHandler"), "declares field currentHandler");
        check(fs.contains("indent"), "declares field indent");
        check(fs.contains("locator"), "declares field locator");
        check(fs.contains("namespaces"), "declares field namespaces");
        check(fs.contains("needIndent"), "declares field needIndent");
        check(fs.contains("nsEffectivePtr"), "declares field nsEffectivePtr");
        check(fs.contains("nsEffectiveStack"), "declares field nsEffectiveStack");
        check(fs.contains("redirect"), "declares field redirect");
        check(fs.contains("redirectionDepth"), "declares field redirectionDepth");
        check(fs.contains("text"), "declares field text");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
