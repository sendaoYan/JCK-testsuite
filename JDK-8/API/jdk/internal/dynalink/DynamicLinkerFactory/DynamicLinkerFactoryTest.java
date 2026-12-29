/*
 * @test
 * @summary jdk.internal.dynalink.DynamicLinkerFactory conformance: hierarchy and declared members via reflection.
 * @run main DynamicLinkerFactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DynamicLinkerFactoryTest {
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
        Class<?> c = load("jdk.internal.dynalink.DynamicLinkerFactory");
        check(c.getName().equals("jdk.internal.dynalink.DynamicLinkerFactory"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClasses"), "declares addClasses");
        check(ms.contains("createLinker"), "declares createLinker");
        check(ms.contains("getThreadContextClassLoader"), "declares getThreadContextClassLoader");
        check(ms.contains("setAutoConversionStrategy"), "declares setAutoConversionStrategy");
        check(ms.contains("setClassLoader"), "declares setClassLoader");
        check(ms.contains("setFallbackLinkers"), "declares setFallbackLinkers");
        check(ms.contains("setInternalObjectsFilter"), "declares setInternalObjectsFilter");
        check(ms.contains("setPrelinkFilter"), "declares setPrelinkFilter");
        check(ms.contains("setPrioritizedLinker"), "declares setPrioritizedLinker");
        check(ms.contains("setPrioritizedLinkers"), "declares setPrioritizedLinkers");
        check(ms.contains("setRuntimeContextArgCount"), "declares setRuntimeContextArgCount");
        check(ms.contains("setSyncOnRelink"), "declares setSyncOnRelink");
        check(ms.contains("setUnstableRelinkThreshold"), "declares setUnstableRelinkThreshold");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT_UNSTABLE_RELINK_THRESHOLD"), "declares field DEFAULT_UNSTABLE_RELINK_THRESHOLD");
        check(fs.contains("autoConversionStrategy"), "declares field autoConversionStrategy");
        check(fs.contains("classLoader"), "declares field classLoader");
        check(fs.contains("classLoaderExplicitlySet"), "declares field classLoaderExplicitlySet");
        check(fs.contains("fallbackLinkers"), "declares field fallbackLinkers");
        check(fs.contains("internalObjectsFilter"), "declares field internalObjectsFilter");
        check(fs.contains("prelinkFilter"), "declares field prelinkFilter");
        check(fs.contains("prioritizedLinkers"), "declares field prioritizedLinkers");
        check(fs.contains("runtimeContextArgCount"), "declares field runtimeContextArgCount");
        check(fs.contains("syncOnRelink"), "declares field syncOnRelink");
        check(fs.contains("unstableRelinkThreshold"), "declares field unstableRelinkThreshold");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
