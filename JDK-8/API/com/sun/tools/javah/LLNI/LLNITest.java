/*
 * @test
 * @summary com.sun.tools.javah.LLNI conformance: hierarchy and declared members via reflection.
 * @run main LLNITest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LLNITest {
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
        Class<?> c = load("com.sun.tools.javah.LLNI");
        check(c.getName().equals("com.sun.tools.javah.LLNI"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javah.Gen"), "superclass com.sun.tools.javah.Gen");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addStaticStructMember"), "declares addStaticStructMember");
        check(ms.contains("addStructMember"), "declares addStructMember");
        check(ms.contains("cRcvrDecl"), "declares cRcvrDecl");
        check(ms.contains("doField"), "declares doField");
        check(ms.contains("doTwoWordFields"), "declares doTwoWordFields");
        check(ms.contains("fieldDefs"), "declares fieldDefs");
        check(ms.contains("forwardDecls"), "declares forwardDecls");
        check(ms.contains("forwardDeclsFromSig"), "declares forwardDeclsFromSig");
        check(ms.contains("genHandleType"), "declares genHandleType");
        check(ms.contains("generateDeclsForClass"), "declares generateDeclsForClass");
        check(ms.contains("getIncludes"), "declares getIncludes");
        check(ms.contains("isASCIILetterOrDigit"), "declares isASCIILetterOrDigit");
        check(ms.contains("isLongOrDouble"), "declares isLongOrDouble");
        check(ms.contains("jniMethodName"), "declares jniMethodName");
        check(ms.contains("jniType"), "declares jniType");
        check(ms.contains("llniFieldName"), "declares llniFieldName");
        check(ms.contains("llniType"), "declares llniType");
        check(ms.contains("mangleClassName"), "declares mangleClassName");
        check(ms.contains("maskName"), "declares maskName");
        check(ms.contains("methodDecl"), "declares methodDecl");
        check(ms.contains("methodDecls"), "declares methodDecls");
        check(ms.contains("methodSectionForClass"), "declares methodSectionForClass");
        check(ms.contains("nameToIdentifier"), "declares nameToIdentifier");
        check(ms.contains("needLongName"), "declares needLongName");
        check(ms.contains("structSectionForClass"), "declares structSectionForClass");
        check(ms.contains("write"), "declares write");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("doneHandleTypes"), "declares field doneHandleTypes");
        check(fs.contains("doubleAlign"), "declares field doubleAlign");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("innerDelim"), "declares field innerDelim");
        check(fs.contains("isWindows"), "declares field isWindows");
        check(fs.contains("methods"), "declares field methods");
        check(fs.contains("padFieldNum"), "declares field padFieldNum");
        check(hasCtor(c, "boolean", "com.sun.tools.javah.Util"), "declares ctor(boolean,com.sun.tools.javah.Util)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
