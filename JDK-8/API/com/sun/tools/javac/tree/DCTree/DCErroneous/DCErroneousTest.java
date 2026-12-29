/*
 * @test
 * @summary com.sun.tools.javac.tree.DCTree.DCErroneous conformance: hierarchy and declared members via reflection.
 * @run main DCErroneousTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DCErroneousTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.DCTree$DCErroneous");
        check(c.getName().equals("com.sun.tools.javac.tree.DCTree$DCErroneous"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.DCTree"), "superclass com.sun.tools.javac.tree.DCTree");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.source.doctree.ErroneousTree"), "implements com.sun.source.doctree.ErroneousTree");
        check(in.contains("com.sun.tools.javac.util.JCDiagnostic$DiagnosticPosition"), "implements com.sun.tools.javac.util.JCDiagnostic$DiagnosticPosition");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getBody"), "declares getBody");
        check(ms.contains("getDiagnostic"), "declares getDiagnostic");
        check(ms.contains("getEndPosition"), "declares getEndPosition");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getPreferredPosition"), "declares getPreferredPosition");
        check(ms.contains("getStartPosition"), "declares getStartPosition");
        check(ms.contains("getTree"), "declares getTree");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("body"), "declares field body");
        check(fs.contains("diag"), "declares field diag");
        check(hasCtor(c, "java.lang.String", "com.sun.tools.javac.util.JCDiagnostic$Factory", "com.sun.tools.javac.util.DiagnosticSource", "java.lang.String", "[Ljava.lang.Object;"), "declares ctor(java.lang.String,com.sun.tools.javac.util.JCDiagnostic$Factory,com.sun.tools.javac.util.DiagnosticSource,java.lang.String,[Ljava.lang.Object;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
