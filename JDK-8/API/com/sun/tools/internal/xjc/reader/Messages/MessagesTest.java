/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.Messages conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.Messages");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.Messages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("format"), "declares format");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DUPLICATE_ELEMENT"), "declares field DUPLICATE_ELEMENT");
        check(fs.contains("DUPLICATE_PROPERTY"), "declares field DUPLICATE_PROPERTY");
        check(fs.contains("ERR_CLASS_NOT_FOUND"), "declares field ERR_CLASS_NOT_FOUND");
        check(fs.contains("ERR_ILLEGAL_CUSTOMIZATION_TAGNAME"), "declares field ERR_ILLEGAL_CUSTOMIZATION_TAGNAME");
        check(fs.contains("ERR_PLUGIN_NOT_ENABLED"), "declares field ERR_PLUGIN_NOT_ENABLED");
        check(fs.contains("ERR_RELEVANT_LOCATION"), "declares field ERR_RELEVANT_LOCATION");
        check(fs.contains("ERR_SUPPORTED_EXTENSION_IGNORED"), "declares field ERR_SUPPORTED_EXTENSION_IGNORED");
        check(fs.contains("ERR_UNDECLARED_PREFIX"), "declares field ERR_UNDECLARED_PREFIX");
        check(fs.contains("ERR_UNEXPECTED_EXTENSION_BINDING_PREFIXES"), "declares field ERR_UNEXPECTED_EXTENSION_BINDING_PREFIXES");
        check(fs.contains("ERR_UNSUPPORTED_EXTENSION"), "declares field ERR_UNSUPPORTED_EXTENSION");
        check(fs.contains("ERR_VENDOR_EXTENSION_DISALLOWED_IN_STRICT_MODE"), "declares field ERR_VENDOR_EXTENSION_DISALLOWED_IN_STRICT_MODE");
        check(fs.contains("PROPERTY_CLASS_IS_RESERVED"), "declares field PROPERTY_CLASS_IS_RESERVED");
        check(fs.contains("rb"), "declares field rb");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
