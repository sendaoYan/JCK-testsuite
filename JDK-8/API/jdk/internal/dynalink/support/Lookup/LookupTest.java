/*
 * @test
 * @summary jdk.internal.dynalink.support.Lookup conformance: hierarchy and declared members via reflection.
 * @run main LookupTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LookupTest {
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
        Class<?> c = load("jdk.internal.dynalink.support.Lookup");
        check(c.getName().equals("jdk.internal.dynalink.support.Lookup"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("findGetter"), "declares findGetter");
        check(ms.contains("findOwnSpecial"), "declares findOwnSpecial");
        check(ms.contains("findOwnStatic"), "declares findOwnStatic");
        check(ms.contains("findSpecial"), "declares findSpecial");
        check(ms.contains("findStatic"), "declares findStatic");
        check(ms.contains("findVirtual"), "declares findVirtual");
        check(ms.contains("methodDescription"), "declares methodDescription");
        check(ms.contains("unreflect"), "declares unreflect");
        check(ms.contains("unreflectConstructor"), "declares unreflectConstructor");
        check(ms.contains("unreflectGetter"), "declares unreflectGetter");
        check(ms.contains("unreflectSetter"), "declares unreflectSetter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PUBLIC"), "declares field PUBLIC");
        check(fs.contains("lookup"), "declares field lookup");
        check(hasCtor(c, "java.lang.invoke.MethodHandles$Lookup"), "declares ctor(java.lang.invoke.MethodHandles$Lookup)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
