/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.Messages conformance: hierarchy and declared members via reflection.
 * @run main MessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MessagesTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.Messages");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.Messages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("format"), "declares format");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ERR_CANNOT_BE_TYPE_SAFE_ENUM"), "declares field ERR_CANNOT_BE_TYPE_SAFE_ENUM");
        check(fs.contains("ERR_CANNOT_BE_TYPE_SAFE_ENUM_LOCATION"), "declares field ERR_CANNOT_BE_TYPE_SAFE_ENUM_LOCATION");
        check(fs.contains("ERR_CANNOT_GENERATE_ENUM_NAME"), "declares field ERR_CANNOT_GENERATE_ENUM_NAME");
        check(fs.contains("ERR_CLASS_NAME_IS_REQUIRED"), "declares field ERR_CLASS_NAME_IS_REQUIRED");
        check(fs.contains("ERR_CONFLICT_BETWEEN_USERTYPE_AND_ACTUALTYPE_ATTUSE"), "declares field ERR_CONFLICT_BETWEEN_USERTYPE_AND_ACTUALTYPE_ATTUSE");
        check(fs.contains("ERR_CONFLICT_BETWEEN_USERTYPE_AND_ACTUALTYPE_ATTUSE_SOURCE"), "declares field ERR_CONFLICT_BETWEEN_USERTYPE_AND_ACTUALTYPE_ATTUSE_SOURCE");
        check(fs.contains("ERR_DATATYPE_ERROR"), "declares field ERR_DATATYPE_ERROR");
        check(fs.contains("ERR_ENUM_MEMBER_NAME_COLLISION"), "declares field ERR_ENUM_MEMBER_NAME_COLLISION");
        check(fs.contains("ERR_ENUM_MEMBER_NAME_COLLISION_RELATED"), "declares field ERR_ENUM_MEMBER_NAME_COLLISION_RELATED");
        check(fs.contains("ERR_ILLEGAL_EXPECTED_MIME_TYPE"), "declares field ERR_ILLEGAL_EXPECTED_MIME_TYPE");
        check(fs.contains("ERR_INCORRECT_CLASS_NAME"), "declares field ERR_INCORRECT_CLASS_NAME");
        check(fs.contains("ERR_INCORRECT_DEFAULT_VALUE"), "declares field ERR_INCORRECT_DEFAULT_VALUE");
        check(fs.contains("ERR_INCORRECT_FIXED_VALUE"), "declares field ERR_INCORRECT_FIXED_VALUE");
        check(fs.contains("ERR_INCORRECT_PACKAGE_NAME"), "declares field ERR_INCORRECT_PACKAGE_NAME");
        check(fs.contains("ERR_MULTIPLE_GLOBAL_BINDINGS"), "declares field ERR_MULTIPLE_GLOBAL_BINDINGS");
        check(fs.contains("ERR_MULTIPLE_GLOBAL_BINDINGS_OTHER"), "declares field ERR_MULTIPLE_GLOBAL_BINDINGS_OTHER");
        check(fs.contains("ERR_MULTIPLE_SCHEMA_BINDINGS"), "declares field ERR_MULTIPLE_SCHEMA_BINDINGS");
        check(fs.contains("ERR_MULTIPLE_SCHEMA_BINDINGS_LOCATION"), "declares field ERR_MULTIPLE_SCHEMA_BINDINGS_LOCATION");
        check(fs.contains("ERR_NO_ENUM_FACET"), "declares field ERR_NO_ENUM_FACET");
        check(fs.contains("ERR_NO_ENUM_NAME_AVAILABLE"), "declares field ERR_NO_ENUM_NAME_AVAILABLE");
        check(fs.contains("ERR_REFERENCE_TO_NONEXPORTED_CLASS"), "declares field ERR_REFERENCE_TO_NONEXPORTED_CLASS");
        check(fs.contains("ERR_REFERENCE_TO_NONEXPORTED_CLASS_MAP_FALSE"), "declares field ERR_REFERENCE_TO_NONEXPORTED_CLASS_MAP_FALSE");
        check(fs.contains("ERR_REFERENCE_TO_NONEXPORTED_CLASS_REFERER"), "declares field ERR_REFERENCE_TO_NONEXPORTED_CLASS_REFERER");
        check(fs.contains("ERR_RESERVED_CLASS_NAME"), "declares field ERR_RESERVED_CLASS_NAME");
        check(fs.contains("ERR_UNABLE_TO_GENERATE_NAME_FROM_MODELGROUP"), "declares field ERR_UNABLE_TO_GENERATE_NAME_FROM_MODELGROUP");
        check(fs.contains("ERR_UNACKNOWLEDGED_CUSTOMIZATION"), "declares field ERR_UNACKNOWLEDGED_CUSTOMIZATION");
        check(fs.contains("ERR_UNACKNOWLEDGED_CUSTOMIZATION_LOCATION"), "declares field ERR_UNACKNOWLEDGED_CUSTOMIZATION_LOCATION");
        check(fs.contains("ERR_UNNESTED_JAVATYPE_CUSTOMIZATION_ON_SIMPLETYPE"), "declares field ERR_UNNESTED_JAVATYPE_CUSTOMIZATION_ON_SIMPLETYPE");
        check(fs.contains("JAVADOC_HEADING"), "declares field JAVADOC_HEADING");
        check(fs.contains("JAVADOC_LINE_UNKNOWN"), "declares field JAVADOC_LINE_UNKNOWN");
        check(fs.contains("JAVADOC_NIL_PROPERTY"), "declares field JAVADOC_NIL_PROPERTY");
        check(fs.contains("JAVADOC_VALUEOBJECT_PROPERTY"), "declares field JAVADOC_VALUEOBJECT_PROPERTY");
        check(fs.contains("MSG_COLLISION_INFO"), "declares field MSG_COLLISION_INFO");
        check(fs.contains("MSG_FALLBACK_JAVADOC"), "declares field MSG_FALLBACK_JAVADOC");
        check(fs.contains("MSG_LINE_X_OF_Y"), "declares field MSG_LINE_X_OF_Y");
        check(fs.contains("MSG_UNKNOWN_FILE"), "declares field MSG_UNKNOWN_FILE");
        check(fs.contains("WARN_DEFAULT_VALUE_PRIMITIVE_TYPE"), "declares field WARN_DEFAULT_VALUE_PRIMITIVE_TYPE");
        check(fs.contains("WARN_ENUM_MEMBER_SIZE_CAP"), "declares field WARN_ENUM_MEMBER_SIZE_CAP");
        check(fs.contains("WARN_NO_GLOBAL_ELEMENT"), "declares field WARN_NO_GLOBAL_ELEMENT");
        check(fs.contains("WARN_UNUSED_EXPECTED_CONTENT_TYPES"), "declares field WARN_UNUSED_EXPECTED_CONTENT_TYPES");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
