/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeJava conformance: hierarchy and declared members via reflection.
 * @run main NativeJavaTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeJavaTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeJava");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeJava"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("_super"), "declares _super");
        check(ms.contains("arrayType"), "declares arrayType");
        check(ms.contains("asJSONCompatible"), "declares asJSONCompatible");
        check(ms.contains("copyArray"), "declares copyArray");
        check(ms.contains("extend"), "declares extend");
        check(ms.contains("from"), "declares from");
        check(ms.contains("isJavaFunction"), "declares isJavaFunction");
        check(ms.contains("isJavaMethod"), "declares isJavaMethod");
        check(ms.contains("isJavaObject"), "declares isJavaObject");
        check(ms.contains("isScriptFunction"), "declares isScriptFunction");
        check(ms.contains("isScriptObject"), "declares isScriptObject");
        check(ms.contains("isType"), "declares isType");
        check(ms.contains("simpleType"), "declares simpleType");
        check(ms.contains("synchronizedFunc"), "declares synchronizedFunc");
        check(ms.contains("to"), "declares to");
        check(ms.contains("type"), "declares type");
        check(ms.contains("typeName"), "declares typeName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
