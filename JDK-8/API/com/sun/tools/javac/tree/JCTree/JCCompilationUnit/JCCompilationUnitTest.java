/*
 * @test
 * @summary com.sun.tools.javac.tree.JCTree.JCCompilationUnit conformance: hierarchy and declared members via reflection.
 * @run main JCCompilationUnitTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JCCompilationUnitTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.JCTree$JCCompilationUnit");
        check(c.getName().equals("com.sun.tools.javac.tree.JCTree$JCCompilationUnit"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree"), "superclass com.sun.tools.javac.tree.JCTree");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.source.tree.CompilationUnitTree"), "implements com.sun.source.tree.CompilationUnitTree");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getImports"), "declares getImports");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getLineMap"), "declares getLineMap");
        check(ms.contains("getPackageAnnotations"), "declares getPackageAnnotations");
        check(ms.contains("getPackageName"), "declares getPackageName");
        check(ms.contains("getSourceFile"), "declares getSourceFile");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("getTypeDecls"), "declares getTypeDecls");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("defs"), "declares field defs");
        check(fs.contains("docComments"), "declares field docComments");
        check(fs.contains("endPositions"), "declares field endPositions");
        check(fs.contains("lineMap"), "declares field lineMap");
        check(fs.contains("namedImportScope"), "declares field namedImportScope");
        check(fs.contains("packageAnnotations"), "declares field packageAnnotations");
        check(fs.contains("packge"), "declares field packge");
        check(fs.contains("pid"), "declares field pid");
        check(fs.contains("sourcefile"), "declares field sourcefile");
        check(fs.contains("starImportScope"), "declares field starImportScope");
        check(hasCtor(c, "com.sun.tools.javac.util.List", "com.sun.tools.javac.tree.JCTree$JCExpression", "com.sun.tools.javac.util.List", "javax.tools.JavaFileObject", "com.sun.tools.javac.code.Symbol$PackageSymbol", "com.sun.tools.javac.code.Scope$ImportScope", "com.sun.tools.javac.code.Scope$StarImportScope"), "declares ctor(com.sun.tools.javac.util.List,com.sun.tools.javac.tree.JCTree$JCExpression,com.sun.tools.javac.util.List,javax.tools.JavaFileObject,com.sun.tools.javac.code.Symbol$PackageSymbol,com.sun.tools.javac.code.Scope$ImportScope,com.sun.tools.javac.code.Scope$StarImportScope)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
