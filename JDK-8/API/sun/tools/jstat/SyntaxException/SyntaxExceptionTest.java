/*
 * @test
 * @summary sun.tools.jstat.SyntaxException conformance: hierarchy and declared members via reflection.
 * @run main SyntaxExceptionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SyntaxExceptionTest {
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
        Class<?> c = load("sun.tools.jstat.SyntaxException");
        check(c.getName().equals("sun.tools.jstat.SyntaxException"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.jstat.ParserException"), "superclass sun.tools.jstat.ParserException");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getMessage"), "declares getMessage");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("message"), "declares field message");
        check(hasCtor(c, "int", "java.lang.String", "java.lang.String"), "declares ctor(int,java.lang.String,java.lang.String)");
        check(hasCtor(c, "int", "java.lang.String", "sun.tools.jstat.Token"), "declares ctor(int,java.lang.String,sun.tools.jstat.Token)");
        check(hasCtor(c, "int", "java.util.Set", "sun.tools.jstat.Token"), "declares ctor(int,java.util.Set,sun.tools.jstat.Token)");
        check(hasCtor(c, "int", "sun.tools.jstat.Token", "sun.tools.jstat.Token"), "declares ctor(int,sun.tools.jstat.Token,sun.tools.jstat.Token)");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
