/*
 * @test
 * @summary com.sun.codemodel.internal.JClass conformance: hierarchy and declared members via reflection.
 * @run main JClassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JClassTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JClass");
        check(c.getName().equals("com.sun.codemodel.internal.JClass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JType"), "superclass com.sun.codemodel.internal.JType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_extends"), "declares _extends");
        check(ms.contains("_implements"), "declares _implements");
        check(ms.contains("_package"), "declares _package");
        check(ms.contains("array"), "declares array");
        check(ms.contains("boxify"), "declares boxify");
        check(ms.contains("dotclass"), "declares dotclass");
        check(ms.contains("erasure"), "declares erasure");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getBaseClass"), "declares getBaseClass");
        check(ms.contains("getPrimitiveType"), "declares getPrimitiveType");
        check(ms.contains("getTypeParameters"), "declares getTypeParameters");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isAssignableFrom"), "declares isAssignableFrom");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isParameterized"), "declares isParameterized");
        check(ms.contains("name"), "declares name");
        check(ms.contains("narrow"), "declares narrow");
        check(ms.contains("outer"), "declares outer");
        check(ms.contains("owner"), "declares owner");
        check(ms.contains("printLink"), "declares printLink");
        check(ms.contains("staticInvoke"), "declares staticInvoke");
        check(ms.contains("staticRef"), "declares staticRef");
        check(ms.contains("substituteParams"), "declares substituteParams");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeParams"), "declares typeParams");
        check(ms.contains("unboxify"), "declares unboxify");
        check(ms.contains("wildcard"), "declares wildcard");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EMPTY_ARRAY"), "declares field EMPTY_ARRAY");
        check(fs.contains("_owner"), "declares field _owner");
        check(fs.contains("arrayClass"), "declares field arrayClass");
        check(hasCtor(c, "com.sun.codemodel.internal.JCodeModel"), "declares ctor(com.sun.codemodel.internal.JCodeModel)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
