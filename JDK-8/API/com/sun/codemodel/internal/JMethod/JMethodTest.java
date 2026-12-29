/*
 * @test
 * @summary com.sun.codemodel.internal.JMethod conformance: hierarchy and declared members via reflection.
 * @run main JMethodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JMethodTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JMethod");
        check(c.getName().equals("com.sun.codemodel.internal.JMethod"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.codemodel.internal.JGenerifiableImpl"), "superclass com.sun.codemodel.internal.JGenerifiableImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JAnnotatable"), "implements com.sun.codemodel.internal.JAnnotatable");
        check(in.contains("com.sun.codemodel.internal.JDeclaration"), "implements com.sun.codemodel.internal.JDeclaration");
        check(in.contains("com.sun.codemodel.internal.JDocCommentable"), "implements com.sun.codemodel.internal.JDocCommentable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_throws"), "declares _throws");
        check(ms.contains("annotate"), "declares annotate");
        check(ms.contains("annotate2"), "declares annotate2");
        check(ms.contains("annotations"), "declares annotations");
        check(ms.contains("body"), "declares body");
        check(ms.contains("declare"), "declares declare");
        check(ms.contains("declareDefaultValue"), "declares declareDefaultValue");
        check(ms.contains("getMods"), "declares getMods");
        check(ms.contains("getThrows"), "declares getThrows");
        check(ms.contains("hasSignature"), "declares hasSignature");
        check(ms.contains("hasVarArgs"), "declares hasVarArgs");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("javadoc"), "declares javadoc");
        check(ms.contains("listParamTypes"), "declares listParamTypes");
        check(ms.contains("listParams"), "declares listParams");
        check(ms.contains("listVarParam"), "declares listVarParam");
        check(ms.contains("listVarParamType"), "declares listVarParamType");
        check(ms.contains("mods"), "declares mods");
        check(ms.contains("name"), "declares name");
        check(ms.contains("owner"), "declares owner");
        check(ms.contains("param"), "declares param");
        check(ms.contains("params"), "declares params");
        check(ms.contains("type"), "declares type");
        check(ms.contains("varParam"), "declares varParam");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_throws"), "declares field _throws");
        check(fs.contains("annotations"), "declares field annotations");
        check(fs.contains("body"), "declares field body");
        check(fs.contains("defaultValue"), "declares field defaultValue");
        check(fs.contains("jdoc"), "declares field jdoc");
        check(fs.contains("mods"), "declares field mods");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("outer"), "declares field outer");
        check(fs.contains("params"), "declares field params");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("varParam"), "declares field varParam");
        check(hasCtor(c, "com.sun.codemodel.internal.JDefinedClass", "int", "com.sun.codemodel.internal.JType", "java.lang.String"), "declares ctor(com.sun.codemodel.internal.JDefinedClass,int,com.sun.codemodel.internal.JType,java.lang.String)");
        check(hasCtor(c, "int", "com.sun.codemodel.internal.JDefinedClass"), "declares ctor(int,com.sun.codemodel.internal.JDefinedClass)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
