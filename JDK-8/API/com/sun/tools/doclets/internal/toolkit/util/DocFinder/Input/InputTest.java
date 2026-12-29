/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.DocFinder.Input conformance: hierarchy and declared members via reflection.
 * @run main InputTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InputTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.DocFinder$Input");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.DocFinder$Input"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("copy"), "declares copy");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("element"), "declares field element");
        check(fs.contains("isFirstSentence"), "declares field isFirstSentence");
        check(fs.contains("isInheritDocTag"), "declares field isInheritDocTag");
        check(fs.contains("isTypeVariableParamTag"), "declares field isTypeVariableParamTag");
        check(fs.contains("tag"), "declares field tag");
        check(fs.contains("tagId"), "declares field tagId");
        check(fs.contains("taglet"), "declares field taglet");
        check(hasCtor(c, "com.sun.javadoc.ProgramElementDoc"), "declares ctor(com.sun.javadoc.ProgramElementDoc)");
        check(hasCtor(c, "com.sun.javadoc.ProgramElementDoc", "boolean"), "declares ctor(com.sun.javadoc.ProgramElementDoc,boolean)");
        check(hasCtor(c, "com.sun.javadoc.ProgramElementDoc", "com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet"), "declares ctor(com.sun.javadoc.ProgramElementDoc,com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet)");
        check(hasCtor(c, "com.sun.javadoc.ProgramElementDoc", "com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet", "com.sun.javadoc.Tag", "boolean", "boolean"), "declares ctor(com.sun.javadoc.ProgramElementDoc,com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet,com.sun.javadoc.Tag,boolean,boolean)");
        check(hasCtor(c, "com.sun.javadoc.ProgramElementDoc", "com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet", "java.lang.String"), "declares ctor(com.sun.javadoc.ProgramElementDoc,com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet,java.lang.String)");
        check(hasCtor(c, "com.sun.javadoc.ProgramElementDoc", "com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet", "java.lang.String", "boolean"), "declares ctor(com.sun.javadoc.ProgramElementDoc,com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet,java.lang.String,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
