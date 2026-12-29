/*
 * @test
 * @summary jdk.nashorn.internal.runtime.linker.BoundCallable conformance: hierarchy and declared members via reflection.
 * @run main BoundCallableTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BoundCallableTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.linker.BoundCallable");
        check(c.getName().equals("jdk.nashorn.internal.runtime.linker.BoundCallable"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bind"), "declares bind");
        check(ms.contains("concatenateBoundArgs"), "declares concatenateBoundArgs");
        check(ms.contains("getBoundArgs"), "declares getBoundArgs");
        check(ms.contains("getBoundThis"), "declares getBoundThis");
        check(ms.contains("getCallable"), "declares getCallable");
        check(ms.contains("isEmptyArray"), "declares isEmptyArray");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("boundArgs"), "declares field boundArgs");
        check(fs.contains("boundThis"), "declares field boundThis");
        check(fs.contains("callable"), "declares field callable");
        check(hasCtor(c, "java.lang.Object", "java.lang.Object", "[Ljava.lang.Object;"), "declares ctor(java.lang.Object,java.lang.Object,[Ljava.lang.Object;)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.linker.BoundCallable", "[Ljava.lang.Object;"), "declares ctor(jdk.nashorn.internal.runtime.linker.BoundCallable,[Ljava.lang.Object;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
