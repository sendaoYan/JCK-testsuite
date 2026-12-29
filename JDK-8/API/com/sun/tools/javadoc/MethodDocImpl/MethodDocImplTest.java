/*
 * @test
 * @summary com.sun.tools.javadoc.MethodDocImpl conformance: hierarchy and declared members via reflection.
 * @run main MethodDocImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodDocImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.MethodDocImpl");
        check(c.getName().equals("com.sun.tools.javadoc.MethodDocImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javadoc.ExecutableMemberDocImpl"), "superclass com.sun.tools.javadoc.ExecutableMemberDocImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.MethodDoc"), "implements com.sun.javadoc.MethodDoc");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isDefault"), "declares isDefault");
        check(ms.contains("isMethod"), "declares isMethod");
        check(ms.contains("membersOf"), "declares membersOf");
        check(ms.contains("name"), "declares name");
        check(ms.contains("overriddenClass"), "declares overriddenClass");
        check(ms.contains("overriddenMethod"), "declares overriddenMethod");
        check(ms.contains("overriddenType"), "declares overriddenType");
        check(ms.contains("overrides"), "declares overrides");
        check(ms.contains("qualifiedName"), "declares qualifiedName");
        check(ms.contains("returnType"), "declares returnType");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("name"), "declares field name");
        check(fs.contains("qualifiedName"), "declares field qualifiedName");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Symbol$MethodSymbol"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Symbol$MethodSymbol)");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Symbol$MethodSymbol", "com.sun.source.util.TreePath"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Symbol$MethodSymbol,com.sun.source.util.TreePath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
