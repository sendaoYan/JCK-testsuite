/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.DeprecatedAPIListBuilder conformance: hierarchy and declared members via reflection.
 * @run main DeprecatedAPIListBuilderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DeprecatedAPIListBuilderTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.DeprecatedAPIListBuilder");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.DeprecatedAPIListBuilder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("buildDeprecatedAPIInfo"), "declares buildDeprecatedAPIInfo");
        check(ms.contains("composeDeprecatedList"), "declares composeDeprecatedList");
        check(ms.contains("getList"), "declares getList");
        check(ms.contains("hasDocumentation"), "declares hasDocumentation");
        check(ms.contains("sortDeprecatedLists"), "declares sortDeprecatedLists");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANNOTATION_TYPE"), "declares field ANNOTATION_TYPE");
        check(fs.contains("ANNOTATION_TYPE_MEMBER"), "declares field ANNOTATION_TYPE_MEMBER");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("CONSTRUCTOR"), "declares field CONSTRUCTOR");
        check(fs.contains("ENUM"), "declares field ENUM");
        check(fs.contains("ENUM_CONSTANT"), "declares field ENUM_CONSTANT");
        check(fs.contains("ERROR"), "declares field ERROR");
        check(fs.contains("EXCEPTION"), "declares field EXCEPTION");
        check(fs.contains("FIELD"), "declares field FIELD");
        check(fs.contains("INTERFACE"), "declares field INTERFACE");
        check(fs.contains("METHOD"), "declares field METHOD");
        check(fs.contains("NUM_TYPES"), "declares field NUM_TYPES");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("deprecatedLists"), "declares field deprecatedLists");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.Configuration"), "declares ctor(com.sun.tools.doclets.internal.toolkit.Configuration)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
