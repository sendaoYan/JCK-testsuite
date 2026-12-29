/*
 * @test
 * @summary jdk.internal.dynalink.support.LinkerServicesImpl conformance: hierarchy and declared members via reflection.
 * @run main LinkerServicesImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LinkerServicesImplTest {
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
        Class<?> c = load("jdk.internal.dynalink.support.LinkerServicesImpl");
        check(c.getName().equals("jdk.internal.dynalink.support.LinkerServicesImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.internal.dynalink.linker.LinkerServices"), "implements jdk.internal.dynalink.linker.LinkerServices");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asType"), "declares asType");
        check(ms.contains("asTypeLosslessReturn"), "declares asTypeLosslessReturn");
        check(ms.contains("canConvert"), "declares canConvert");
        check(ms.contains("compareConversion"), "declares compareConversion");
        check(ms.contains("filterInternalObjects"), "declares filterInternalObjects");
        check(ms.contains("getCurrentLinkRequest"), "declares getCurrentLinkRequest");
        check(ms.contains("getGuardedInvocation"), "declares getGuardedInvocation");
        check(ms.contains("getTypeConverter"), "declares getTypeConverter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("GET_CURRENT_LINK_REQUEST"), "declares field GET_CURRENT_LINK_REQUEST");
        check(fs.contains("internalObjectsFilter"), "declares field internalObjectsFilter");
        check(fs.contains("threadLinkRequest"), "declares field threadLinkRequest");
        check(fs.contains("topLevelLinker"), "declares field topLevelLinker");
        check(fs.contains("typeConverterFactory"), "declares field typeConverterFactory");
        check(hasCtor(c, "jdk.internal.dynalink.support.TypeConverterFactory", "jdk.internal.dynalink.linker.GuardingDynamicLinker", "jdk.internal.dynalink.linker.MethodHandleTransformer"), "declares ctor(jdk.internal.dynalink.support.TypeConverterFactory,jdk.internal.dynalink.linker.GuardingDynamicLinker,jdk.internal.dynalink.linker.MethodHandleTransformer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
