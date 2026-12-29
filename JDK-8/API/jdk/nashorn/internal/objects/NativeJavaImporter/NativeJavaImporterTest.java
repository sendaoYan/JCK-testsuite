/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeJavaImporter conformance: hierarchy and declared members via reflection.
 * @run main NativeJavaImporterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeJavaImporterTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeJavaImporter");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeJavaImporter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("__noSuchMethod__"), "declares __noSuchMethod__");
        check(ms.contains("__noSuchProperty__"), "declares __noSuchProperty__");
        check(ms.contains("constructor"), "declares constructor");
        check(ms.contains("createAndSetProperty"), "declares createAndSetProperty");
        check(ms.contains("createProperty"), "declares createProperty");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("invokeNoSuchProperty"), "declares invokeNoSuchProperty");
        check(ms.contains("noSuchMethod"), "declares noSuchMethod");
        check(ms.contains("noSuchProperty"), "declares noSuchProperty");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("args"), "declares field args");
        check(hasCtor(c, "[Ljava.lang.Object;"), "declares ctor([Ljava.lang.Object;)");
        check(hasCtor(c, "[Ljava.lang.Object;", "jdk.nashorn.internal.objects.Global"), "declares ctor([Ljava.lang.Object;,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "[Ljava.lang.Object;", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.PropertyMap"), "declares ctor([Ljava.lang.Object;,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.PropertyMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
