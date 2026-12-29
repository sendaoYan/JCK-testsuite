/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.MethodTypes conformance: hierarchy and declared members via reflection.
 * @run main MethodTypesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodTypesTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.MethodTypes");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.MethodTypes"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("isDefaultTab"), "declares isDefaultTab");
        check(ms.contains("resourceKey"), "declares resourceKey");
        check(ms.contains("tabId"), "declares tabId");
        check(ms.contains("value"), "declares value");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSTRACT"), "declares field ABSTRACT");
        check(fs.contains("ALL"), "declares field ALL");
        check(fs.contains("CONCRETE"), "declares field CONCRETE");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("DEPRECATED"), "declares field DEPRECATED");
        check(fs.contains("INSTANCE"), "declares field INSTANCE");
        check(fs.contains("STATIC"), "declares field STATIC");
        check(fs.contains("isDefaultTab"), "declares field isDefaultTab");
        check(fs.contains("resourceKey"), "declares field resourceKey");
        check(fs.contains("tabId"), "declares field tabId");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int", "int", "java.lang.String", "java.lang.String", "boolean"), "declares ctor(java.lang.String,int,int,java.lang.String,java.lang.String,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
