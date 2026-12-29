/*
 * @test
 * @summary jdk.internal.dynalink.beans.BeansLinker conformance: hierarchy and declared members via reflection.
 * @run main BeansLinkerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BeansLinkerTest {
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
        Class<?> c = load("jdk.internal.dynalink.beans.BeansLinker");
        check(c.getName().equals("jdk.internal.dynalink.beans.BeansLinker"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.internal.dynalink.linker.GuardingDynamicLinker"), "implements jdk.internal.dynalink.linker.GuardingDynamicLinker");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getConstructorMethod"), "declares getConstructorMethod");
        check(ms.contains("getGuardedInvocation"), "declares getGuardedInvocation");
        check(ms.contains("getInstanceMethodNames"), "declares getInstanceMethodNames");
        check(ms.contains("getLinkerForClass"), "declares getLinkerForClass");
        check(ms.contains("getReadableInstancePropertyNames"), "declares getReadableInstancePropertyNames");
        check(ms.contains("getReadableStaticPropertyNames"), "declares getReadableStaticPropertyNames");
        check(ms.contains("getStaticMethodNames"), "declares getStaticMethodNames");
        check(ms.contains("getWritableInstancePropertyNames"), "declares getWritableInstancePropertyNames");
        check(ms.contains("getWritableStaticPropertyNames"), "declares getWritableStaticPropertyNames");
        check(ms.contains("isDynamicConstructor"), "declares isDynamicConstructor");
        check(ms.contains("isDynamicMethod"), "declares isDynamicMethod");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("linkers"), "declares field linkers");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
