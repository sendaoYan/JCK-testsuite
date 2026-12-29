/*
 * @test
 * @summary sun.jvm.hotspot.debugger.InputLexer conformance: hierarchy and declared members via reflection.
 * @run main InputLexerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InputLexerTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.InputLexer");
        check(c.getName().equals("sun.jvm.hotspot.debugger.InputLexer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("close"), "declares close");
        check(ms.contains("error"), "declares error");
        check(ms.contains("isHexDigit"), "declares isHexDigit");
        check(ms.contains("parseAddress"), "declares parseAddress");
        check(ms.contains("parseBoolean"), "declares parseBoolean");
        check(ms.contains("parseInt"), "declares parseInt");
        check(ms.contains("parseLong"), "declares parseLong");
        check(ms.contains("pushBack"), "declares pushBack");
        check(ms.contains("readByte"), "declares readByte");
        check(ms.contains("readByteInternal"), "declares readByteInternal");
        check(ms.contains("readByteString"), "declares readByteString");
        check(ms.contains("readBytes"), "declares readBytes");
        check(ms.contains("readChar"), "declares readChar");
        check(ms.contains("readCharString"), "declares readCharString");
        check(ms.contains("readUnsignedInt"), "declares readUnsignedInt");
        check(ms.contains("skipByte"), "declares skipByte");
        check(ms.contains("skipWhitespace"), "declares skipWhitespace");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("backBuf"), "declares field backBuf");
        check(fs.contains("in"), "declares field in");
        check(fs.contains("pushedBack"), "declares field pushedBack");
        check(hasCtor(c, "java.io.BufferedInputStream"), "declares ctor(java.io.BufferedInputStream)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
