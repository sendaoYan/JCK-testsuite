/*
 * @test
 * @summary com.sun.tools.javac.comp.DeferredAttr conformance: hierarchy and declared members via reflection.
 * @run main DeferredAttrTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DeferredAttrTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.DeferredAttr");
        check(c.getName().equals("com.sun.tools.javac.comp.DeferredAttr"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree$Visitor"), "superclass com.sun.tools.javac.tree.JCTree$Visitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attribSpeculative"), "declares attribSpeculative");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isDeferred"), "declares isDeferred");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("attr"), "declares field attr");
        check(fs.contains("basicCompleter"), "declares field basicCompleter");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("deferredAttrKey"), "declares field deferredAttrKey");
        check(fs.contains("deferredCheckerTags"), "declares field deferredCheckerTags");
        check(fs.contains("diags"), "declares field diags");
        check(fs.contains("dummyCompleter"), "declares field dummyCompleter");
        check(fs.contains("dummyStuckPolicy"), "declares field dummyStuckPolicy");
        check(fs.contains("emptyDeferredAttrContext"), "declares field emptyDeferredAttrContext");
        check(fs.contains("enter"), "declares field enter");
        check(fs.contains("flow"), "declares field flow");
        check(fs.contains("infer"), "declares field infer");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("make"), "declares field make");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("rs"), "declares field rs");
        check(fs.contains("stuckTree"), "declares field stuckTree");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("typeEnvs"), "declares field typeEnvs");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("unenterScanner"), "declares field unenterScanner");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
