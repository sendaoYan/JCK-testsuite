/*
 * @test
 * @summary com.sun.codemodel.internal.JFieldRef conformance: hierarchy and declared members via reflection.
 * @run main JFieldRefTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JFieldRefTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JFieldRef");
        check(c.getName().equals("com.sun.codemodel.internal.JFieldRef"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JExpressionImpl"), "superclass com.sun.codemodel.internal.JExpressionImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JAssignmentTarget"), "implements com.sun.codemodel.internal.JAssignmentTarget");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("assign"), "declares assign");
        check(ms.contains("assignPlus"), "declares assignPlus");
        check(ms.contains("generate"), "declares generate");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("explicitThis"), "declares field explicitThis");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("object"), "declares field object");
        check(fs.contains("var"), "declares field var");
        check(hasCtor(c, "com.sun.codemodel.internal.JExpression", "com.sun.codemodel.internal.JVar"), "declares ctor(com.sun.codemodel.internal.JExpression,com.sun.codemodel.internal.JVar)");
        check(hasCtor(c, "com.sun.codemodel.internal.JExpression", "java.lang.String"), "declares ctor(com.sun.codemodel.internal.JExpression,java.lang.String)");
        check(hasCtor(c, "com.sun.codemodel.internal.JGenerable", "com.sun.codemodel.internal.JVar", "boolean"), "declares ctor(com.sun.codemodel.internal.JGenerable,com.sun.codemodel.internal.JVar,boolean)");
        check(hasCtor(c, "com.sun.codemodel.internal.JGenerable", "java.lang.String", "boolean"), "declares ctor(com.sun.codemodel.internal.JGenerable,java.lang.String,boolean)");
        check(hasCtor(c, "com.sun.codemodel.internal.JType", "com.sun.codemodel.internal.JVar"), "declares ctor(com.sun.codemodel.internal.JType,com.sun.codemodel.internal.JVar)");
        check(hasCtor(c, "com.sun.codemodel.internal.JType", "java.lang.String"), "declares ctor(com.sun.codemodel.internal.JType,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
