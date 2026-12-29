/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.Definitions conformance: hierarchy and declared members via reflection.
 * @run main DefinitionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DefinitionsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.Definitions");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.Definitions"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wsdl.framework.Entity"), "superclass com.sun.tools.internal.ws.wsdl.framework.Entity");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.ws.api.wsdl.TWSDLExtensible"), "implements com.sun.tools.internal.ws.api.wsdl.TWSDLExtensible");
        check(in.contains("com.sun.tools.internal.ws.wsdl.framework.Defining"), "implements com.sun.tools.internal.ws.wsdl.framework.Defining");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("add"), "declares add");
        check(ms.contains("addExtension"), "declares addExtension");
        check(ms.contains("addServiceOveride"), "declares addServiceOveride");
        check(ms.contains("bindings"), "declares bindings");
        check(ms.contains("extensions"), "declares extensions");
        check(ms.contains("getDocumentation"), "declares getDocumentation");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameValue"), "declares getNameValue");
        check(ms.contains("getNamespaceURI"), "declares getNamespaceURI");
        check(ms.contains("getParent"), "declares getParent");
        check(ms.contains("getTargetNamespaceURI"), "declares getTargetNamespaceURI");
        check(ms.contains("getTypes"), "declares getTypes");
        check(ms.contains("getWSDLElementName"), "declares getWSDLElementName");
        check(ms.contains("imports"), "declares imports");
        check(ms.contains("messages"), "declares messages");
        check(ms.contains("portTypes"), "declares portTypes");
        check(ms.contains("resolveBindings"), "declares resolveBindings");
        check(ms.contains("services"), "declares services");
        check(ms.contains("setDocumentation"), "declares setDocumentation");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setTargetNamespaceURI"), "declares setTargetNamespaceURI");
        check(ms.contains("setTypes"), "declares setTypes");
        check(ms.contains("validateThis"), "declares validateThis");
        check(ms.contains("withAllSubEntitiesDo"), "declares withAllSubEntitiesDo");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_bindings"), "declares field _bindings");
        check(fs.contains("_document"), "declares field _document");
        check(fs.contains("_documentation"), "declares field _documentation");
        check(fs.contains("_helper"), "declares field _helper");
        check(fs.contains("_importedNamespaces"), "declares field _importedNamespaces");
        check(fs.contains("_imports"), "declares field _imports");
        check(fs.contains("_messages"), "declares field _messages");
        check(fs.contains("_name"), "declares field _name");
        check(fs.contains("_portTypes"), "declares field _portTypes");
        check(fs.contains("_services"), "declares field _services");
        check(fs.contains("_targetNsURI"), "declares field _targetNsURI");
        check(fs.contains("_types"), "declares field _types");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.framework.AbstractDocument", "org.xml.sax.Locator"), "declares ctor(com.sun.tools.internal.ws.wsdl.framework.AbstractDocument,org.xml.sax.Locator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
