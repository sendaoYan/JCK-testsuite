/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.WSDLConstants conformance: hierarchy and declared members via reflection.
 * @run main WSDLConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WSDLConstantsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.WSDLConstants");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.WSDLConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NS_WSDL"), "declares field NS_WSDL");
        check(fs.contains("NS_XMLNS"), "declares field NS_XMLNS");
        check(fs.contains("QNAME_ATTR_ARRAY_TYPE"), "declares field QNAME_ATTR_ARRAY_TYPE");
        check(fs.contains("QNAME_BINDING"), "declares field QNAME_BINDING");
        check(fs.contains("QNAME_DEFINITIONS"), "declares field QNAME_DEFINITIONS");
        check(fs.contains("QNAME_DOCUMENTATION"), "declares field QNAME_DOCUMENTATION");
        check(fs.contains("QNAME_FAULT"), "declares field QNAME_FAULT");
        check(fs.contains("QNAME_IMPORT"), "declares field QNAME_IMPORT");
        check(fs.contains("QNAME_INPUT"), "declares field QNAME_INPUT");
        check(fs.contains("QNAME_MESSAGE"), "declares field QNAME_MESSAGE");
        check(fs.contains("QNAME_OPERATION"), "declares field QNAME_OPERATION");
        check(fs.contains("QNAME_OUTPUT"), "declares field QNAME_OUTPUT");
        check(fs.contains("QNAME_PART"), "declares field QNAME_PART");
        check(fs.contains("QNAME_PORT"), "declares field QNAME_PORT");
        check(fs.contains("QNAME_PORT_TYPE"), "declares field QNAME_PORT_TYPE");
        check(fs.contains("QNAME_SERVICE"), "declares field QNAME_SERVICE");
        check(fs.contains("QNAME_TYPES"), "declares field QNAME_TYPES");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
