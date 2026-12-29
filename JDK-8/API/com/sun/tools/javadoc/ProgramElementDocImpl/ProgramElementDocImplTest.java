/*
 * @test
 * @summary com.sun.tools.javadoc.ProgramElementDocImpl conformance: hierarchy and declared members via reflection.
 * @run main ProgramElementDocImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ProgramElementDocImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.ProgramElementDocImpl");
        check(c.getName().equals("com.sun.tools.javadoc.ProgramElementDocImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javadoc.DocImpl"), "superclass com.sun.tools.javadoc.DocImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.ProgramElementDoc"), "implements com.sun.javadoc.ProgramElementDoc");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("annotations"), "declares annotations");
        check(ms.contains("containingClass"), "declares containingClass");
        check(ms.contains("containingPackage"), "declares containingPackage");
        check(ms.contains("generateKey"), "declares generateKey");
        check(ms.contains("getContainingClass"), "declares getContainingClass");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("modifierSpecifier"), "declares modifierSpecifier");
        check(ms.contains("modifiers"), "declares modifiers");
        check(ms.contains("setTreePath"), "declares setTreePath");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("lineMap"), "declares field lineMap");
        check(fs.contains("modifiers"), "declares field modifiers");
        check(fs.contains("sym"), "declares field sym");
        check(fs.contains("tree"), "declares field tree");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Symbol", "com.sun.source.util.TreePath"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Symbol,com.sun.source.util.TreePath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
