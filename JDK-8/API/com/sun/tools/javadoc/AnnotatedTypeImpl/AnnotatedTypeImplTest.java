/*
 * @test
 * @summary com.sun.tools.javadoc.AnnotatedTypeImpl conformance: hierarchy and declared members via reflection.
 * @run main AnnotatedTypeImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnnotatedTypeImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.AnnotatedTypeImpl");
        check(c.getName().equals("com.sun.tools.javadoc.AnnotatedTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javadoc.AbstractTypeImpl"), "superclass com.sun.tools.javadoc.AbstractTypeImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.AnnotatedType"), "implements com.sun.javadoc.AnnotatedType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("annotations"), "declares annotations");
        check(ms.contains("asAnnotatedType"), "declares asAnnotatedType");
        check(ms.contains("asClassDoc"), "declares asClassDoc");
        check(ms.contains("asParameterizedType"), "declares asParameterizedType");
        check(ms.contains("asTypeVariable"), "declares asTypeVariable");
        check(ms.contains("asWildcardType"), "declares asWildcardType");
        check(ms.contains("dimension"), "declares dimension");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("qualifiedTypeName"), "declares qualifiedTypeName");
        check(ms.contains("simpleTypeName"), "declares simpleTypeName");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeName"), "declares typeName");
        check(ms.contains("underlyingType"), "declares underlyingType");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Type"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Type)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
