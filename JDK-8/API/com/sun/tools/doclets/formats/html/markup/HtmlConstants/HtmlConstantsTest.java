/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.markup.HtmlConstants conformance: hierarchy and declared members via reflection.
 * @run main HtmlConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HtmlConstantsTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.markup.HtmlConstants");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.markup.HtmlConstants"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLASS_PAGE_HEADING"), "declares field CLASS_PAGE_HEADING");
        check(fs.contains("CONTENT_HEADING"), "declares field CONTENT_HEADING");
        check(fs.contains("DETAILS_HEADING"), "declares field DETAILS_HEADING");
        check(fs.contains("END_OF_BOTTOM_NAVBAR"), "declares field END_OF_BOTTOM_NAVBAR");
        check(fs.contains("END_OF_CLASS_DATA"), "declares field END_OF_CLASS_DATA");
        check(fs.contains("END_OF_TOP_NAVBAR"), "declares field END_OF_TOP_NAVBAR");
        check(fs.contains("INHERITED_SUMMARY_HEADING"), "declares field INHERITED_SUMMARY_HEADING");
        check(fs.contains("MEMBER_HEADING"), "declares field MEMBER_HEADING");
        check(fs.contains("PACKAGE_HEADING"), "declares field PACKAGE_HEADING");
        check(fs.contains("PROFILE_HEADING"), "declares field PROFILE_HEADING");
        check(fs.contains("SERIALIZED_MEMBER_HEADING"), "declares field SERIALIZED_MEMBER_HEADING");
        check(fs.contains("START_OF_ANNOTATION_TYPE_DETAILS"), "declares field START_OF_ANNOTATION_TYPE_DETAILS");
        check(fs.contains("START_OF_ANNOTATION_TYPE_FIELD_DETAILS"), "declares field START_OF_ANNOTATION_TYPE_FIELD_DETAILS");
        check(fs.contains("START_OF_ANNOTATION_TYPE_FIELD_SUMMARY"), "declares field START_OF_ANNOTATION_TYPE_FIELD_SUMMARY");
        check(fs.contains("START_OF_ANNOTATION_TYPE_OPTIONAL_MEMBER_SUMMARY"), "declares field START_OF_ANNOTATION_TYPE_OPTIONAL_MEMBER_SUMMARY");
        check(fs.contains("START_OF_ANNOTATION_TYPE_REQUIRED_MEMBER_SUMMARY"), "declares field START_OF_ANNOTATION_TYPE_REQUIRED_MEMBER_SUMMARY");
        check(fs.contains("START_OF_BOTTOM_NAVBAR"), "declares field START_OF_BOTTOM_NAVBAR");
        check(fs.contains("START_OF_CLASS_DATA"), "declares field START_OF_CLASS_DATA");
        check(fs.contains("START_OF_CONSTRUCTOR_DETAILS"), "declares field START_OF_CONSTRUCTOR_DETAILS");
        check(fs.contains("START_OF_CONSTRUCTOR_SUMMARY"), "declares field START_OF_CONSTRUCTOR_SUMMARY");
        check(fs.contains("START_OF_ENUM_CONSTANT_DETAILS"), "declares field START_OF_ENUM_CONSTANT_DETAILS");
        check(fs.contains("START_OF_ENUM_CONSTANT_SUMMARY"), "declares field START_OF_ENUM_CONSTANT_SUMMARY");
        check(fs.contains("START_OF_FIELD_DETAILS"), "declares field START_OF_FIELD_DETAILS");
        check(fs.contains("START_OF_FIELD_SUMMARY"), "declares field START_OF_FIELD_SUMMARY");
        check(fs.contains("START_OF_METHOD_DETAILS"), "declares field START_OF_METHOD_DETAILS");
        check(fs.contains("START_OF_METHOD_SUMMARY"), "declares field START_OF_METHOD_SUMMARY");
        check(fs.contains("START_OF_NESTED_CLASS_SUMMARY"), "declares field START_OF_NESTED_CLASS_SUMMARY");
        check(fs.contains("START_OF_PROPERTY_DETAILS"), "declares field START_OF_PROPERTY_DETAILS");
        check(fs.contains("START_OF_PROPERTY_SUMMARY"), "declares field START_OF_PROPERTY_SUMMARY");
        check(fs.contains("START_OF_TOP_NAVBAR"), "declares field START_OF_TOP_NAVBAR");
        check(fs.contains("SUMMARY_HEADING"), "declares field SUMMARY_HEADING");
        check(fs.contains("TITLE_HEADING"), "declares field TITLE_HEADING");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
