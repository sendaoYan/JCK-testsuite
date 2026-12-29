/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.parser.Internalizer conformance: hierarchy and declared members via reflection.
 * @run main InternalizerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InternalizerTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.parser.Internalizer");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.parser.Internalizer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("copyInscopeNSAttributes"), "declares copyInscopeNSAttributes");
        check(ms.contains("evaluateXPathMultiNode"), "declares evaluateXPathMultiNode");
        check(ms.contains("fixNull"), "declares fixNull");
        check(ms.contains("getChildElements"), "declares getChildElements");
        check(ms.contains("getWSDLDefintionNode"), "declares getWSDLDefintionNode");
        check(ms.contains("insertBinding"), "declares insertBinding");
        check(ms.contains("insertJAXWSBindingsElement"), "declares insertJAXWSBindingsElement");
        check(ms.contains("insertXMLSchemaElement"), "declares insertXMLSchemaElement");
        check(ms.contains("internalize"), "declares internalize");
        check(ms.contains("isGlobalBinding"), "declares isGlobalBinding");
        check(ms.contains("isJAXBBindingElement"), "declares isJAXBBindingElement");
        check(ms.contains("isJAXBBindings"), "declares isJAXBBindings");
        check(ms.contains("isJAXWSBindingElement"), "declares isJAXWSBindingElement");
        check(ms.contains("isJAXWSBindings"), "declares isJAXWSBindings");
        check(ms.contains("isTopLevelBinding"), "declares isTopLevelBinding");
        check(ms.contains("isWSDLDefinition"), "declares isWSDLDefinition");
        check(ms.contains("moveUnder"), "declares moveUnder");
        check(ms.contains("refineSchemaTarget"), "declares refineSchemaTarget");
        check(ms.contains("refineWSDLTarget"), "declares refineWSDLTarget");
        check(ms.contains("reportError"), "declares reportError");
        check(ms.contains("transform"), "declares transform");
        check(ms.contains("validate"), "declares validate");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("errorReceiver"), "declares field errorReceiver");
        check(fs.contains("forest"), "declares field forest");
        check(fs.contains("xpath"), "declares field xpath");
        check(fs.contains("xpf"), "declares field xpf");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.parser.DOMForest", "com.sun.tools.internal.ws.wscompile.WsimportOptions", "com.sun.tools.internal.ws.wscompile.ErrorReceiver"), "declares ctor(com.sun.tools.internal.ws.wsdl.parser.DOMForest,com.sun.tools.internal.ws.wscompile.WsimportOptions,com.sun.tools.internal.ws.wscompile.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
