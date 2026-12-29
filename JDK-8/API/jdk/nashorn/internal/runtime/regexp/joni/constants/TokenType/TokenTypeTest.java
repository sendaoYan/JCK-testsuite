/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.TokenType conformance: hierarchy and declared members via reflection.
 * @run main TokenTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TokenTypeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.TokenType");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.TokenType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALT"), "declares field ALT");
        check(fs.contains("ANCHOR"), "declares field ANCHOR");
        check(fs.contains("ANYCHAR"), "declares field ANYCHAR");
        check(fs.contains("ANYCHAR_ANYTIME"), "declares field ANYCHAR_ANYTIME");
        check(fs.contains("BACKREF"), "declares field BACKREF");
        check(fs.contains("CALL"), "declares field CALL");
        check(fs.contains("CC_AND"), "declares field CC_AND");
        check(fs.contains("CC_CC_OPEN"), "declares field CC_CC_OPEN");
        check(fs.contains("CC_CLOSE"), "declares field CC_CLOSE");
        check(fs.contains("CC_OPEN"), "declares field CC_OPEN");
        check(fs.contains("CC_RANGE"), "declares field CC_RANGE");
        check(fs.contains("CHAR"), "declares field CHAR");
        check(fs.contains("CHAR_PROPERTY"), "declares field CHAR_PROPERTY");
        check(fs.contains("CHAR_TYPE"), "declares field CHAR_TYPE");
        check(fs.contains("CODE_POINT"), "declares field CODE_POINT");
        check(fs.contains("EOT"), "declares field EOT");
        check(fs.contains("INTERVAL"), "declares field INTERVAL");
        check(fs.contains("OP_REPEAT"), "declares field OP_REPEAT");
        check(fs.contains("POSIX_BRACKET_OPEN"), "declares field POSIX_BRACKET_OPEN");
        check(fs.contains("QUOTE_OPEN"), "declares field QUOTE_OPEN");
        check(fs.contains("RAW_BYTE"), "declares field RAW_BYTE");
        check(fs.contains("STRING"), "declares field STRING");
        check(fs.contains("SUBEXP_CLOSE"), "declares field SUBEXP_CLOSE");
        check(fs.contains("SUBEXP_OPEN"), "declares field SUBEXP_OPEN");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
