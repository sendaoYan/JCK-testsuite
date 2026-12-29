/*
 * @test
 * @summary com.sun.tools.javac.model.JavacElements conformance: hierarchy and declared members via reflection.
 * @run main JavacElementsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacElementsTest {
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
        Class<?> c = load("com.sun.tools.javac.model.JavacElements");
        check(c.getName().equals("com.sun.tools.javac.model.JavacElements"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.util.Elements"), "implements javax.lang.model.util.Elements");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addMembers"), "declares addMembers");
        check(ms.contains("cast"), "declares cast");
        check(ms.contains("containsAnnoOfType"), "declares containsAnnoOfType");
        check(ms.contains("getAllAnnotationMirrors"), "declares getAllAnnotationMirrors");
        check(ms.contains("getAllMembers"), "declares getAllMembers");
        check(ms.contains("getBinaryName"), "declares getBinaryName");
        check(ms.contains("getConstantExpression"), "declares getConstantExpression");
        check(ms.contains("getDocComment"), "declares getDocComment");
        check(ms.contains("getElementValuesWithDefaults"), "declares getElementValuesWithDefaults");
        check(ms.contains("getEnterEnv"), "declares getEnterEnv");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getPackageElement"), "declares getPackageElement");
        check(ms.contains("getPackageOf"), "declares getPackageOf");
        check(ms.contains("getSourcePosition"), "declares getSourcePosition");
        check(ms.contains("getTree"), "declares getTree");
        check(ms.contains("getTreeAndTopLevel"), "declares getTreeAndTopLevel");
        check(ms.contains("getTypeElement"), "declares getTypeElement");
        check(ms.contains("hides"), "declares hides");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isDeprecated"), "declares isDeprecated");
        check(ms.contains("isFunctionalInterface"), "declares isFunctionalInterface");
        check(ms.contains("isInherited"), "declares isInherited");
        check(ms.contains("matchAnnoToTree"), "declares matchAnnoToTree");
        check(ms.contains("nameToSymbol"), "declares nameToSymbol");
        check(ms.contains("overrides"), "declares overrides");
        check(ms.contains("printElements"), "declares printElements");
        check(ms.contains("scanForAssign"), "declares scanForAssign");
        check(ms.contains("setContext"), "declares setContext");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("enter"), "declares field enter");
        check(fs.contains("javaCompiler"), "declares field javaCompiler");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
