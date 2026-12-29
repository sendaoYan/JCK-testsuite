/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.SectionName conformance: hierarchy and declared members via reflection.
 * @run main SectionNameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SectionNameTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.SectionName");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.SectionName"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANNOTATION_TYPE_ELEMENT_DETAIL"), "declares field ANNOTATION_TYPE_ELEMENT_DETAIL");
        check(fs.contains("ANNOTATION_TYPE_FIELD_DETAIL"), "declares field ANNOTATION_TYPE_FIELD_DETAIL");
        check(fs.contains("ANNOTATION_TYPE_FIELD_SUMMARY"), "declares field ANNOTATION_TYPE_FIELD_SUMMARY");
        check(fs.contains("ANNOTATION_TYPE_OPTIONAL_ELEMENT_SUMMARY"), "declares field ANNOTATION_TYPE_OPTIONAL_ELEMENT_SUMMARY");
        check(fs.contains("ANNOTATION_TYPE_REQUIRED_ELEMENT_SUMMARY"), "declares field ANNOTATION_TYPE_REQUIRED_ELEMENT_SUMMARY");
        check(fs.contains("CONSTRUCTOR_DETAIL"), "declares field CONSTRUCTOR_DETAIL");
        check(fs.contains("CONSTRUCTOR_SUMMARY"), "declares field CONSTRUCTOR_SUMMARY");
        check(fs.contains("ENUM_CONSTANTS_INHERITANCE"), "declares field ENUM_CONSTANTS_INHERITANCE");
        check(fs.contains("ENUM_CONSTANT_DETAIL"), "declares field ENUM_CONSTANT_DETAIL");
        check(fs.contains("ENUM_CONSTANT_SUMMARY"), "declares field ENUM_CONSTANT_SUMMARY");
        check(fs.contains("FIELDS_INHERITANCE"), "declares field FIELDS_INHERITANCE");
        check(fs.contains("FIELD_DETAIL"), "declares field FIELD_DETAIL");
        check(fs.contains("FIELD_SUMMARY"), "declares field FIELD_SUMMARY");
        check(fs.contains("METHODS_INHERITANCE"), "declares field METHODS_INHERITANCE");
        check(fs.contains("METHOD_DETAIL"), "declares field METHOD_DETAIL");
        check(fs.contains("METHOD_SUMMARY"), "declares field METHOD_SUMMARY");
        check(fs.contains("NAVBAR_BOTTOM"), "declares field NAVBAR_BOTTOM");
        check(fs.contains("NAVBAR_BOTTOM_FIRSTROW"), "declares field NAVBAR_BOTTOM_FIRSTROW");
        check(fs.contains("NAVBAR_TOP"), "declares field NAVBAR_TOP");
        check(fs.contains("NAVBAR_TOP_FIRSTROW"), "declares field NAVBAR_TOP_FIRSTROW");
        check(fs.contains("NESTED_CLASSES_INHERITANCE"), "declares field NESTED_CLASSES_INHERITANCE");
        check(fs.contains("NESTED_CLASS_SUMMARY"), "declares field NESTED_CLASS_SUMMARY");
        check(fs.contains("OVERVIEW_DESCRIPTION"), "declares field OVERVIEW_DESCRIPTION");
        check(fs.contains("PACKAGE_DESCRIPTION"), "declares field PACKAGE_DESCRIPTION");
        check(fs.contains("PROPERTIES_INHERITANCE"), "declares field PROPERTIES_INHERITANCE");
        check(fs.contains("PROPERTY_DETAIL"), "declares field PROPERTY_DETAIL");
        check(fs.contains("PROPERTY_SUMMARY"), "declares field PROPERTY_SUMMARY");
        check(fs.contains("SKIP_NAVBAR_BOTTOM"), "declares field SKIP_NAVBAR_BOTTOM");
        check(fs.contains("SKIP_NAVBAR_TOP"), "declares field SKIP_NAVBAR_TOP");
        check(fs.contains("UNNAMED_PACKAGE_ANCHOR"), "declares field UNNAMED_PACKAGE_ANCHOR");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
