/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.JavaSimpleTypeCreator conformance: hierarchy and declared members via reflection.
 * @run main JavaSimpleTypeCreatorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaSimpleTypeCreatorTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.JavaSimpleTypeCreator");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.JavaSimpleTypeCreator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getJavaSimpleType"), "declares getJavaSimpleType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BIG_INTEGER_JAVATYPE"), "declares field BIG_INTEGER_JAVATYPE");
        check(fs.contains("BOOLEAN_JAVATYPE"), "declares field BOOLEAN_JAVATYPE");
        check(fs.contains("BOXED_BOOLEAN_JAVATYPE"), "declares field BOXED_BOOLEAN_JAVATYPE");
        check(fs.contains("BOXED_BYTE_ARRAY_JAVATYPE"), "declares field BOXED_BYTE_ARRAY_JAVATYPE");
        check(fs.contains("BOXED_BYTE_JAVATYPE"), "declares field BOXED_BYTE_JAVATYPE");
        check(fs.contains("BOXED_DOUBLE_JAVATYPE"), "declares field BOXED_DOUBLE_JAVATYPE");
        check(fs.contains("BOXED_FLOAT_JAVATYPE"), "declares field BOXED_FLOAT_JAVATYPE");
        check(fs.contains("BOXED_INTEGER_JAVATYPE"), "declares field BOXED_INTEGER_JAVATYPE");
        check(fs.contains("BOXED_LONG_JAVATYPE"), "declares field BOXED_LONG_JAVATYPE");
        check(fs.contains("BOXED_SHORT_JAVATYPE"), "declares field BOXED_SHORT_JAVATYPE");
        check(fs.contains("BYTE_ARRAY_JAVATYPE"), "declares field BYTE_ARRAY_JAVATYPE");
        check(fs.contains("BYTE_JAVATYPE"), "declares field BYTE_JAVATYPE");
        check(fs.contains("CALENDAR_JAVATYPE"), "declares field CALENDAR_JAVATYPE");
        check(fs.contains("DATA_HANDLER_JAVATYPE"), "declares field DATA_HANDLER_JAVATYPE");
        check(fs.contains("DATE_JAVATYPE"), "declares field DATE_JAVATYPE");
        check(fs.contains("DECIMAL_JAVATYPE"), "declares field DECIMAL_JAVATYPE");
        check(fs.contains("DOUBLE_JAVATYPE"), "declares field DOUBLE_JAVATYPE");
        check(fs.contains("FLOAT_JAVATYPE"), "declares field FLOAT_JAVATYPE");
        check(fs.contains("IMAGE_JAVATYPE"), "declares field IMAGE_JAVATYPE");
        check(fs.contains("INT_JAVATYPE"), "declares field INT_JAVATYPE");
        check(fs.contains("JAVA_TYPES"), "declares field JAVA_TYPES");
        check(fs.contains("LONG_JAVATYPE"), "declares field LONG_JAVATYPE");
        check(fs.contains("MIME_MULTIPART_JAVATYPE"), "declares field MIME_MULTIPART_JAVATYPE");
        check(fs.contains("OBJECT_JAVATYPE"), "declares field OBJECT_JAVATYPE");
        check(fs.contains("QNAME_JAVATYPE"), "declares field QNAME_JAVATYPE");
        check(fs.contains("SHORT_JAVATYPE"), "declares field SHORT_JAVATYPE");
        check(fs.contains("SOAPELEMENT_JAVATYPE"), "declares field SOAPELEMENT_JAVATYPE");
        check(fs.contains("SOURCE_JAVATYPE"), "declares field SOURCE_JAVATYPE");
        check(fs.contains("STRING_ARRAY_JAVATYPE"), "declares field STRING_ARRAY_JAVATYPE");
        check(fs.contains("STRING_JAVATYPE"), "declares field STRING_JAVATYPE");
        check(fs.contains("URI_JAVATYPE"), "declares field URI_JAVATYPE");
        check(fs.contains("VOID_JAVATYPE"), "declares field VOID_JAVATYPE");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
