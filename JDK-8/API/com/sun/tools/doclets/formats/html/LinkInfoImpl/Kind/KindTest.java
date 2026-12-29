/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.LinkInfoImpl.Kind conformance: hierarchy and declared members via reflection.
 * @run main KindTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class KindTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.LinkInfoImpl$Kind");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.LinkInfoImpl$Kind"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALL_CLASSES_FRAME"), "declares field ALL_CLASSES_FRAME");
        check(fs.contains("ANNOTATION"), "declares field ANNOTATION");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("CLASS_HEADER"), "declares field CLASS_HEADER");
        check(fs.contains("CLASS_SIGNATURE"), "declares field CLASS_SIGNATURE");
        check(fs.contains("CLASS_SIGNATURE_PARENT_NAME"), "declares field CLASS_SIGNATURE_PARENT_NAME");
        check(fs.contains("CLASS_TREE_PARENT"), "declares field CLASS_TREE_PARENT");
        check(fs.contains("CLASS_USE"), "declares field CLASS_USE");
        check(fs.contains("CLASS_USE_HEADER"), "declares field CLASS_USE_HEADER");
        check(fs.contains("CONSTANT_SUMMARY"), "declares field CONSTANT_SUMMARY");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("EXECUTABLE_MEMBER_PARAM"), "declares field EXECUTABLE_MEMBER_PARAM");
        check(fs.contains("FIELD_DOC_COPY"), "declares field FIELD_DOC_COPY");
        check(fs.contains("IMPLEMENTED_CLASSES"), "declares field IMPLEMENTED_CLASSES");
        check(fs.contains("IMPLEMENTED_INTERFACES"), "declares field IMPLEMENTED_INTERFACES");
        check(fs.contains("INDEX"), "declares field INDEX");
        check(fs.contains("MEMBER"), "declares field MEMBER");
        check(fs.contains("MEMBER_TYPE_PARAMS"), "declares field MEMBER_TYPE_PARAMS");
        check(fs.contains("METHOD_DOC_COPY"), "declares field METHOD_DOC_COPY");
        check(fs.contains("METHOD_OVERRIDES"), "declares field METHOD_OVERRIDES");
        check(fs.contains("METHOD_SPECIFIED_BY"), "declares field METHOD_SPECIFIED_BY");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("PACKAGE_FRAME"), "declares field PACKAGE_FRAME");
        check(fs.contains("PROPERTY_DOC_COPY"), "declares field PROPERTY_DOC_COPY");
        check(fs.contains("RETURN_TYPE"), "declares field RETURN_TYPE");
        check(fs.contains("SEE_TAG"), "declares field SEE_TAG");
        check(fs.contains("SERIALIZED_FORM"), "declares field SERIALIZED_FORM");
        check(fs.contains("SERIAL_MEMBER"), "declares field SERIAL_MEMBER");
        check(fs.contains("SUBCLASSES"), "declares field SUBCLASSES");
        check(fs.contains("SUBINTERFACES"), "declares field SUBINTERFACES");
        check(fs.contains("SUMMARY_RETURN_TYPE"), "declares field SUMMARY_RETURN_TYPE");
        check(fs.contains("SUPER_INTERFACES"), "declares field SUPER_INTERFACES");
        check(fs.contains("TREE"), "declares field TREE");
        check(fs.contains("VALUE_TAG"), "declares field VALUE_TAG");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
