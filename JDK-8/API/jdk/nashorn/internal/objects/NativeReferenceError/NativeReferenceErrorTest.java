/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeReferenceError conformance: hierarchy and declared members via reflection.
 * @run main NativeReferenceErrorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeReferenceErrorTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeReferenceError");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeReferenceError"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("G$instMessage"), "declares G$instMessage");
        check(ms.contains("G$nashornException"), "declares G$nashornException");
        check(ms.contains("S$instMessage"), "declares S$instMessage");
        check(ms.contains("S$nashornException"), "declares S$nashornException");
        check(ms.contains("constructor"), "declares constructor");
        check(ms.contains("getClassName"), "declares getClassName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("instMessage"), "declares field instMessage");
        check(fs.contains("nashornException"), "declares field nashornException");
        check(hasCtor(c, "java.lang.Object"), "declares ctor(java.lang.Object)");
        check(hasCtor(c, "java.lang.Object", "jdk.nashorn.internal.objects.Global"), "declares ctor(java.lang.Object,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "java.lang.Object", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.PropertyMap"), "declares ctor(java.lang.Object,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.PropertyMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
