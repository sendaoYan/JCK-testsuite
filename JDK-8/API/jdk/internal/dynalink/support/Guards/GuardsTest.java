/*
 * @test
 * @summary jdk.internal.dynalink.support.Guards conformance: hierarchy and declared members via reflection.
 * @run main GuardsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GuardsTest {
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
        Class<?> c = load("jdk.internal.dynalink.support.Guards");
        check(c.getName().equals("jdk.internal.dynalink.support.Guards"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asType"), "declares asType");
        check(ms.contains("canReferenceDirectly"), "declares canReferenceDirectly");
        check(ms.contains("constantBoolean"), "declares constantBoolean");
        check(ms.contains("constantFalse"), "declares constantFalse");
        check(ms.contains("constantTrue"), "declares constantTrue");
        check(ms.contains("getClassBoundArgumentTest"), "declares getClassBoundArgumentTest");
        check(ms.contains("getClassGuard"), "declares getClassGuard");
        check(ms.contains("getIdentityGuard"), "declares getIdentityGuard");
        check(ms.contains("getInstanceOfGuard"), "declares getInstanceOfGuard");
        check(ms.contains("getTestType"), "declares getTestType");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isIdentical"), "declares isIdentical");
        check(ms.contains("isInstance"), "declares isInstance");
        check(ms.contains("isNotNull"), "declares isNotNull");
        check(ms.contains("isNull"), "declares isNull");
        check(ms.contains("isOfClass"), "declares isOfClass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IS_ARRAY"), "declares field IS_ARRAY");
        check(fs.contains("IS_IDENTICAL"), "declares field IS_IDENTICAL");
        check(fs.contains("IS_INSTANCE"), "declares field IS_INSTANCE");
        check(fs.contains("IS_NOT_NULL"), "declares field IS_NOT_NULL");
        check(fs.contains("IS_NULL"), "declares field IS_NULL");
        check(fs.contains("IS_OF_CLASS"), "declares field IS_OF_CLASS");
        check(fs.contains("LOG"), "declares field LOG");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
