/*
 * @test
 * @summary com.sun.xml.internal.rngom.parse.compact.CompactSyntaxConstants conformance: hierarchy and declared members via reflection.
 * @run main CompactSyntaxConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompactSyntaxConstantsTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.parse.compact.CompactSyntaxConstants");
        check(c.getName().equals("com.sun.xml.internal.rngom.parse.compact.CompactSyntaxConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("AFTER_DOCUMENTATION"), "declares field AFTER_DOCUMENTATION");
        check(fs.contains("AFTER_SINGLE_LINE_COMMENT"), "declares field AFTER_SINGLE_LINE_COMMENT");
        check(fs.contains("BASE_CHAR"), "declares field BASE_CHAR");
        check(fs.contains("COMBINING_CHAR"), "declares field COMBINING_CHAR");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("DIGIT"), "declares field DIGIT");
        check(fs.contains("DOCUMENTATION"), "declares field DOCUMENTATION");
        check(fs.contains("DOCUMENTATION_AFTER_SINGLE_LINE_COMMENT"), "declares field DOCUMENTATION_AFTER_SINGLE_LINE_COMMENT");
        check(fs.contains("DOCUMENTATION_CONTINUE"), "declares field DOCUMENTATION_CONTINUE");
        check(fs.contains("EOF"), "declares field EOF");
        check(fs.contains("ESCAPED_IDENTIFIER"), "declares field ESCAPED_IDENTIFIER");
        check(fs.contains("EXTENDER"), "declares field EXTENDER");
        check(fs.contains("FANNOTATE"), "declares field FANNOTATE");
        check(fs.contains("IDENTIFIER"), "declares field IDENTIFIER");
        check(fs.contains("IDEOGRAPHIC"), "declares field IDEOGRAPHIC");
        check(fs.contains("ILLEGAL_CHAR"), "declares field ILLEGAL_CHAR");
        check(fs.contains("LETTER"), "declares field LETTER");
        check(fs.contains("LITERAL"), "declares field LITERAL");
        check(fs.contains("NCNAME"), "declares field NCNAME");
        check(fs.contains("NEWLINE"), "declares field NEWLINE");
        check(fs.contains("NMCHAR"), "declares field NMCHAR");
        check(fs.contains("NMSTART"), "declares field NMSTART");
        check(fs.contains("NOT_NEWLINE"), "declares field NOT_NEWLINE");
        check(fs.contains("PREFIXED_NAME"), "declares field PREFIXED_NAME");
        check(fs.contains("PREFIX_STAR"), "declares field PREFIX_STAR");
        check(fs.contains("SINGLE_LINE_COMMENT"), "declares field SINGLE_LINE_COMMENT");
        check(fs.contains("SINGLE_LINE_COMMENT_CONTINUE"), "declares field SINGLE_LINE_COMMENT_CONTINUE");
        check(fs.contains("WS"), "declares field WS");
        check(fs.contains("tokenImage"), "declares field tokenImage");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
