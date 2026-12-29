/*
 * @test
 * @summary com.sun.tools.javac.parser.Scanner conformance: hierarchy and declared members via reflection.
 * @run main ScannerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScannerTest {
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
        Class<?> c = load("com.sun.tools.javac.parser.Scanner");
        check(c.getName().equals("com.sun.tools.javac.parser.Scanner"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.parser.Lexer"), "implements com.sun.tools.javac.parser.Lexer");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("ensureLookahead"), "declares ensureLookahead");
        check(ms.contains("errPos"), "declares errPos");
        check(ms.contains("getLineMap"), "declares getLineMap");
        check(ms.contains("nextToken"), "declares nextToken");
        check(ms.contains("prevToken"), "declares prevToken");
        check(ms.contains("split"), "declares split");
        check(ms.contains("token"), "declares token");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("prevToken"), "declares field prevToken");
        check(fs.contains("savedTokens"), "declares field savedTokens");
        check(fs.contains("token"), "declares field token");
        check(fs.contains("tokenizer"), "declares field tokenizer");
        check(fs.contains("tokens"), "declares field tokens");
        check(hasCtor(c, "com.sun.tools.javac.parser.ScannerFactory", "[C", "int"), "declares ctor(com.sun.tools.javac.parser.ScannerFactory,[C,int)");
        check(hasCtor(c, "com.sun.tools.javac.parser.ScannerFactory", "com.sun.tools.javac.parser.JavaTokenizer"), "declares ctor(com.sun.tools.javac.parser.ScannerFactory,com.sun.tools.javac.parser.JavaTokenizer)");
        check(hasCtor(c, "com.sun.tools.javac.parser.ScannerFactory", "java.nio.CharBuffer"), "declares ctor(com.sun.tools.javac.parser.ScannerFactory,java.nio.CharBuffer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
