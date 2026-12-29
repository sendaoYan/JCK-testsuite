/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.RegExp conformance: hierarchy and declared members via reflection.
 * @run main RegExpTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RegExpTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.RegExp");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.RegExp"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getGroupsInNegativeLookahead"), "declares getGroupsInNegativeLookahead");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("isGlobal"), "declares isGlobal");
        check(ms.contains("isIgnoreCase"), "declares isIgnoreCase");
        check(ms.contains("isMultiline"), "declares isMultiline");
        check(ms.contains("match"), "declares match");
        check(ms.contains("setGlobal"), "declares setGlobal");
        check(ms.contains("throwParserException"), "declares throwParserException");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("global"), "declares field global");
        check(fs.contains("groupsInNegativeLookahead"), "declares field groupsInNegativeLookahead");
        check(fs.contains("ignoreCase"), "declares field ignoreCase");
        check(fs.contains("multiline"), "declares field multiline");
        check(fs.contains("source"), "declares field source");
        check(hasCtor(c, "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
