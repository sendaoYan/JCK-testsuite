/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.soap.SOAP12Constants conformance: hierarchy and declared members via reflection.
 * @run main SOAP12ConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SOAP12ConstantsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.soap.SOAP12Constants");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.soap.SOAP12Constants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NS_SOAP_ENCODING"), "declares field NS_SOAP_ENCODING");
        check(fs.contains("NS_WSDL_SOAP"), "declares field NS_WSDL_SOAP");
        check(fs.contains("QNAME_ADDRESS"), "declares field QNAME_ADDRESS");
        check(fs.contains("QNAME_ATTR_ARRAY_SIZE"), "declares field QNAME_ATTR_ARRAY_SIZE");
        check(fs.contains("QNAME_ATTR_ARRAY_TYPE"), "declares field QNAME_ATTR_ARRAY_TYPE");
        check(fs.contains("QNAME_ATTR_GROUP_COMMON_ATTRIBUTES"), "declares field QNAME_ATTR_GROUP_COMMON_ATTRIBUTES");
        check(fs.contains("QNAME_ATTR_HREF"), "declares field QNAME_ATTR_HREF");
        check(fs.contains("QNAME_ATTR_ID"), "declares field QNAME_ATTR_ID");
        check(fs.contains("QNAME_ATTR_ITEM_TYPE"), "declares field QNAME_ATTR_ITEM_TYPE");
        check(fs.contains("QNAME_ATTR_OFFSET"), "declares field QNAME_ATTR_OFFSET");
        check(fs.contains("QNAME_ATTR_POSITION"), "declares field QNAME_ATTR_POSITION");
        check(fs.contains("QNAME_BINDING"), "declares field QNAME_BINDING");
        check(fs.contains("QNAME_BODY"), "declares field QNAME_BODY");
        check(fs.contains("QNAME_ELEMENT_ANY_URI"), "declares field QNAME_ELEMENT_ANY_URI");
        check(fs.contains("QNAME_ELEMENT_BASE64_BINARY"), "declares field QNAME_ELEMENT_BASE64_BINARY");
        check(fs.contains("QNAME_ELEMENT_BOOLEAN"), "declares field QNAME_ELEMENT_BOOLEAN");
        check(fs.contains("QNAME_ELEMENT_BYTE"), "declares field QNAME_ELEMENT_BYTE");
        check(fs.contains("QNAME_ELEMENT_DATE"), "declares field QNAME_ELEMENT_DATE");
        check(fs.contains("QNAME_ELEMENT_DATE_TIME"), "declares field QNAME_ELEMENT_DATE_TIME");
        check(fs.contains("QNAME_ELEMENT_DECIMAL"), "declares field QNAME_ELEMENT_DECIMAL");
        check(fs.contains("QNAME_ELEMENT_DOUBLE"), "declares field QNAME_ELEMENT_DOUBLE");
        check(fs.contains("QNAME_ELEMENT_DURATION"), "declares field QNAME_ELEMENT_DURATION");
        check(fs.contains("QNAME_ELEMENT_ENTITIES"), "declares field QNAME_ELEMENT_ENTITIES");
        check(fs.contains("QNAME_ELEMENT_ENTITY"), "declares field QNAME_ELEMENT_ENTITY");
        check(fs.contains("QNAME_ELEMENT_FLOAT"), "declares field QNAME_ELEMENT_FLOAT");
        check(fs.contains("QNAME_ELEMENT_G_DAY"), "declares field QNAME_ELEMENT_G_DAY");
        check(fs.contains("QNAME_ELEMENT_G_MONTH"), "declares field QNAME_ELEMENT_G_MONTH");
        check(fs.contains("QNAME_ELEMENT_G_MONTH_DAY"), "declares field QNAME_ELEMENT_G_MONTH_DAY");
        check(fs.contains("QNAME_ELEMENT_G_YEAR"), "declares field QNAME_ELEMENT_G_YEAR");
        check(fs.contains("QNAME_ELEMENT_G_YEAR_MONTH"), "declares field QNAME_ELEMENT_G_YEAR_MONTH");
        check(fs.contains("QNAME_ELEMENT_HEX_BINARY"), "declares field QNAME_ELEMENT_HEX_BINARY");
        check(fs.contains("QNAME_ELEMENT_ID"), "declares field QNAME_ELEMENT_ID");
        check(fs.contains("QNAME_ELEMENT_IDREF"), "declares field QNAME_ELEMENT_IDREF");
        check(fs.contains("QNAME_ELEMENT_IDREFS"), "declares field QNAME_ELEMENT_IDREFS");
        check(fs.contains("QNAME_ELEMENT_INT"), "declares field QNAME_ELEMENT_INT");
        check(fs.contains("QNAME_ELEMENT_INTEGER"), "declares field QNAME_ELEMENT_INTEGER");
        check(fs.contains("QNAME_ELEMENT_LONG"), "declares field QNAME_ELEMENT_LONG");
        check(fs.contains("QNAME_ELEMENT_NAME"), "declares field QNAME_ELEMENT_NAME");
        check(fs.contains("QNAME_ELEMENT_NCNAME"), "declares field QNAME_ELEMENT_NCNAME");
        check(fs.contains("QNAME_ELEMENT_NEGATIVE_INTEGER"), "declares field QNAME_ELEMENT_NEGATIVE_INTEGER");
        check(fs.contains("QNAME_ELEMENT_NMTOKEN"), "declares field QNAME_ELEMENT_NMTOKEN");
        check(fs.contains("QNAME_ELEMENT_NMTOKENS"), "declares field QNAME_ELEMENT_NMTOKENS");
        check(fs.contains("QNAME_ELEMENT_NON_NEGATIVE_INTEGER"), "declares field QNAME_ELEMENT_NON_NEGATIVE_INTEGER");
        check(fs.contains("QNAME_ELEMENT_NON_POSITIVE_INTEGER"), "declares field QNAME_ELEMENT_NON_POSITIVE_INTEGER");
        check(fs.contains("QNAME_ELEMENT_NORMALIZED_STRING"), "declares field QNAME_ELEMENT_NORMALIZED_STRING");
        check(fs.contains("QNAME_ELEMENT_NOTATION"), "declares field QNAME_ELEMENT_NOTATION");
        check(fs.contains("QNAME_ELEMENT_POSITIVE_INTEGER"), "declares field QNAME_ELEMENT_POSITIVE_INTEGER");
        check(fs.contains("QNAME_ELEMENT_QNAME"), "declares field QNAME_ELEMENT_QNAME");
        check(fs.contains("QNAME_ELEMENT_SHORT"), "declares field QNAME_ELEMENT_SHORT");
        check(fs.contains("QNAME_ELEMENT_STRING"), "declares field QNAME_ELEMENT_STRING");
        check(fs.contains("QNAME_ELEMENT_TIME"), "declares field QNAME_ELEMENT_TIME");
        check(fs.contains("QNAME_ELEMENT_TOKEN"), "declares field QNAME_ELEMENT_TOKEN");
        check(fs.contains("QNAME_ELEMENT_UNSIGNED_BYTE"), "declares field QNAME_ELEMENT_UNSIGNED_BYTE");
        check(fs.contains("QNAME_ELEMENT_UNSIGNED_INT"), "declares field QNAME_ELEMENT_UNSIGNED_INT");
        check(fs.contains("QNAME_ELEMENT_UNSIGNED_LONG"), "declares field QNAME_ELEMENT_UNSIGNED_LONG");
        check(fs.contains("QNAME_ELEMENT_UNSIGNED_SHORT"), "declares field QNAME_ELEMENT_UNSIGNED_SHORT");
        check(fs.contains("QNAME_FAULT"), "declares field QNAME_FAULT");
        check(fs.contains("QNAME_HEADER"), "declares field QNAME_HEADER");
        check(fs.contains("QNAME_HEADERFAULT"), "declares field QNAME_HEADERFAULT");
        check(fs.contains("QNAME_OPERATION"), "declares field QNAME_OPERATION");
        check(fs.contains("QNAME_TYPE_ANY_URI"), "declares field QNAME_TYPE_ANY_URI");
        check(fs.contains("QNAME_TYPE_ARRAY"), "declares field QNAME_TYPE_ARRAY");
        check(fs.contains("QNAME_TYPE_BASE64"), "declares field QNAME_TYPE_BASE64");
        check(fs.contains("QNAME_TYPE_BASE64_BINARY"), "declares field QNAME_TYPE_BASE64_BINARY");
        check(fs.contains("QNAME_TYPE_BOOLEAN"), "declares field QNAME_TYPE_BOOLEAN");
        check(fs.contains("QNAME_TYPE_BYTE"), "declares field QNAME_TYPE_BYTE");
        check(fs.contains("QNAME_TYPE_DATE"), "declares field QNAME_TYPE_DATE");
        check(fs.contains("QNAME_TYPE_DATE_TIME"), "declares field QNAME_TYPE_DATE_TIME");
        check(fs.contains("QNAME_TYPE_DECIMAL"), "declares field QNAME_TYPE_DECIMAL");
        check(fs.contains("QNAME_TYPE_DOUBLE"), "declares field QNAME_TYPE_DOUBLE");
        check(fs.contains("QNAME_TYPE_DURATION"), "declares field QNAME_TYPE_DURATION");
        check(fs.contains("QNAME_TYPE_ENTITIES"), "declares field QNAME_TYPE_ENTITIES");
        check(fs.contains("QNAME_TYPE_ENTITY"), "declares field QNAME_TYPE_ENTITY");
        check(fs.contains("QNAME_TYPE_FLOAT"), "declares field QNAME_TYPE_FLOAT");
        check(fs.contains("QNAME_TYPE_G_DAY"), "declares field QNAME_TYPE_G_DAY");
        check(fs.contains("QNAME_TYPE_G_MONTH"), "declares field QNAME_TYPE_G_MONTH");
        check(fs.contains("QNAME_TYPE_G_MONTH_DAY"), "declares field QNAME_TYPE_G_MONTH_DAY");
        check(fs.contains("QNAME_TYPE_G_YEAR"), "declares field QNAME_TYPE_G_YEAR");
        check(fs.contains("QNAME_TYPE_G_YEAR_MONTH"), "declares field QNAME_TYPE_G_YEAR_MONTH");
        check(fs.contains("QNAME_TYPE_HEX_BINARY"), "declares field QNAME_TYPE_HEX_BINARY");
        check(fs.contains("QNAME_TYPE_ID"), "declares field QNAME_TYPE_ID");
        check(fs.contains("QNAME_TYPE_IDREF"), "declares field QNAME_TYPE_IDREF");
        check(fs.contains("QNAME_TYPE_IDREFS"), "declares field QNAME_TYPE_IDREFS");
        check(fs.contains("QNAME_TYPE_INT"), "declares field QNAME_TYPE_INT");
        check(fs.contains("QNAME_TYPE_INTEGER"), "declares field QNAME_TYPE_INTEGER");
        check(fs.contains("QNAME_TYPE_LANGUAGE"), "declares field QNAME_TYPE_LANGUAGE");
        check(fs.contains("QNAME_TYPE_LONG"), "declares field QNAME_TYPE_LONG");
        check(fs.contains("QNAME_TYPE_NAME"), "declares field QNAME_TYPE_NAME");
        check(fs.contains("QNAME_TYPE_NCNAME"), "declares field QNAME_TYPE_NCNAME");
        check(fs.contains("QNAME_TYPE_NEGATIVE_INTEGER"), "declares field QNAME_TYPE_NEGATIVE_INTEGER");
        check(fs.contains("QNAME_TYPE_NMTOKEN"), "declares field QNAME_TYPE_NMTOKEN");
        check(fs.contains("QNAME_TYPE_NMTOKENS"), "declares field QNAME_TYPE_NMTOKENS");
        check(fs.contains("QNAME_TYPE_NON_NEGATIVE_INTEGER"), "declares field QNAME_TYPE_NON_NEGATIVE_INTEGER");
        check(fs.contains("QNAME_TYPE_NON_POSITIVE_INTEGER"), "declares field QNAME_TYPE_NON_POSITIVE_INTEGER");
        check(fs.contains("QNAME_TYPE_NORMALIZED_STRING"), "declares field QNAME_TYPE_NORMALIZED_STRING");
        check(fs.contains("QNAME_TYPE_NOTATION"), "declares field QNAME_TYPE_NOTATION");
        check(fs.contains("QNAME_TYPE_POSITIVE_INTEGER"), "declares field QNAME_TYPE_POSITIVE_INTEGER");
        check(fs.contains("QNAME_TYPE_QNAME"), "declares field QNAME_TYPE_QNAME");
        check(fs.contains("QNAME_TYPE_SHORT"), "declares field QNAME_TYPE_SHORT");
        check(fs.contains("QNAME_TYPE_STRING"), "declares field QNAME_TYPE_STRING");
        check(fs.contains("QNAME_TYPE_TIME"), "declares field QNAME_TYPE_TIME");
        check(fs.contains("QNAME_TYPE_TOKEN"), "declares field QNAME_TYPE_TOKEN");
        check(fs.contains("QNAME_TYPE_UNSIGNED_BYTE"), "declares field QNAME_TYPE_UNSIGNED_BYTE");
        check(fs.contains("QNAME_TYPE_UNSIGNED_INT"), "declares field QNAME_TYPE_UNSIGNED_INT");
        check(fs.contains("QNAME_TYPE_UNSIGNED_LONG"), "declares field QNAME_TYPE_UNSIGNED_LONG");
        check(fs.contains("QNAME_TYPE_UNSIGNED_SHORT"), "declares field QNAME_TYPE_UNSIGNED_SHORT");
        check(fs.contains("URI_SOAP_TRANSPORT_HTTP"), "declares field URI_SOAP_TRANSPORT_HTTP");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
