/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.schema.SchemaConstants conformance: hierarchy and declared members via reflection.
 * @run main SchemaConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SchemaConstantsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.schema.SchemaConstants");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.schema.SchemaConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NS_XMLNS"), "declares field NS_XMLNS");
        check(fs.contains("NS_XSD"), "declares field NS_XSD");
        check(fs.contains("NS_XSI"), "declares field NS_XSI");
        check(fs.contains("QNAME_ALL"), "declares field QNAME_ALL");
        check(fs.contains("QNAME_ANNOTATION"), "declares field QNAME_ANNOTATION");
        check(fs.contains("QNAME_ANY"), "declares field QNAME_ANY");
        check(fs.contains("QNAME_ANY_ATTRIBUTE"), "declares field QNAME_ANY_ATTRIBUTE");
        check(fs.contains("QNAME_ATTRIBUTE"), "declares field QNAME_ATTRIBUTE");
        check(fs.contains("QNAME_ATTRIBUTE_GROUP"), "declares field QNAME_ATTRIBUTE_GROUP");
        check(fs.contains("QNAME_CHOICE"), "declares field QNAME_CHOICE");
        check(fs.contains("QNAME_COMPLEX_CONTENT"), "declares field QNAME_COMPLEX_CONTENT");
        check(fs.contains("QNAME_COMPLEX_TYPE"), "declares field QNAME_COMPLEX_TYPE");
        check(fs.contains("QNAME_ELEMENT"), "declares field QNAME_ELEMENT");
        check(fs.contains("QNAME_ENUMERATION"), "declares field QNAME_ENUMERATION");
        check(fs.contains("QNAME_EXTENSION"), "declares field QNAME_EXTENSION");
        check(fs.contains("QNAME_FIELD"), "declares field QNAME_FIELD");
        check(fs.contains("QNAME_FRACTION_DIGITS"), "declares field QNAME_FRACTION_DIGITS");
        check(fs.contains("QNAME_GROUP"), "declares field QNAME_GROUP");
        check(fs.contains("QNAME_IMPORT"), "declares field QNAME_IMPORT");
        check(fs.contains("QNAME_INCLUDE"), "declares field QNAME_INCLUDE");
        check(fs.contains("QNAME_KEY"), "declares field QNAME_KEY");
        check(fs.contains("QNAME_KEYREF"), "declares field QNAME_KEYREF");
        check(fs.contains("QNAME_LENGTH"), "declares field QNAME_LENGTH");
        check(fs.contains("QNAME_LIST"), "declares field QNAME_LIST");
        check(fs.contains("QNAME_MAX_EXCLUSIVE"), "declares field QNAME_MAX_EXCLUSIVE");
        check(fs.contains("QNAME_MAX_INCLUSIVE"), "declares field QNAME_MAX_INCLUSIVE");
        check(fs.contains("QNAME_MAX_LENGTH"), "declares field QNAME_MAX_LENGTH");
        check(fs.contains("QNAME_MIN_EXCLUSIVE"), "declares field QNAME_MIN_EXCLUSIVE");
        check(fs.contains("QNAME_MIN_INCLUSIVE"), "declares field QNAME_MIN_INCLUSIVE");
        check(fs.contains("QNAME_MIN_LENGTH"), "declares field QNAME_MIN_LENGTH");
        check(fs.contains("QNAME_NOTATION"), "declares field QNAME_NOTATION");
        check(fs.contains("QNAME_PATTERN"), "declares field QNAME_PATTERN");
        check(fs.contains("QNAME_PRECISION"), "declares field QNAME_PRECISION");
        check(fs.contains("QNAME_REDEFINE"), "declares field QNAME_REDEFINE");
        check(fs.contains("QNAME_RESTRICTION"), "declares field QNAME_RESTRICTION");
        check(fs.contains("QNAME_SCALE"), "declares field QNAME_SCALE");
        check(fs.contains("QNAME_SCHEMA"), "declares field QNAME_SCHEMA");
        check(fs.contains("QNAME_SELECTOR"), "declares field QNAME_SELECTOR");
        check(fs.contains("QNAME_SEQUENCE"), "declares field QNAME_SEQUENCE");
        check(fs.contains("QNAME_SIMPLE_CONTENT"), "declares field QNAME_SIMPLE_CONTENT");
        check(fs.contains("QNAME_SIMPLE_TYPE"), "declares field QNAME_SIMPLE_TYPE");
        check(fs.contains("QNAME_TOTAL_DIGITS"), "declares field QNAME_TOTAL_DIGITS");
        check(fs.contains("QNAME_TYPE_ANY_URI"), "declares field QNAME_TYPE_ANY_URI");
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
        check(fs.contains("QNAME_TYPE_SIMPLE_URTYPE"), "declares field QNAME_TYPE_SIMPLE_URTYPE");
        check(fs.contains("QNAME_TYPE_STRING"), "declares field QNAME_TYPE_STRING");
        check(fs.contains("QNAME_TYPE_TIME"), "declares field QNAME_TYPE_TIME");
        check(fs.contains("QNAME_TYPE_TOKEN"), "declares field QNAME_TYPE_TOKEN");
        check(fs.contains("QNAME_TYPE_UNSIGNED_BYTE"), "declares field QNAME_TYPE_UNSIGNED_BYTE");
        check(fs.contains("QNAME_TYPE_UNSIGNED_INT"), "declares field QNAME_TYPE_UNSIGNED_INT");
        check(fs.contains("QNAME_TYPE_UNSIGNED_LONG"), "declares field QNAME_TYPE_UNSIGNED_LONG");
        check(fs.contains("QNAME_TYPE_UNSIGNED_SHORT"), "declares field QNAME_TYPE_UNSIGNED_SHORT");
        check(fs.contains("QNAME_TYPE_URTYPE"), "declares field QNAME_TYPE_URTYPE");
        check(fs.contains("QNAME_UNION"), "declares field QNAME_UNION");
        check(fs.contains("QNAME_UNIQUE"), "declares field QNAME_UNIQUE");
        check(fs.contains("QNAME_WHITE_SPACE"), "declares field QNAME_WHITE_SPACE");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
