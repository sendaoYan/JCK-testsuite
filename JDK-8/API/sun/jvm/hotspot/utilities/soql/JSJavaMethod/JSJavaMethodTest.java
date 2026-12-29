/*
 * @test
 * @summary sun.jvm.hotspot.utilities.soql.JSJavaMethod conformance: hierarchy and declared members via reflection.
 * @run main JSJavaMethodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSJavaMethodTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.soql.JSJavaMethod");
        check(c.getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaMethod"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.utilities.soql.JSMetadata"), "superclass sun.jvm.hotspot.utilities.soql.JSMetadata");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addField"), "declares addField");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getFieldID"), "declares getFieldID");
        check(ms.contains("getIds"), "declares getIds");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("getMethodHolder"), "declares getMethodHolder");
        check(ms.contains("has"), "declares has");
        check(ms.contains("put"), "declares put");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FIELD_HOLDER"), "declares field FIELD_HOLDER");
        check(fs.contains("FIELD_IS_ABSTRACT"), "declares field FIELD_IS_ABSTRACT");
        check(fs.contains("FIELD_IS_FINAL"), "declares field FIELD_IS_FINAL");
        check(fs.contains("FIELD_IS_NATIVE"), "declares field FIELD_IS_NATIVE");
        check(fs.contains("FIELD_IS_OBSOLETE"), "declares field FIELD_IS_OBSOLETE");
        check(fs.contains("FIELD_IS_PACKAGE_PRIVATE"), "declares field FIELD_IS_PACKAGE_PRIVATE");
        check(fs.contains("FIELD_IS_PRIVATE"), "declares field FIELD_IS_PRIVATE");
        check(fs.contains("FIELD_IS_PROTECTED"), "declares field FIELD_IS_PROTECTED");
        check(fs.contains("FIELD_IS_PUBLIC"), "declares field FIELD_IS_PUBLIC");
        check(fs.contains("FIELD_IS_STATIC"), "declares field FIELD_IS_STATIC");
        check(fs.contains("FIELD_IS_STRICT"), "declares field FIELD_IS_STRICT");
        check(fs.contains("FIELD_IS_SYNCHRONIZED"), "declares field FIELD_IS_SYNCHRONIZED");
        check(fs.contains("FIELD_IS_SYNTHETIC"), "declares field FIELD_IS_SYNTHETIC");
        check(fs.contains("FIELD_NAME"), "declares field FIELD_NAME");
        check(fs.contains("FIELD_SIGNATURE"), "declares field FIELD_SIGNATURE");
        check(fs.contains("FIELD_UNDEFINED"), "declares field FIELD_UNDEFINED");
        check(fs.contains("fields"), "declares field fields");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Method", "sun.jvm.hotspot.utilities.soql.JSJavaFactory"), "declares ctor(sun.jvm.hotspot.oops.Method,sun.jvm.hotspot.utilities.soql.JSJavaFactory)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
