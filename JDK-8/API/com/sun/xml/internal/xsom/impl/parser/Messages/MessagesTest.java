/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.parser.Messages conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.parser.Messages");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.parser.Messages"), "binary name");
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
        check(fs.contains("ERR_DOUBLE_DEFINITION"), "declares field ERR_DOUBLE_DEFINITION");
        check(fs.contains("ERR_DOUBLE_DEFINITION_ORIGINAL"), "declares field ERR_DOUBLE_DEFINITION_ORIGINAL");
        check(fs.contains("ERR_ENTITY_RESOLUTION_FAILURE"), "declares field ERR_ENTITY_RESOLUTION_FAILURE");
        check(fs.contains("ERR_MISSING_SCHEMALOCATION"), "declares field ERR_MISSING_SCHEMALOCATION");
        check(fs.contains("ERR_SIMPLE_CONTENT_EXPECTED"), "declares field ERR_SIMPLE_CONTENT_EXPECTED");
        check(fs.contains("ERR_UNDEFINED_ATTRIBUTE"), "declares field ERR_UNDEFINED_ATTRIBUTE");
        check(fs.contains("ERR_UNDEFINED_ATTRIBUTEGROUP"), "declares field ERR_UNDEFINED_ATTRIBUTEGROUP");
        check(fs.contains("ERR_UNDEFINED_COMPLEXTYPE"), "declares field ERR_UNDEFINED_COMPLEXTYPE");
        check(fs.contains("ERR_UNDEFINED_ELEMENT"), "declares field ERR_UNDEFINED_ELEMENT");
        check(fs.contains("ERR_UNDEFINED_IDENTITY_CONSTRAINT"), "declares field ERR_UNDEFINED_IDENTITY_CONSTRAINT");
        check(fs.contains("ERR_UNDEFINED_MODELGROUP"), "declares field ERR_UNDEFINED_MODELGROUP");
        check(fs.contains("ERR_UNDEFINED_PREFIX"), "declares field ERR_UNDEFINED_PREFIX");
        check(fs.contains("ERR_UNDEFINED_SIMPLETYPE"), "declares field ERR_UNDEFINED_SIMPLETYPE");
        check(fs.contains("ERR_UNDEFINED_TYPE"), "declares field ERR_UNDEFINED_TYPE");
        check(fs.contains("JAXP_SUPPORTED_PROPERTY"), "declares field JAXP_SUPPORTED_PROPERTY");
        check(fs.contains("JAXP_UNSUPPORTED_PROPERTY"), "declares field JAXP_UNSUPPORTED_PROPERTY");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
