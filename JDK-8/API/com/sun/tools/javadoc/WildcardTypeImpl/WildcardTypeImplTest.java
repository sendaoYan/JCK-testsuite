/*
 * @test
 * @summary com.sun.tools.javadoc.WildcardTypeImpl conformance: hierarchy and declared members via reflection.
 * @run main WildcardTypeImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WildcardTypeImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.WildcardTypeImpl");
        check(c.getName().equals("com.sun.tools.javadoc.WildcardTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javadoc.AbstractTypeImpl"), "superclass com.sun.tools.javadoc.AbstractTypeImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.WildcardType"), "implements com.sun.javadoc.WildcardType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asClassDoc"), "declares asClassDoc");
        check(ms.contains("asWildcardType"), "declares asWildcardType");
        check(ms.contains("extendsBounds"), "declares extendsBounds");
        check(ms.contains("getExtendsBounds"), "declares getExtendsBounds");
        check(ms.contains("getSuperBounds"), "declares getSuperBounds");
        check(ms.contains("qualifiedTypeName"), "declares qualifiedTypeName");
        check(ms.contains("simpleTypeName"), "declares simpleTypeName");
        check(ms.contains("superBounds"), "declares superBounds");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeName"), "declares typeName");
        check(ms.contains("wildcardTypeToString"), "declares wildcardTypeToString");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Type$WildcardType"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Type$WildcardType)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
