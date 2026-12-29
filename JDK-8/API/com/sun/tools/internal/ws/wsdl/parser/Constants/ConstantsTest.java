/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.parser.Constants conformance: hierarchy and declared members via reflection.
 * @run main ConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConstantsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.parser.Constants");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.parser.Constants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATTRVALUE_"), "declares field ATTRVALUE_");
        check(fs.contains("ATTRVALUE_ALL"), "declares field ATTRVALUE_ALL");
        check(fs.contains("ATTRVALUE_ANY"), "declares field ATTRVALUE_ANY");
        check(fs.contains("ATTRVALUE_DOCUMENT"), "declares field ATTRVALUE_DOCUMENT");
        check(fs.contains("ATTRVALUE_ENCODED"), "declares field ATTRVALUE_ENCODED");
        check(fs.contains("ATTRVALUE_EXTENSION"), "declares field ATTRVALUE_EXTENSION");
        check(fs.contains("ATTRVALUE_LAX"), "declares field ATTRVALUE_LAX");
        check(fs.contains("ATTRVALUE_LIST"), "declares field ATTRVALUE_LIST");
        check(fs.contains("ATTRVALUE_LITERAL"), "declares field ATTRVALUE_LITERAL");
        check(fs.contains("ATTRVALUE_LOCAL"), "declares field ATTRVALUE_LOCAL");
        check(fs.contains("ATTRVALUE_OPTIONAL"), "declares field ATTRVALUE_OPTIONAL");
        check(fs.contains("ATTRVALUE_OTHER"), "declares field ATTRVALUE_OTHER");
        check(fs.contains("ATTRVALUE_PROHIBITED"), "declares field ATTRVALUE_PROHIBITED");
        check(fs.contains("ATTRVALUE_QUALIFIED"), "declares field ATTRVALUE_QUALIFIED");
        check(fs.contains("ATTRVALUE_REQUIRED"), "declares field ATTRVALUE_REQUIRED");
        check(fs.contains("ATTRVALUE_RESTRICTION"), "declares field ATTRVALUE_RESTRICTION");
        check(fs.contains("ATTRVALUE_RPC"), "declares field ATTRVALUE_RPC");
        check(fs.contains("ATTRVALUE_SKIP"), "declares field ATTRVALUE_SKIP");
        check(fs.contains("ATTRVALUE_STRICT"), "declares field ATTRVALUE_STRICT");
        check(fs.contains("ATTRVALUE_SUBSTITUTION"), "declares field ATTRVALUE_SUBSTITUTION");
        check(fs.contains("ATTRVALUE_TARGET_NAMESPACE"), "declares field ATTRVALUE_TARGET_NAMESPACE");
        check(fs.contains("ATTRVALUE_UNBOUNDED"), "declares field ATTRVALUE_UNBOUNDED");
        check(fs.contains("ATTRVALUE_UNION"), "declares field ATTRVALUE_UNION");
        check(fs.contains("ATTRVALUE_UNQUALIFIED"), "declares field ATTRVALUE_UNQUALIFIED");
        check(fs.contains("ATTR_"), "declares field ATTR_");
        check(fs.contains("ATTR_ABSTRACT"), "declares field ATTR_ABSTRACT");
        check(fs.contains("ATTR_ATTRIBUTE_FORM_DEFAULT"), "declares field ATTR_ATTRIBUTE_FORM_DEFAULT");
        check(fs.contains("ATTR_BASE"), "declares field ATTR_BASE");
        check(fs.contains("ATTR_BINDING"), "declares field ATTR_BINDING");
        check(fs.contains("ATTR_BLOCK"), "declares field ATTR_BLOCK");
        check(fs.contains("ATTR_BLOCK_DEFAULT"), "declares field ATTR_BLOCK_DEFAULT");
        check(fs.contains("ATTR_DEFAULT"), "declares field ATTR_DEFAULT");
        check(fs.contains("ATTR_ELEMENT"), "declares field ATTR_ELEMENT");
        check(fs.contains("ATTR_ELEMENT_FORM_DEFAULT"), "declares field ATTR_ELEMENT_FORM_DEFAULT");
        check(fs.contains("ATTR_ENCODING_STYLE"), "declares field ATTR_ENCODING_STYLE");
        check(fs.contains("ATTR_FINAL"), "declares field ATTR_FINAL");
        check(fs.contains("ATTR_FINAL_DEFAULT"), "declares field ATTR_FINAL_DEFAULT");
        check(fs.contains("ATTR_FIXED"), "declares field ATTR_FIXED");
        check(fs.contains("ATTR_FORM"), "declares field ATTR_FORM");
        check(fs.contains("ATTR_ID"), "declares field ATTR_ID");
        check(fs.contains("ATTR_ITEM_TYPE"), "declares field ATTR_ITEM_TYPE");
        check(fs.contains("ATTR_LOCATION"), "declares field ATTR_LOCATION");
        check(fs.contains("ATTR_MAX_OCCURS"), "declares field ATTR_MAX_OCCURS");
        check(fs.contains("ATTR_MEMBER_TYPES"), "declares field ATTR_MEMBER_TYPES");
        check(fs.contains("ATTR_MESSAGE"), "declares field ATTR_MESSAGE");
        check(fs.contains("ATTR_MIN_OCCURS"), "declares field ATTR_MIN_OCCURS");
        check(fs.contains("ATTR_MIXED"), "declares field ATTR_MIXED");
        check(fs.contains("ATTR_NAME"), "declares field ATTR_NAME");
        check(fs.contains("ATTR_NAMESPACE"), "declares field ATTR_NAMESPACE");
        check(fs.contains("ATTR_NILLABLE"), "declares field ATTR_NILLABLE");
        check(fs.contains("ATTR_PARAMETER_ORDER"), "declares field ATTR_PARAMETER_ORDER");
        check(fs.contains("ATTR_PART"), "declares field ATTR_PART");
        check(fs.contains("ATTR_PARTS"), "declares field ATTR_PARTS");
        check(fs.contains("ATTR_PROCESS_CONTENTS"), "declares field ATTR_PROCESS_CONTENTS");
        check(fs.contains("ATTR_PUBLIC"), "declares field ATTR_PUBLIC");
        check(fs.contains("ATTR_REF"), "declares field ATTR_REF");
        check(fs.contains("ATTR_REFER"), "declares field ATTR_REFER");
        check(fs.contains("ATTR_REQUIRED"), "declares field ATTR_REQUIRED");
        check(fs.contains("ATTR_SCHEMA_LOCATION"), "declares field ATTR_SCHEMA_LOCATION");
        check(fs.contains("ATTR_SOAP_ACTION"), "declares field ATTR_SOAP_ACTION");
        check(fs.contains("ATTR_STYLE"), "declares field ATTR_STYLE");
        check(fs.contains("ATTR_SUBSTITUTION_GROUP"), "declares field ATTR_SUBSTITUTION_GROUP");
        check(fs.contains("ATTR_SYSTEM"), "declares field ATTR_SYSTEM");
        check(fs.contains("ATTR_TARGET_NAMESPACE"), "declares field ATTR_TARGET_NAMESPACE");
        check(fs.contains("ATTR_TRANSPORT"), "declares field ATTR_TRANSPORT");
        check(fs.contains("ATTR_TYPE"), "declares field ATTR_TYPE");
        check(fs.contains("ATTR_USE"), "declares field ATTR_USE");
        check(fs.contains("ATTR_VALUE"), "declares field ATTR_VALUE");
        check(fs.contains("ATTR_VERB"), "declares field ATTR_VERB");
        check(fs.contains("ATTR_VERSION"), "declares field ATTR_VERSION");
        check(fs.contains("ATTR_XPATH"), "declares field ATTR_XPATH");
        check(fs.contains("FALSE"), "declares field FALSE");
        check(fs.contains("NS_"), "declares field NS_");
        check(fs.contains("NS_WSDL"), "declares field NS_WSDL");
        check(fs.contains("NS_WSDL_HTTP"), "declares field NS_WSDL_HTTP");
        check(fs.contains("NS_WSDL_MIME"), "declares field NS_WSDL_MIME");
        check(fs.contains("NS_WSDL_SOAP"), "declares field NS_WSDL_SOAP");
        check(fs.contains("NS_WSDL_SOAP12"), "declares field NS_WSDL_SOAP12");
        check(fs.contains("NS_XML"), "declares field NS_XML");
        check(fs.contains("NS_XMLNS"), "declares field NS_XMLNS");
        check(fs.contains("NS_XSD"), "declares field NS_XSD");
        check(fs.contains("NS_XSI"), "declares field NS_XSI");
        check(fs.contains("TAG_"), "declares field TAG_");
        check(fs.contains("TAG_BINDING"), "declares field TAG_BINDING");
        check(fs.contains("TAG_DEFINITIONS"), "declares field TAG_DEFINITIONS");
        check(fs.contains("TAG_DOCUMENTATION"), "declares field TAG_DOCUMENTATION");
        check(fs.contains("TAG_FAULT"), "declares field TAG_FAULT");
        check(fs.contains("TAG_INPUT"), "declares field TAG_INPUT");
        check(fs.contains("TAG_MESSAGE"), "declares field TAG_MESSAGE");
        check(fs.contains("TAG_OPERATION"), "declares field TAG_OPERATION");
        check(fs.contains("TAG_OUTPUT"), "declares field TAG_OUTPUT");
        check(fs.contains("TAG_PART"), "declares field TAG_PART");
        check(fs.contains("TAG_PORT"), "declares field TAG_PORT");
        check(fs.contains("TAG_PORT_TYPE"), "declares field TAG_PORT_TYPE");
        check(fs.contains("TAG_SERVICE"), "declares field TAG_SERVICE");
        check(fs.contains("TAG_TYPES"), "declares field TAG_TYPES");
        check(fs.contains("TRUE"), "declares field TRUE");
        check(fs.contains("XMLNS"), "declares field XMLNS");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
