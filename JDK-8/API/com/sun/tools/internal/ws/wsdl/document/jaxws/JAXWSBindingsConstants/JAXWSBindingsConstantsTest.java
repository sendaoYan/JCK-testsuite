/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.jaxws.JAXWSBindingsConstants conformance: hierarchy and declared members via reflection.
 * @run main JAXWSBindingsConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JAXWSBindingsConstantsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.jaxws.JAXWSBindingsConstants");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.jaxws.JAXWSBindingsConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("ELEMENT_ATTR"), "declares field ELEMENT_ATTR");
        check(fs.contains("ENABLE_ADDITIONAL_SOAPHEADER_MAPPING"), "declares field ENABLE_ADDITIONAL_SOAPHEADER_MAPPING");
        check(fs.contains("ENABLE_ASYNC_MAPPING"), "declares field ENABLE_ASYNC_MAPPING");
        check(fs.contains("ENABLE_MIME_CONTENT"), "declares field ENABLE_MIME_CONTENT");
        check(fs.contains("ENABLE_WRAPPER_STYLE"), "declares field ENABLE_WRAPPER_STYLE");
        check(fs.contains("EXCEPTION"), "declares field EXCEPTION");
        check(fs.contains("JAVADOC"), "declares field JAVADOC");
        check(fs.contains("JAXB_BINDINGS"), "declares field JAXB_BINDINGS");
        check(fs.contains("JAXB_BINDING_VERSION"), "declares field JAXB_BINDING_VERSION");
        check(fs.contains("JAXWS_BINDINGS"), "declares field JAXWS_BINDINGS");
        check(fs.contains("METHOD"), "declares field METHOD");
        check(fs.contains("NAME_ATTR"), "declares field NAME_ATTR");
        check(fs.contains("NODE_ATTR"), "declares field NODE_ATTR");
        check(fs.contains("NS_JAXB_BINDINGS"), "declares field NS_JAXB_BINDINGS");
        check(fs.contains("NS_JAXWS_BINDINGS"), "declares field NS_JAXWS_BINDINGS");
        check(fs.contains("NS_XJC_BINDINGS"), "declares field NS_XJC_BINDINGS");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("PARAMETER"), "declares field PARAMETER");
        check(fs.contains("PART_ATTR"), "declares field PART_ATTR");
        check(fs.contains("PROVIDER"), "declares field PROVIDER");
        check(fs.contains("VERSION_ATTR"), "declares field VERSION_ATTR");
        check(fs.contains("WSDL_LOCATION_ATTR"), "declares field WSDL_LOCATION_ATTR");
        check(fs.contains("XSD_ANNOTATION"), "declares field XSD_ANNOTATION");
        check(fs.contains("XSD_APPINFO"), "declares field XSD_APPINFO");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
