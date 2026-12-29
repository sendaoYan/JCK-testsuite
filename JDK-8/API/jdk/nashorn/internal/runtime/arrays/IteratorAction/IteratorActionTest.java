/*
 * @test
 * @summary jdk.nashorn.internal.runtime.arrays.IteratorAction conformance: hierarchy and declared members via reflection.
 * @run main IteratorActionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IteratorActionTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.arrays.IteratorAction");
        check(c.getName().equals("jdk.nashorn.internal.runtime.arrays.IteratorAction"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("applyLoopBegin"), "declares applyLoopBegin");
        check(ms.contains("forEach"), "declares forEach");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("callbackfn"), "declares field callbackfn");
        check(fs.contains("index"), "declares field index");
        check(fs.contains("iter"), "declares field iter");
        check(fs.contains("result"), "declares field result");
        check(fs.contains("self"), "declares field self");
        check(fs.contains("thisArg"), "declares field thisArg");
        check(hasCtor(c, "java.lang.Object", "java.lang.Object", "java.lang.Object", "java.lang.Object"), "declares ctor(java.lang.Object,java.lang.Object,java.lang.Object,java.lang.Object)");
        check(hasCtor(c, "java.lang.Object", "java.lang.Object", "java.lang.Object", "java.lang.Object", "jdk.nashorn.internal.runtime.arrays.ArrayLikeIterator"), "declares ctor(java.lang.Object,java.lang.Object,java.lang.Object,java.lang.Object,jdk.nashorn.internal.runtime.arrays.ArrayLikeIterator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
