/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.framework.TWSDLParserContextImpl conformance: hierarchy and declared members via reflection.
 * @run main TWSDLParserContextImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TWSDLParserContextImplTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.framework.TWSDLParserContextImpl");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.framework.TWSDLParserContextImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.ws.api.wsdl.TWSDLParserContext"), "implements com.sun.tools.internal.ws.api.wsdl.TWSDLParserContext");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fireDoneParsingEntity"), "declares fireDoneParsingEntity");
        check(ms.contains("fireIgnoringExtension"), "declares fireIgnoringExtension");
        check(ms.contains("getDefaultNamespaceURI"), "declares getDefaultNamespaceURI");
        check(ms.contains("getDocument"), "declares getDocument");
        check(ms.contains("getFollowImports"), "declares getFollowImports");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getNamespaceURI"), "declares getNamespaceURI");
        check(ms.contains("getPrefixes"), "declares getPrefixes");
        check(ms.contains("getWSDLLocation"), "declares getWSDLLocation");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("popWSDLLocation"), "declares popWSDLLocation");
        check(ms.contains("push"), "declares push");
        check(ms.contains("pushWSDLLocation"), "declares pushWSDLLocation");
        check(ms.contains("registerNamespaces"), "declares registerNamespaces");
        check(ms.contains("setFollowImports"), "declares setFollowImports");
        check(ms.contains("setWSDLLocation"), "declares setWSDLLocation");
        check(ms.contains("translateQualifiedName"), "declares translateQualifiedName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PREFIX_XMLNS"), "declares field PREFIX_XMLNS");
        check(fs.contains("_document"), "declares field _document");
        check(fs.contains("_followImports"), "declares field _followImports");
        check(fs.contains("_listeners"), "declares field _listeners");
        check(fs.contains("_nsSupport"), "declares field _nsSupport");
        check(fs.contains("_wsdlLocation"), "declares field _wsdlLocation");
        check(fs.contains("errorReceiver"), "declares field errorReceiver");
        check(fs.contains("forest"), "declares field forest");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.parser.DOMForest", "com.sun.tools.internal.ws.wsdl.framework.AbstractDocument", "java.util.ArrayList", "com.sun.tools.internal.ws.wscompile.ErrorReceiver"), "declares ctor(com.sun.tools.internal.ws.wsdl.parser.DOMForest,com.sun.tools.internal.ws.wsdl.framework.AbstractDocument,java.util.ArrayList,com.sun.tools.internal.ws.wscompile.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
