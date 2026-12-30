/*
 * @test
 * @summary com.sun.tools.example.debug.expr.ParseException conformance: hierarchy and declared members via reflection.
 * @run main ParseExceptionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ParseExceptionTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static boolean anyMatch(Set<String> s, String regex) { for (String x : s) if (x.matches(regex)) return true; return false; }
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
        Class<?> c = load("com.sun.tools.example.debug.expr.ParseException");
        check(c.getName().equals("com.sun.tools.example.debug.expr.ParseException"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Exception"), "superclass java.lang.Exception");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add_escapes"), "declares add_escapes");
        check(anyMatch(ms, "getMessage|initialise"), "declares message-building method (getMessage or initialise)");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("currentToken"), "declares field currentToken");
        check(fs.contains("eol"), "declares field eol");
        check(fs.contains("expectedTokenSequences"), "declares field expectedTokenSequences");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("tokenImage"), "declares field tokenImage");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.example.debug.expr.Token", "[[I", "[Ljava.lang.String;"), "declares ctor(com.sun.tools.example.debug.expr.Token,[[I,[Ljava.lang.String;)");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
