/*
 * @test
 * @summary jdk.internal.dynalink.DynamicLinker conformance: hierarchy and declared members via reflection.
 * @run main DynamicLinkerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DynamicLinkerTest {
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
        Class<?> c = load("jdk.internal.dynalink.DynamicLinker");
        check(c.getName().equals("jdk.internal.dynalink.DynamicLinker"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createRelinkAndInvokeMethod"), "declares createRelinkAndInvokeMethod");
        check(ms.contains("getLinkedCallSiteLocation"), "declares getLinkedCallSiteLocation");
        check(ms.contains("getLinkerServices"), "declares getLinkerServices");
        check(ms.contains("getRelinkedCallSiteLocation"), "declares getRelinkedCallSiteLocation");
        check(ms.contains("isInitialLinkFrame"), "declares isInitialLinkFrame");
        check(ms.contains("isRelinkFrame"), "declares isRelinkFrame");
        check(ms.contains("link"), "declares link");
        check(ms.contains("relink"), "declares relink");
        check(ms.contains("testFrame"), "declares testFrame");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLASS_NAME"), "declares field CLASS_NAME");
        check(fs.contains("INITIAL_LINK_CLASS_NAME"), "declares field INITIAL_LINK_CLASS_NAME");
        check(fs.contains("INITIAL_LINK_METHOD_NAME"), "declares field INITIAL_LINK_METHOD_NAME");
        check(fs.contains("RELINK"), "declares field RELINK");
        check(fs.contains("RELINK_METHOD_NAME"), "declares field RELINK_METHOD_NAME");
        check(fs.contains("linkerServices"), "declares field linkerServices");
        check(fs.contains("prelinkFilter"), "declares field prelinkFilter");
        check(fs.contains("runtimeContextArgCount"), "declares field runtimeContextArgCount");
        check(fs.contains("syncOnRelink"), "declares field syncOnRelink");
        check(fs.contains("unstableRelinkThreshold"), "declares field unstableRelinkThreshold");
        check(hasCtor(c, "jdk.internal.dynalink.linker.LinkerServices", "jdk.internal.dynalink.GuardedInvocationFilter", "int", "boolean", "int"), "declares ctor(jdk.internal.dynalink.linker.LinkerServices,jdk.internal.dynalink.GuardedInvocationFilter,int,boolean,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
