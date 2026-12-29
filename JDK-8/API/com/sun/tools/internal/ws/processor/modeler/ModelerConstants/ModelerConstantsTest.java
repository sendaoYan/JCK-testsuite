/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.ModelerConstants conformance: hierarchy and declared members via reflection.
 * @run main ModelerConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModelerConstantsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.ModelerConstants");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.ModelerConstants"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARRAY_LIST_CLASSNAME"), "declares field ARRAY_LIST_CLASSNAME");
        check(fs.contains("ARRAY_STR"), "declares field ARRAY_STR");
        check(fs.contains("BIGDECIMAL_CLASSNAME"), "declares field BIGDECIMAL_CLASSNAME");
        check(fs.contains("BIGINTEGER_CLASSNAME"), "declares field BIGINTEGER_CLASSNAME");
        check(fs.contains("BOOLEAN_CLASSNAME"), "declares field BOOLEAN_CLASSNAME");
        check(fs.contains("BOXED_BOOLEAN_CLASSNAME"), "declares field BOXED_BOOLEAN_CLASSNAME");
        check(fs.contains("BOXED_BYTE_ARRAY_CLASSNAME"), "declares field BOXED_BYTE_ARRAY_CLASSNAME");
        check(fs.contains("BOXED_BYTE_CLASSNAME"), "declares field BOXED_BYTE_CLASSNAME");
        check(fs.contains("BOXED_CHAR_CLASSNAME"), "declares field BOXED_CHAR_CLASSNAME");
        check(fs.contains("BOXED_DOUBLE_CLASSNAME"), "declares field BOXED_DOUBLE_CLASSNAME");
        check(fs.contains("BOXED_FLOAT_CLASSNAME"), "declares field BOXED_FLOAT_CLASSNAME");
        check(fs.contains("BOXED_INTEGER_CLASSNAME"), "declares field BOXED_INTEGER_CLASSNAME");
        check(fs.contains("BOXED_LONG_CLASSNAME"), "declares field BOXED_LONG_CLASSNAME");
        check(fs.contains("BOXED_SHORT_CLASSNAME"), "declares field BOXED_SHORT_CLASSNAME");
        check(fs.contains("BYTE_ARRAY_CLASSNAME"), "declares field BYTE_ARRAY_CLASSNAME");
        check(fs.contains("BYTE_CLASSNAME"), "declares field BYTE_CLASSNAME");
        check(fs.contains("CALENDAR_CLASSNAME"), "declares field CALENDAR_CLASSNAME");
        check(fs.contains("CHAR_CLASSNAME"), "declares field CHAR_CLASSNAME");
        check(fs.contains("CLASS_CLASSNAME"), "declares field CLASS_CLASSNAME");
        check(fs.contains("COLLECTION_CLASSNAME"), "declares field COLLECTION_CLASSNAME");
        check(fs.contains("DATA_HANDLER_CLASSNAME"), "declares field DATA_HANDLER_CLASSNAME");
        check(fs.contains("DATE_CLASSNAME"), "declares field DATE_CLASSNAME");
        check(fs.contains("DOUBLE_CLASSNAME"), "declares field DOUBLE_CLASSNAME");
        check(fs.contains("FALSE_STR"), "declares field FALSE_STR");
        check(fs.contains("FLOAT_CLASSNAME"), "declares field FLOAT_CLASSNAME");
        check(fs.contains("HASHTABLE_CLASSNAME"), "declares field HASHTABLE_CLASSNAME");
        check(fs.contains("HASH_MAP_CLASSNAME"), "declares field HASH_MAP_CLASSNAME");
        check(fs.contains("HASH_SET_CLASSNAME"), "declares field HASH_SET_CLASSNAME");
        check(fs.contains("IMAGE_CLASSNAME"), "declares field IMAGE_CLASSNAME");
        check(fs.contains("INT_CLASSNAME"), "declares field INT_CLASSNAME");
        check(fs.contains("IOEXCEPTION_CLASSNAME"), "declares field IOEXCEPTION_CLASSNAME");
        check(fs.contains("JAX_WS_MAP_ENTRY_CLASSNAME"), "declares field JAX_WS_MAP_ENTRY_CLASSNAME");
        check(fs.contains("LINKED_LIST_CLASSNAME"), "declares field LINKED_LIST_CLASSNAME");
        check(fs.contains("LIST_CLASSNAME"), "declares field LIST_CLASSNAME");
        check(fs.contains("LONG_CLASSNAME"), "declares field LONG_CLASSNAME");
        check(fs.contains("MAP_CLASSNAME"), "declares field MAP_CLASSNAME");
        check(fs.contains("MIME_MULTIPART_CLASSNAME"), "declares field MIME_MULTIPART_CLASSNAME");
        check(fs.contains("NULL_STR"), "declares field NULL_STR");
        check(fs.contains("OBJECT_CLASSNAME"), "declares field OBJECT_CLASSNAME");
        check(fs.contains("PROPERTIES_CLASSNAME"), "declares field PROPERTIES_CLASSNAME");
        check(fs.contains("QNAME_CLASSNAME"), "declares field QNAME_CLASSNAME");
        check(fs.contains("SET_CLASSNAME"), "declares field SET_CLASSNAME");
        check(fs.contains("SHORT_CLASSNAME"), "declares field SHORT_CLASSNAME");
        check(fs.contains("SOAPELEMENT_CLASSNAME"), "declares field SOAPELEMENT_CLASSNAME");
        check(fs.contains("SOURCE_CLASSNAME"), "declares field SOURCE_CLASSNAME");
        check(fs.contains("STACK_CLASSNAME"), "declares field STACK_CLASSNAME");
        check(fs.contains("STRING_ARRAY_CLASSNAME"), "declares field STRING_ARRAY_CLASSNAME");
        check(fs.contains("STRING_CLASSNAME"), "declares field STRING_CLASSNAME");
        check(fs.contains("TREE_MAP_CLASSNAME"), "declares field TREE_MAP_CLASSNAME");
        check(fs.contains("TREE_SET_CLASSNAME"), "declares field TREE_SET_CLASSNAME");
        check(fs.contains("URI_CLASSNAME"), "declares field URI_CLASSNAME");
        check(fs.contains("VECTOR_CLASSNAME"), "declares field VECTOR_CLASSNAME");
        check(fs.contains("VOID_CLASSNAME"), "declares field VOID_CLASSNAME");
        check(fs.contains("ZERO_STR"), "declares field ZERO_STR");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
