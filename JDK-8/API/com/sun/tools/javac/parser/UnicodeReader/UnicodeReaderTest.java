/*
 * @test
 * @summary com.sun.tools.javac.parser.UnicodeReader conformance: hierarchy and declared members via reflection.
 * @run main UnicodeReaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UnicodeReaderTest {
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
        Class<?> c = load("com.sun.tools.javac.parser.UnicodeReader");
        check(c.getName().equals("com.sun.tools.javac.parser.UnicodeReader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("chars"), "declares chars");
        check(ms.contains("convertUnicode"), "declares convertUnicode");
        check(ms.contains("digit"), "declares digit");
        check(ms.contains("getRawCharacters"), "declares getRawCharacters");
        check(ms.contains("isUnicode"), "declares isUnicode");
        check(ms.contains("name"), "declares name");
        check(ms.contains("peekChar"), "declares peekChar");
        check(ms.contains("putChar"), "declares putChar");
        check(ms.contains("scanChar"), "declares scanChar");
        check(ms.contains("scanCommentChar"), "declares scanCommentChar");
        check(ms.contains("scanSurrogates"), "declares scanSurrogates");
        check(ms.contains("skipChar"), "declares skipChar");
        check(ms.contains("surrogatesSupported"), "declares surrogatesSupported");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bp"), "declares field bp");
        check(fs.contains("buf"), "declares field buf");
        check(fs.contains("buflen"), "declares field buflen");
        check(fs.contains("ch"), "declares field ch");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("sbuf"), "declares field sbuf");
        check(fs.contains("sp"), "declares field sp");
        check(fs.contains("surrogatesSupported"), "declares field surrogatesSupported");
        check(fs.contains("unicodeConversionBp"), "declares field unicodeConversionBp");
        check(hasCtor(c, "com.sun.tools.javac.parser.ScannerFactory", "[C", "int"), "declares ctor(com.sun.tools.javac.parser.ScannerFactory,[C,int)");
        check(hasCtor(c, "com.sun.tools.javac.parser.ScannerFactory", "java.nio.CharBuffer"), "declares ctor(com.sun.tools.javac.parser.ScannerFactory,java.nio.CharBuffer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
