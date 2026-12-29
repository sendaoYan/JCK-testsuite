/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.Port conformance: hierarchy and declared members via reflection.
 * @run main PortTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PortTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.Port");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.Port"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wsdl.framework.GlobalEntity"), "superclass com.sun.tools.internal.ws.wsdl.framework.GlobalEntity");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.ws.api.wsdl.TWSDLExtensible"), "implements com.sun.tools.internal.ws.api.wsdl.TWSDLExtensible");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("addExtension"), "declares addExtension");
        check(ms.contains("extensions"), "declares extensions");
        check(ms.contains("getBinding"), "declares getBinding");
        check(ms.contains("getDocumentation"), "declares getDocumentation");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getNameValue"), "declares getNameValue");
        check(ms.contains("getNamespaceURI"), "declares getNamespaceURI");
        check(ms.contains("getParent"), "declares getParent");
        check(ms.contains("getService"), "declares getService");
        check(ms.contains("getWSDLElementName"), "declares getWSDLElementName");
        check(ms.contains("resolveBinding"), "declares resolveBinding");
        check(ms.contains("setBinding"), "declares setBinding");
        check(ms.contains("setDocumentation"), "declares setDocumentation");
        check(ms.contains("setParent"), "declares setParent");
        check(ms.contains("setService"), "declares setService");
        check(ms.contains("validateThis"), "declares validateThis");
        check(ms.contains("withAllEntityReferencesDo"), "declares withAllEntityReferencesDo");
        check(ms.contains("withAllQNamesDo"), "declares withAllQNamesDo");
        check(ms.contains("withAllSubEntitiesDo"), "declares withAllSubEntitiesDo");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_binding"), "declares field _binding");
        check(fs.contains("_documentation"), "declares field _documentation");
        check(fs.contains("_helper"), "declares field _helper");
        check(fs.contains("_service"), "declares field _service");
        check(fs.contains("parent"), "declares field parent");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.framework.Defining", "org.xml.sax.Locator", "com.sun.tools.internal.ws.wscompile.ErrorReceiver"), "declares ctor(com.sun.tools.internal.ws.wsdl.framework.Defining,org.xml.sax.Locator,com.sun.tools.internal.ws.wscompile.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
