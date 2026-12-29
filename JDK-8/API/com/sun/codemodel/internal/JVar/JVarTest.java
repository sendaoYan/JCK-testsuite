/*
 * @test
 * @summary com.sun.codemodel.internal.JVar conformance: hierarchy and declared members via reflection.
 * @run main JVarTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JVarTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JVar");
        check(c.getName().equals("com.sun.codemodel.internal.JVar"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JExpressionImpl"), "superclass com.sun.codemodel.internal.JExpressionImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JAnnotatable"), "implements com.sun.codemodel.internal.JAnnotatable");
        check(in.contains("com.sun.codemodel.internal.JAssignmentTarget"), "implements com.sun.codemodel.internal.JAssignmentTarget");
        check(in.contains("com.sun.codemodel.internal.JDeclaration"), "implements com.sun.codemodel.internal.JDeclaration");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("annotate"), "declares annotate");
        check(ms.contains("annotate2"), "declares annotate2");
        check(ms.contains("annotations"), "declares annotations");
        check(ms.contains("assign"), "declares assign");
        check(ms.contains("assignPlus"), "declares assignPlus");
        check(ms.contains("bind"), "declares bind");
        check(ms.contains("declare"), "declares declare");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isAnnotated"), "declares isAnnotated");
        check(ms.contains("mods"), "declares mods");
        check(ms.contains("name"), "declares name");
        check(ms.contains("type"), "declares type");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotations"), "declares field annotations");
        check(fs.contains("init"), "declares field init");
        check(fs.contains("mods"), "declares field mods");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "com.sun.codemodel.internal.JMods", "com.sun.codemodel.internal.JType", "java.lang.String", "com.sun.codemodel.internal.JExpression"), "declares ctor(com.sun.codemodel.internal.JMods,com.sun.codemodel.internal.JType,java.lang.String,com.sun.codemodel.internal.JExpression)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
