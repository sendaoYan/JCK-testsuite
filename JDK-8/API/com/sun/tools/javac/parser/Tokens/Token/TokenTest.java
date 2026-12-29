/*
 * @test
 * @summary com.sun.tools.javac.parser.Tokens.Token conformance: hierarchy and declared members via reflection.
 * @run main TokenTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TokenTest {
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
        Class<?> c = load("com.sun.tools.javac.parser.Tokens$Token");
        check(c.getName().equals("com.sun.tools.javac.parser.Tokens$Token"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkKind"), "declares checkKind");
        check(ms.contains("comment"), "declares comment");
        check(ms.contains("deprecatedFlag"), "declares deprecatedFlag");
        check(ms.contains("getComments"), "declares getComments");
        check(ms.contains("name"), "declares name");
        check(ms.contains("radix"), "declares radix");
        check(ms.contains("split"), "declares split");
        check(ms.contains("stringVal"), "declares stringVal");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("comments"), "declares field comments");
        check(fs.contains("endPos"), "declares field endPos");
        check(fs.contains("kind"), "declares field kind");
        check(fs.contains("pos"), "declares field pos");
        check(hasCtor(c, "com.sun.tools.javac.parser.Tokens$TokenKind", "int", "int", "com.sun.tools.javac.util.List"), "declares ctor(com.sun.tools.javac.parser.Tokens$TokenKind,int,int,com.sun.tools.javac.util.List)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
