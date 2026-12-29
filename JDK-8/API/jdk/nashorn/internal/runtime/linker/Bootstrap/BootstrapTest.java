/*
 * @test
 * @summary jdk.nashorn.internal.runtime.linker.Bootstrap conformance: hierarchy and declared members via reflection.
 * @run main BootstrapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BootstrapTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.linker.Bootstrap");
        check(c.getName().equals("jdk.nashorn.internal.runtime.linker.Bootstrap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asTypeSafeReturn"), "declares asTypeSafeReturn");
        check(ms.contains("bindCallable"), "declares bindCallable");
        check(ms.contains("bootstrap"), "declares bootstrap");
        check(ms.contains("checkReflectionAccess"), "declares checkReflectionAccess");
        check(ms.contains("createDynamicInvoker"), "declares createDynamicInvoker");
        check(ms.contains("createSuperAdapter"), "declares createSuperAdapter");
        check(ms.contains("getLinkerServices"), "declares getLinkerServices");
        check(ms.contains("isCallable"), "declares isCallable");
        check(ms.contains("isDynamicMethod"), "declares isDynamicMethod");
        check(ms.contains("isFunctionalInterfaceObject"), "declares isFunctionalInterfaceObject");
        check(ms.contains("isJSObjectFunction"), "declares isJSObjectFunction");
        check(ms.contains("isStrictCallable"), "declares isStrictCallable");
        check(ms.contains("mathBootstrap"), "declares mathBootstrap");
        check(ms.contains("notFunction"), "declares notFunction");
        check(ms.contains("unboxReturnType"), "declares unboxReturnType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BOOTSTRAP"), "declares field BOOTSTRAP");
        check(fs.contains("MH"), "declares field MH");
        check(fs.contains("NASHORN_DEFAULT_UNSTABLE_RELINK_THRESHOLD"), "declares field NASHORN_DEFAULT_UNSTABLE_RELINK_THRESHOLD");
        check(fs.contains("VOID_TO_OBJECT"), "declares field VOID_TO_OBJECT");
        check(fs.contains("dynamicLinker"), "declares field dynamicLinker");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
