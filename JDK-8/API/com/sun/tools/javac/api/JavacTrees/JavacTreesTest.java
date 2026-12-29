/*
 * @test
 * @summary com.sun.tools.javac.api.JavacTrees conformance: hierarchy and declared members via reflection.
 * @run main JavacTreesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacTreesTest {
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
        Class<?> c = load("com.sun.tools.javac.api.JavacTrees");
        check(c.getName().equals("com.sun.tools.javac.api.JavacTrees"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.source.util.DocTrees"), "superclass com.sun.source.util.DocTrees");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attribExprToTree"), "declares attribExprToTree");
        check(ms.contains("attribStatToTree"), "declares attribStatToTree");
        check(ms.contains("attributeDocReference"), "declares attributeDocReference");
        check(ms.contains("attributeParamIdentifier"), "declares attributeParamIdentifier");
        check(ms.contains("createCopier"), "declares createCopier");
        check(ms.contains("findConstructor"), "declares findConstructor");
        check(ms.contains("findField"), "declares findField");
        check(ms.contains("findMethod"), "declares findMethod");
        check(ms.contains("fuzzyMatch"), "declares fuzzyMatch");
        check(ms.contains("getAttrContext"), "declares getAttrContext");
        check(ms.contains("getDocComment"), "declares getDocComment");
        check(ms.contains("getDocCommentTree"), "declares getDocCommentTree");
        check(ms.contains("getElement"), "declares getElement");
        check(ms.contains("getLastChild"), "declares getLastChild");
        check(ms.contains("getLub"), "declares getLub");
        check(ms.contains("getOriginalType"), "declares getOriginalType");
        check(ms.contains("getPath"), "declares getPath");
        check(ms.contains("getScope"), "declares getScope");
        check(ms.contains("getSourcePositions"), "declares getSourcePositions");
        check(ms.contains("getTree"), "declares getTree");
        check(ms.contains("getTypeMirror"), "declares getTypeMirror");
        check(ms.contains("hasParameterTypes"), "declares hasParameterTypes");
        check(ms.contains("init"), "declares init");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isAccessible"), "declares isAccessible");
        check(ms.contains("printMessage"), "declares printMessage");
        check(ms.contains("searchField"), "declares searchField");
        check(ms.contains("searchMethod"), "declares searchMethod");
        check(ms.contains("updateContext"), "declares updateContext");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("attr"), "declares field attr");
        check(fs.contains("elements"), "declares field elements");
        check(fs.contains("enter"), "declares field enter");
        check(fs.contains("fuzzyMatcher"), "declares field fuzzyMatcher");
        check(fs.contains("javacTaskImpl"), "declares field javacTaskImpl");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("memberEnter"), "declares field memberEnter");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("resolve"), "declares field resolve");
        check(fs.contains("treeMaker"), "declares field treeMaker");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
