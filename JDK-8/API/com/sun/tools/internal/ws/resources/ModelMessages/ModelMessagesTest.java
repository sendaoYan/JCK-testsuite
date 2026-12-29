/*
 * @test
 * @summary com.sun.tools.internal.ws.resources.ModelMessages conformance: hierarchy and declared members via reflection.
 * @run main ModelMessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModelMessagesTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.resources.ModelMessages");
        check(c.getName().equals("com.sun.tools.internal.ws.resources.ModelMessages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("CONSOLE_ERROR_REPORTER_LINE_X_OF_Y"), "declares CONSOLE_ERROR_REPORTER_LINE_X_OF_Y");
        check(ms.contains("CONSOLE_ERROR_REPORTER_UNKNOWN_LOCATION"), "declares CONSOLE_ERROR_REPORTER_UNKNOWN_LOCATION");
        check(ms.contains("MODEL_ARRAYWRAPPER_MEMBER_ALREADY_SET"), "declares MODEL_ARRAYWRAPPER_MEMBER_ALREADY_SET");
        check(ms.contains("MODEL_ARRAYWRAPPER_NO_CONTENT_MEMBER"), "declares MODEL_ARRAYWRAPPER_NO_CONTENT_MEMBER");
        check(ms.contains("MODEL_ARRAYWRAPPER_NO_PARENT"), "declares MODEL_ARRAYWRAPPER_NO_PARENT");
        check(ms.contains("MODEL_ARRAYWRAPPER_NO_SUBTYPES"), "declares MODEL_ARRAYWRAPPER_NO_SUBTYPES");
        check(ms.contains("MODEL_ARRAYWRAPPER_ONLY_ONE_MEMBER"), "declares MODEL_ARRAYWRAPPER_ONLY_ONE_MEMBER");
        check(ms.contains("MODEL_COMPLEX_TYPE_SIMPLE_CONTENT_RESERVED_NAME"), "declares MODEL_COMPLEX_TYPE_SIMPLE_CONTENT_RESERVED_NAME");
        check(ms.contains("MODEL_EXCEPTION_NOTUNIQUE"), "declares MODEL_EXCEPTION_NOTUNIQUE");
        check(ms.contains("MODEL_EXPORTER_UNSUPPORTED_CLASS"), "declares MODEL_EXPORTER_UNSUPPORTED_CLASS");
        check(ms.contains("MODEL_IMPORTER_INVALID_CLASS"), "declares MODEL_IMPORTER_INVALID_CLASS");
        check(ms.contains("MODEL_IMPORTER_INVALID_ID"), "declares MODEL_IMPORTER_INVALID_ID");
        check(ms.contains("MODEL_IMPORTER_INVALID_MINOR_MINOR_OR_PATCH_VERSION"), "declares MODEL_IMPORTER_INVALID_MINOR_MINOR_OR_PATCH_VERSION");
        check(ms.contains("MODEL_IMPORTER_INVALID_VERSION"), "declares MODEL_IMPORTER_INVALID_VERSION");
        check(ms.contains("MODEL_INVALID_MESSAGE_TYPE"), "declares MODEL_INVALID_MESSAGE_TYPE");
        check(ms.contains("MODEL_NESTED_MODEL_ERROR"), "declares MODEL_NESTED_MODEL_ERROR");
        check(ms.contains("MODEL_PARAMETER_NOTUNIQUE"), "declares MODEL_PARAMETER_NOTUNIQUE");
        check(ms.contains("MODEL_PARAMETER_NOTUNIQUE_WRAPPER"), "declares MODEL_PARAMETER_NOTUNIQUE_WRAPPER");
        check(ms.contains("MODEL_PARENT_TYPE_ALREADY_SET"), "declares MODEL_PARENT_TYPE_ALREADY_SET");
        check(ms.contains("MODEL_PART_NOT_UNIQUE"), "declares MODEL_PART_NOT_UNIQUE");
        check(ms.contains("MODEL_SAXPARSER_EXCEPTION"), "declares MODEL_SAXPARSER_EXCEPTION");
        check(ms.contains("MODEL_SCHEMA_CIRCULARITY"), "declares MODEL_SCHEMA_CIRCULARITY");
        check(ms.contains("MODEL_SCHEMA_ELEMENT_NOT_FOUND"), "declares MODEL_SCHEMA_ELEMENT_NOT_FOUND");
        check(ms.contains("MODEL_SCHEMA_INVALID_LITERAL_IN_ENUMERATION_ANONYMOUS"), "declares MODEL_SCHEMA_INVALID_LITERAL_IN_ENUMERATION_ANONYMOUS");
        check(ms.contains("MODEL_SCHEMA_INVALID_SIMPLE_TYPE_INVALID_ITEM_TYPE"), "declares MODEL_SCHEMA_INVALID_SIMPLE_TYPE_INVALID_ITEM_TYPE");
        check(ms.contains("MODEL_SCHEMA_INVALID_SIMPLE_TYPE_NO_ITEM_LITERAL_TYPE"), "declares MODEL_SCHEMA_INVALID_SIMPLE_TYPE_NO_ITEM_LITERAL_TYPE");
        check(ms.contains("MODEL_SCHEMA_INVALID_WILDCARD_ALL_COMPOSITOR"), "declares MODEL_SCHEMA_INVALID_WILDCARD_ALL_COMPOSITOR");
        check(ms.contains("MODEL_SCHEMA_JAXB_EXCEPTION_MESSAGE"), "declares MODEL_SCHEMA_JAXB_EXCEPTION_MESSAGE");
        check(ms.contains("MODEL_SCHEMA_LIST_NOT_SUPPORTED"), "declares MODEL_SCHEMA_LIST_NOT_SUPPORTED");
        check(ms.contains("MODEL_SCHEMA_NOT_IMPLEMENTED"), "declares MODEL_SCHEMA_NOT_IMPLEMENTED");
        check(ms.contains("MODEL_SCHEMA_SIMPLE_TYPE_WITH_FACETS"), "declares MODEL_SCHEMA_SIMPLE_TYPE_WITH_FACETS");
        check(ms.contains("MODEL_SCHEMA_UNION_NOT_SUPPORTED"), "declares MODEL_SCHEMA_UNION_NOT_SUPPORTED");
        check(ms.contains("MODEL_SCHEMA_UNSUPPORTED_TYPE"), "declares MODEL_SCHEMA_UNSUPPORTED_TYPE");
        check(ms.contains("MODEL_UNIQUENESS"), "declares MODEL_UNIQUENESS");
        check(ms.contains("MODEL_UNIQUENESS_JAVASTRUCTURETYPE"), "declares MODEL_UNIQUENESS_JAVASTRUCTURETYPE");
        check(ms.contains("_002F_002F_REPLACEMENT"), "declares _002F_002F_REPLACEMENT");
        check(ms.contains("localizableCONSOLE_ERROR_REPORTER_LINE_X_OF_Y"), "declares localizableCONSOLE_ERROR_REPORTER_LINE_X_OF_Y");
        check(ms.contains("localizableCONSOLE_ERROR_REPORTER_UNKNOWN_LOCATION"), "declares localizableCONSOLE_ERROR_REPORTER_UNKNOWN_LOCATION");
        check(ms.contains("localizableMODEL_ARRAYWRAPPER_MEMBER_ALREADY_SET"), "declares localizableMODEL_ARRAYWRAPPER_MEMBER_ALREADY_SET");
        check(ms.contains("localizableMODEL_ARRAYWRAPPER_NO_CONTENT_MEMBER"), "declares localizableMODEL_ARRAYWRAPPER_NO_CONTENT_MEMBER");
        check(ms.contains("localizableMODEL_ARRAYWRAPPER_NO_PARENT"), "declares localizableMODEL_ARRAYWRAPPER_NO_PARENT");
        check(ms.contains("localizableMODEL_ARRAYWRAPPER_NO_SUBTYPES"), "declares localizableMODEL_ARRAYWRAPPER_NO_SUBTYPES");
        check(ms.contains("localizableMODEL_ARRAYWRAPPER_ONLY_ONE_MEMBER"), "declares localizableMODEL_ARRAYWRAPPER_ONLY_ONE_MEMBER");
        check(ms.contains("localizableMODEL_COMPLEX_TYPE_SIMPLE_CONTENT_RESERVED_NAME"), "declares localizableMODEL_COMPLEX_TYPE_SIMPLE_CONTENT_RESERVED_NAME");
        check(ms.contains("localizableMODEL_EXCEPTION_NOTUNIQUE"), "declares localizableMODEL_EXCEPTION_NOTUNIQUE");
        check(ms.contains("localizableMODEL_EXPORTER_UNSUPPORTED_CLASS"), "declares localizableMODEL_EXPORTER_UNSUPPORTED_CLASS");
        check(ms.contains("localizableMODEL_IMPORTER_INVALID_CLASS"), "declares localizableMODEL_IMPORTER_INVALID_CLASS");
        check(ms.contains("localizableMODEL_IMPORTER_INVALID_ID"), "declares localizableMODEL_IMPORTER_INVALID_ID");
        check(ms.contains("localizableMODEL_IMPORTER_INVALID_MINOR_MINOR_OR_PATCH_VERSION"), "declares localizableMODEL_IMPORTER_INVALID_MINOR_MINOR_OR_PATCH_VERSION");
        check(ms.contains("localizableMODEL_IMPORTER_INVALID_VERSION"), "declares localizableMODEL_IMPORTER_INVALID_VERSION");
        check(ms.contains("localizableMODEL_INVALID_MESSAGE_TYPE"), "declares localizableMODEL_INVALID_MESSAGE_TYPE");
        check(ms.contains("localizableMODEL_NESTED_MODEL_ERROR"), "declares localizableMODEL_NESTED_MODEL_ERROR");
        check(ms.contains("localizableMODEL_PARAMETER_NOTUNIQUE"), "declares localizableMODEL_PARAMETER_NOTUNIQUE");
        check(ms.contains("localizableMODEL_PARAMETER_NOTUNIQUE_WRAPPER"), "declares localizableMODEL_PARAMETER_NOTUNIQUE_WRAPPER");
        check(ms.contains("localizableMODEL_PARENT_TYPE_ALREADY_SET"), "declares localizableMODEL_PARENT_TYPE_ALREADY_SET");
        check(ms.contains("localizableMODEL_PART_NOT_UNIQUE"), "declares localizableMODEL_PART_NOT_UNIQUE");
        check(ms.contains("localizableMODEL_SAXPARSER_EXCEPTION"), "declares localizableMODEL_SAXPARSER_EXCEPTION");
        check(ms.contains("localizableMODEL_SCHEMA_CIRCULARITY"), "declares localizableMODEL_SCHEMA_CIRCULARITY");
        check(ms.contains("localizableMODEL_SCHEMA_ELEMENT_NOT_FOUND"), "declares localizableMODEL_SCHEMA_ELEMENT_NOT_FOUND");
        check(ms.contains("localizableMODEL_SCHEMA_INVALID_LITERAL_IN_ENUMERATION_ANONYMOUS"), "declares localizableMODEL_SCHEMA_INVALID_LITERAL_IN_ENUMERATION_ANONYMOUS");
        check(ms.contains("localizableMODEL_SCHEMA_INVALID_SIMPLE_TYPE_INVALID_ITEM_TYPE"), "declares localizableMODEL_SCHEMA_INVALID_SIMPLE_TYPE_INVALID_ITEM_TYPE");
        check(ms.contains("localizableMODEL_SCHEMA_INVALID_SIMPLE_TYPE_NO_ITEM_LITERAL_TYPE"), "declares localizableMODEL_SCHEMA_INVALID_SIMPLE_TYPE_NO_ITEM_LITERAL_TYPE");
        check(ms.contains("localizableMODEL_SCHEMA_INVALID_WILDCARD_ALL_COMPOSITOR"), "declares localizableMODEL_SCHEMA_INVALID_WILDCARD_ALL_COMPOSITOR");
        check(ms.contains("localizableMODEL_SCHEMA_JAXB_EXCEPTION_MESSAGE"), "declares localizableMODEL_SCHEMA_JAXB_EXCEPTION_MESSAGE");
        check(ms.contains("localizableMODEL_SCHEMA_LIST_NOT_SUPPORTED"), "declares localizableMODEL_SCHEMA_LIST_NOT_SUPPORTED");
        check(ms.contains("localizableMODEL_SCHEMA_NOT_IMPLEMENTED"), "declares localizableMODEL_SCHEMA_NOT_IMPLEMENTED");
        check(ms.contains("localizableMODEL_SCHEMA_SIMPLE_TYPE_WITH_FACETS"), "declares localizableMODEL_SCHEMA_SIMPLE_TYPE_WITH_FACETS");
        check(ms.contains("localizableMODEL_SCHEMA_UNION_NOT_SUPPORTED"), "declares localizableMODEL_SCHEMA_UNION_NOT_SUPPORTED");
        check(ms.contains("localizableMODEL_SCHEMA_UNSUPPORTED_TYPE"), "declares localizableMODEL_SCHEMA_UNSUPPORTED_TYPE");
        check(ms.contains("localizableMODEL_UNIQUENESS"), "declares localizableMODEL_UNIQUENESS");
        check(ms.contains("localizableMODEL_UNIQUENESS_JAVASTRUCTURETYPE"), "declares localizableMODEL_UNIQUENESS_JAVASTRUCTURETYPE");
        check(ms.contains("localizable_002F_002F_REPLACEMENT"), "declares localizable_002F_002F_REPLACEMENT");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("localizer"), "declares field localizer");
        check(fs.contains("messageFactory"), "declares field messageFactory");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
