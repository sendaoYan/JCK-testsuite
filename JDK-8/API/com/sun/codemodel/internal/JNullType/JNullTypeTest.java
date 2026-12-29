/*
 * @test
 * @summary com.sun.codemodel.internal.JNullType conformance: hierarchy and declared members via reflection.
 * @run main JNullTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JNullTypeTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JNullType");
        check(c.getName().equals("com.sun.codemodel.internal.JNullType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JClass"), "superclass com.sun.codemodel.internal.JClass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_extends"), "declares _extends");
        check(ms.contains("_implements"), "declares _implements");
        check(ms.contains("_package"), "declares _package");
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("name"), "declares name");
        check(ms.contains("substituteParams"), "declares substituteParams");
        check(hasCtor(c, "com.sun.codemodel.internal.JCodeModel"), "declares ctor(com.sun.codemodel.internal.JCodeModel)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
