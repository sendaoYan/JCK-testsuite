/*
 * @test
 * @summary com.sun.tools.javadoc.DocImpl conformance: hierarchy and declared members via reflection.
 * @run main DocImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DocImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.DocImpl");
        check(c.getName().equals("com.sun.tools.javadoc.DocImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.Doc"), "implements com.sun.javadoc.Doc");
        check(in.contains("java.lang.Comparable"), "implements java.lang.Comparable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("comment"), "declares comment");
        check(ms.contains("commentText"), "declares commentText");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("documentation"), "declares documentation");
        check(ms.contains("firstSentenceTags"), "declares firstSentenceTags");
        check(ms.contains("generateKey"), "declares generateKey");
        check(ms.contains("getCommentText"), "declares getCommentText");
        check(ms.contains("getRawCommentText"), "declares getRawCommentText");
        check(ms.contains("inlineTags"), "declares inlineTags");
        check(ms.contains("isAnnotationType"), "declares isAnnotationType");
        check(ms.contains("isAnnotationTypeElement"), "declares isAnnotationTypeElement");
        check(ms.contains("isClass"), "declares isClass");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("isEnumConstant"), "declares isEnumConstant");
        check(ms.contains("isError"), "declares isError");
        check(ms.contains("isException"), "declares isException");
        check(ms.contains("isField"), "declares isField");
        check(ms.contains("isIncluded"), "declares isIncluded");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isMethod"), "declares isMethod");
        check(ms.contains("isOrdinaryClass"), "declares isOrdinaryClass");
        check(ms.contains("key"), "declares key");
        check(ms.contains("name"), "declares name");
        check(ms.contains("position"), "declares position");
        check(ms.contains("qualifiedName"), "declares qualifiedName");
        check(ms.contains("readHTMLDocumentation"), "declares readHTMLDocumentation");
        check(ms.contains("seeTags"), "declares seeTags");
        check(ms.contains("setRawCommentText"), "declares setRawCommentText");
        check(ms.contains("setTreePath"), "declares setTreePath");
        check(ms.contains("tags"), "declares tags");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("collationkey"), "declares field collationkey");
        check(fs.contains("comment"), "declares field comment");
        check(fs.contains("documentation"), "declares field documentation");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("firstSentence"), "declares field firstSentence");
        check(fs.contains("inlineTags"), "declares field inlineTags");
        check(fs.contains("treePath"), "declares field treePath");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.source.util.TreePath"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.source.util.TreePath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
