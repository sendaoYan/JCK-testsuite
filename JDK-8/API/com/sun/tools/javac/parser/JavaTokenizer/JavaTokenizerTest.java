/*
 * @test
 * @summary com.sun.tools.javac.parser.JavaTokenizer conformance: hierarchy and declared members via reflection.
 * @run main JavaTokenizerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaTokenizerTest {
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
        Class<?> c = load("com.sun.tools.javac.parser.JavaTokenizer");
        check(c.getName().equals("com.sun.tools.javac.parser.JavaTokenizer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addComment"), "declares addComment");
        check(ms.contains("errPos"), "declares errPos");
        check(ms.contains("getLineMap"), "declares getLineMap");
        check(ms.contains("hexFloatsWork"), "declares hexFloatsWork");
        check(ms.contains("isSpecial"), "declares isSpecial");
        check(ms.contains("lexError"), "declares lexError");
        check(ms.contains("processComment"), "declares processComment");
        check(ms.contains("processLineTerminator"), "declares processLineTerminator");
        check(ms.contains("processWhiteSpace"), "declares processWhiteSpace");
        check(ms.contains("readToken"), "declares readToken");
        check(ms.contains("scanDigits"), "declares scanDigits");
        check(ms.contains("scanFraction"), "declares scanFraction");
        check(ms.contains("scanFractionAndSuffix"), "declares scanFractionAndSuffix");
        check(ms.contains("scanHexExponentAndSuffix"), "declares scanHexExponentAndSuffix");
        check(ms.contains("scanHexFractionAndSuffix"), "declares scanHexFractionAndSuffix");
        check(ms.contains("scanIdent"), "declares scanIdent");
        check(ms.contains("scanLitChar"), "declares scanLitChar");
        check(ms.contains("scanNumber"), "declares scanNumber");
        check(ms.contains("scanOperator"), "declares scanOperator");
        check(ms.contains("skipIllegalUnderscores"), "declares skipIllegalUnderscores");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allowBinaryLiterals"), "declares field allowBinaryLiterals");
        check(fs.contains("allowHexFloats"), "declares field allowHexFloats");
        check(fs.contains("allowUnderscoresInLiterals"), "declares field allowUnderscoresInLiterals");
        check(fs.contains("errPos"), "declares field errPos");
        check(fs.contains("fac"), "declares field fac");
        check(fs.contains("hexFloatsWork"), "declares field hexFloatsWork");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("radix"), "declares field radix");
        check(fs.contains("reader"), "declares field reader");
        check(fs.contains("scannerDebug"), "declares field scannerDebug");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("tk"), "declares field tk");
        check(fs.contains("tokens"), "declares field tokens");
        check(hasCtor(c, "com.sun.tools.javac.parser.ScannerFactory", "[C", "int"), "declares ctor(com.sun.tools.javac.parser.ScannerFactory,[C,int)");
        check(hasCtor(c, "com.sun.tools.javac.parser.ScannerFactory", "com.sun.tools.javac.parser.UnicodeReader"), "declares ctor(com.sun.tools.javac.parser.ScannerFactory,com.sun.tools.javac.parser.UnicodeReader)");
        check(hasCtor(c, "com.sun.tools.javac.parser.ScannerFactory", "java.nio.CharBuffer"), "declares ctor(com.sun.tools.javac.parser.ScannerFactory,java.nio.CharBuffer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
