/*
 * @test
 * @summary com.sun.tools.javac.comp.AttrContext conformance: hierarchy and declared members via reflection.
 * @run main AttrContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AttrContextTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.AttrContext");
        check(c.getName().equals("com.sun.tools.javac.comp.AttrContext"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("dup"), "declares dup");
        check(ms.contains("getLocalElements"), "declares getLocalElements");
        check(ms.contains("lastResolveVarargs"), "declares lastResolveVarargs");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("defaultSuperCallSite"), "declares field defaultSuperCallSite");
        check(fs.contains("enclVar"), "declares field enclVar");
        check(fs.contains("isSelfCall"), "declares field isSelfCall");
        check(fs.contains("isSerializable"), "declares field isSerializable");
        check(fs.contains("lint"), "declares field lint");
        check(fs.contains("pendingResolutionPhase"), "declares field pendingResolutionPhase");
        check(fs.contains("preferredTreeForDiagnostics"), "declares field preferredTreeForDiagnostics");
        check(fs.contains("returnResult"), "declares field returnResult");
        check(fs.contains("scope"), "declares field scope");
        check(fs.contains("selectSuper"), "declares field selectSuper");
        check(fs.contains("staticLevel"), "declares field staticLevel");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
