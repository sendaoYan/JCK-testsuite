/*
 * @test
 * @summary jdk.nashorn.internal.runtime.linker.NashornBeansLinker conformance: hierarchy and declared members via reflection.
 * @run main NashornBeansLinkerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NashornBeansLinkerTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.linker.NashornBeansLinker");
        check(c.getName().equals("jdk.nashorn.internal.runtime.linker.NashornBeansLinker"), "binary name");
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
        check(ms.contains("consStringFilter"), "declares consStringFilter");
        check(ms.contains("createHiddenObjectFilter"), "declares createHiddenObjectFilter");
        check(ms.contains("exportArgument"), "declares exportArgument");
        check(ms.contains("findFunctionalInterfaceMethodName"), "declares findFunctionalInterfaceMethodName");
        check(ms.contains("getFunctionalInterfaceMethodName"), "declares getFunctionalInterfaceMethodName");
        check(ms.contains("getGuardedInvocation"), "declares getGuardedInvocation");
        check(ms.contains("importResult"), "declares importResult");
        check(ms.contains("isOverridableObjectMethod"), "declares isOverridableObjectMethod");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EXPORT_ARGUMENT"), "declares field EXPORT_ARGUMENT");
        check(fs.contains("FILTER_CONSSTRING"), "declares field FILTER_CONSSTRING");
        check(fs.contains("FUNCTIONAL_IFACE_METHOD_NAME"), "declares field FUNCTIONAL_IFACE_METHOD_NAME");
        check(fs.contains("IMPORT_RESULT"), "declares field IMPORT_RESULT");
        check(fs.contains("MIRROR_ALWAYS"), "declares field MIRROR_ALWAYS");
        check(fs.contains("beansLinker"), "declares field beansLinker");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
