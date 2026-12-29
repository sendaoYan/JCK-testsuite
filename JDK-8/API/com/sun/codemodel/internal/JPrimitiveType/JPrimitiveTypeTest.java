/*
 * @test
 * @summary com.sun.codemodel.internal.JPrimitiveType conformance: hierarchy and declared members via reflection.
 * @run main JPrimitiveTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JPrimitiveTypeTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JPrimitiveType");
        check(c.getName().equals("com.sun.codemodel.internal.JPrimitiveType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JType"), "superclass com.sun.codemodel.internal.JType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("array"), "declares array");
        check(ms.contains("boxify"), "declares boxify");
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getWrapperClass"), "declares getWrapperClass");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("name"), "declares name");
        check(ms.contains("owner"), "declares owner");
        check(ms.contains("unboxify"), "declares unboxify");
        check(ms.contains("unwrap"), "declares unwrap");
        check(ms.contains("wrap"), "declares wrap");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("arrayClass"), "declares field arrayClass");
        check(fs.contains("owner"), "declares field owner");
        check(fs.contains("typeName"), "declares field typeName");
        check(fs.contains("wrapperClass"), "declares field wrapperClass");
        check(hasCtor(c, "com.sun.codemodel.internal.JCodeModel", "java.lang.String", "java.lang.Class"), "declares ctor(com.sun.codemodel.internal.JCodeModel,java.lang.String,java.lang.Class)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
