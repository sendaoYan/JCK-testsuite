/*
 * @test
 * @summary com.sun.tools.javadoc.PackageDocImpl conformance: hierarchy and declared members via reflection.
 * @run main PackageDocImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PackageDocImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.PackageDocImpl");
        check(c.getName().equals("com.sun.tools.javadoc.PackageDocImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javadoc.DocImpl"), "superclass com.sun.tools.javadoc.DocImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.PackageDoc"), "implements com.sun.javadoc.PackageDoc");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAllClassesTo"), "declares addAllClassesTo");
        check(ms.contains("allClasses"), "declares allClasses");
        check(ms.contains("annotationTypes"), "declares annotationTypes");
        check(ms.contains("annotations"), "declares annotations");
        check(ms.contains("checkDoc"), "declares checkDoc");
        check(ms.contains("documentation"), "declares documentation");
        check(ms.contains("enums"), "declares enums");
        check(ms.contains("errors"), "declares errors");
        check(ms.contains("exceptions"), "declares exceptions");
        check(ms.contains("findClass"), "declares findClass");
        check(ms.contains("getClasses"), "declares getClasses");
        check(ms.contains("interfaces"), "declares interfaces");
        check(ms.contains("isIncluded"), "declares isIncluded");
        check(ms.contains("name"), "declares name");
        check(ms.contains("ordinaryClasses"), "declares ordinaryClasses");
        check(ms.contains("position"), "declares position");
        check(ms.contains("qualifiedName"), "declares qualifiedName");
        check(ms.contains("setDocPath"), "declares setDocPath");
        check(ms.contains("setTree"), "declares setTree");
        check(ms.contains("setTreePath"), "declares setTreePath");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allClasses"), "declares field allClasses");
        check(fs.contains("allClassesFiltered"), "declares field allClassesFiltered");
        check(fs.contains("checkDocWarningEmitted"), "declares field checkDocWarningEmitted");
        check(fs.contains("docPath"), "declares field docPath");
        check(fs.contains("foundDoc"), "declares field foundDoc");
        check(fs.contains("isIncluded"), "declares field isIncluded");
        check(fs.contains("qualifiedName"), "declares field qualifiedName");
        check(fs.contains("setDocPath"), "declares field setDocPath");
        check(fs.contains("sym"), "declares field sym");
        check(fs.contains("tree"), "declares field tree");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Symbol$PackageSymbol"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Symbol$PackageSymbol)");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Symbol$PackageSymbol", "com.sun.source.util.TreePath"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Symbol$PackageSymbol,com.sun.source.util.TreePath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
