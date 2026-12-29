/*
 * @test
 * @summary jdk.internal.dynalink.support.NameCodec conformance: hierarchy and declared members via reflection.
 * @run main NameCodecTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NameCodecTest {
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
        Class<?> c = load("jdk.internal.dynalink.support.NameCodec");
        check(c.getName().equals("jdk.internal.dynalink.support.NameCodec"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addEncoding"), "declares addEncoding");
        check(ms.contains("decode"), "declares decode");
        check(ms.contains("encode"), "declares encode");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DECODING"), "declares field DECODING");
        check(fs.contains("EMPTY_CHAR"), "declares field EMPTY_CHAR");
        check(fs.contains("EMPTY_ESCAPE"), "declares field EMPTY_ESCAPE");
        check(fs.contains("EMPTY_NAME"), "declares field EMPTY_NAME");
        check(fs.contains("ENCODING"), "declares field ENCODING");
        check(fs.contains("ESCAPE_CHAR"), "declares field ESCAPE_CHAR");
        check(fs.contains("MAX_DECODING"), "declares field MAX_DECODING");
        check(fs.contains("MAX_ENCODING"), "declares field MAX_ENCODING");
        check(fs.contains("MIN_DECODING"), "declares field MIN_DECODING");
        check(fs.contains("MIN_ENCODING"), "declares field MIN_ENCODING");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
