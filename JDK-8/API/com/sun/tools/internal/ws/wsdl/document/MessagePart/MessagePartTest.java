/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.MessagePart conformance: hierarchy and declared members via reflection.
 * @run main MessagePartTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MessagePartTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.MessagePart");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.MessagePart"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wsdl.framework.Entity"), "superclass com.sun.tools.internal.ws.wsdl.framework.Entity");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getBindingExtensibilityElementKind"), "declares getBindingExtensibilityElementKind");
        check(ms.contains("getDescriptor"), "declares getDescriptor");
        check(ms.contains("getDescriptorKind"), "declares getDescriptorKind");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getMode"), "declares getMode");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("isIN"), "declares isIN");
        check(ms.contains("isINOUT"), "declares isINOUT");
        check(ms.contains("isOUT"), "declares isOUT");
        check(ms.contains("isReturn"), "declares isReturn");
        check(ms.contains("setBindingExtensibilityElementKind"), "declares setBindingExtensibilityElementKind");
        check(ms.contains("setDescriptor"), "declares setDescriptor");
        check(ms.contains("setDescriptorKind"), "declares setDescriptorKind");
        check(ms.contains("setMode"), "declares setMode");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setReturn"), "declares setReturn");
        check(ms.contains("validateThis"), "declares validateThis");
        check(ms.contains("withAllEntityReferencesDo"), "declares withAllEntityReferencesDo");
        check(ms.contains("withAllQNamesDo"), "declares withAllQNamesDo");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PART_NOT_BOUNDED"), "declares field PART_NOT_BOUNDED");
        check(fs.contains("SOAP_BODY_BINDING"), "declares field SOAP_BODY_BINDING");
        check(fs.contains("SOAP_FAULT_BINDING"), "declares field SOAP_FAULT_BINDING");
        check(fs.contains("SOAP_HEADERFAULT_BINDING"), "declares field SOAP_HEADERFAULT_BINDING");
        check(fs.contains("SOAP_HEADER_BINDING"), "declares field SOAP_HEADER_BINDING");
        check(fs.contains("WSDL_MIME_BINDING"), "declares field WSDL_MIME_BINDING");
        check(fs.contains("_bindingKind"), "declares field _bindingKind");
        check(fs.contains("_descriptor"), "declares field _descriptor");
        check(fs.contains("_descriptorKind"), "declares field _descriptorKind");
        check(fs.contains("_name"), "declares field _name");
        check(fs.contains("isRet"), "declares field isRet");
        check(fs.contains("mode"), "declares field mode");
        check(hasCtor(c, "org.xml.sax.Locator"), "declares ctor(org.xml.sax.Locator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
