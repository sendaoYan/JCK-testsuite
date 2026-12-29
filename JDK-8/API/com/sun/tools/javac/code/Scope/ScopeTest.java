/*
 * @test
 * @summary com.sun.tools.javac.code.Scope conformance: hierarchy and declared members via reflection.
 * @run main ScopeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScopeTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Scope");
        check(c.getName().equals("com.sun.tools.javac.code.Scope"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addScopeListener"), "declares addScopeListener");
        check(ms.contains("anyMatch"), "declares anyMatch");
        check(ms.contains("dble"), "declares dble");
        check(ms.contains("dup"), "declares dup");
        check(ms.contains("dupUnshared"), "declares dupUnshared");
        check(ms.contains("enter"), "declares enter");
        check(ms.contains("enterIfAbsent"), "declares enterIfAbsent");
        check(ms.contains("getElements"), "declares getElements");
        check(ms.contains("getElementsByName"), "declares getElementsByName");
        check(ms.contains("getIndex"), "declares getIndex");
        check(ms.contains("includes"), "declares includes");
        check(ms.contains("leave"), "declares leave");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("makeEntry"), "declares makeEntry");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("INITIAL_SIZE"), "declares field INITIAL_SIZE");
        check(fs.contains("elems"), "declares field elems");
        check(fs.contains("emptyScope"), "declares field emptyScope");
        check(fs.contains("hashMask"), "declares field hashMask");
        check(fs.contains("listeners"), "declares field listeners");
        check(fs.contains("nelems"), "declares field nelems");
        check(fs.contains("next"), "declares field next");
        check(fs.contains("noFilter"), "declares field noFilter");
        check(fs.contains("owner"), "declares field owner");
        check(fs.contains("sentinel"), "declares field sentinel");
        check(fs.contains("shared"), "declares field shared");
        check(fs.contains("table"), "declares field table");
        check(hasCtor(c, "com.sun.tools.javac.code.Scope", "com.sun.tools.javac.code.Symbol", "[Lcom.sun.tools.javac.code.Scope$Entry;"), "declares ctor(com.sun.tools.javac.code.Scope,com.sun.tools.javac.code.Symbol,[Lcom.sun.tools.javac.code.Scope$Entry;)");
        check(hasCtor(c, "com.sun.tools.javac.code.Scope", "com.sun.tools.javac.code.Symbol", "[Lcom.sun.tools.javac.code.Scope$Entry;", "int"), "declares ctor(com.sun.tools.javac.code.Scope,com.sun.tools.javac.code.Symbol,[Lcom.sun.tools.javac.code.Scope$Entry;,int)");
        check(hasCtor(c, "com.sun.tools.javac.code.Symbol"), "declares ctor(com.sun.tools.javac.code.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
