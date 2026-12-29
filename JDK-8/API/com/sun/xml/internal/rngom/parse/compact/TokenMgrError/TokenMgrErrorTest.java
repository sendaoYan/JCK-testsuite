/*
 * @test
 * @summary com.sun.xml.internal.rngom.parse.compact.TokenMgrError conformance: hierarchy and declared members via reflection.
 * @run main TokenMgrErrorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TokenMgrErrorTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.parse.compact.TokenMgrError");
        check(c.getName().equals("com.sun.xml.internal.rngom.parse.compact.TokenMgrError"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Error"), "superclass java.lang.Error");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("LexicalError"), "declares LexicalError");
        check(ms.contains("addEscapes"), "declares addEscapes");
        check(ms.contains("getMessage"), "declares getMessage");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("INVALID_LEXICAL_STATE"), "declares field INVALID_LEXICAL_STATE");
        check(fs.contains("LEXICAL_ERROR"), "declares field LEXICAL_ERROR");
        check(fs.contains("LOOP_DETECTED"), "declares field LOOP_DETECTED");
        check(fs.contains("STATIC_LEXER_ERROR"), "declares field STATIC_LEXER_ERROR");
        check(fs.contains("errorCode"), "declares field errorCode");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "boolean", "int", "int", "int", "java.lang.String", "char", "int"), "declares ctor(boolean,int,int,int,java.lang.String,char,int)");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
