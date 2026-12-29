/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.encoding.CharacterType conformance: hierarchy and declared members via reflection.
 * @run main CharacterTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CharacterTypeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.encoding.CharacterType");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.encoding.CharacterType"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALNUM"), "declares field ALNUM");
        check(fs.contains("ALNUM_MASK"), "declares field ALNUM_MASK");
        check(fs.contains("ALPHA"), "declares field ALPHA");
        check(fs.contains("ALPHA_MASK"), "declares field ALPHA_MASK");
        check(fs.contains("ASCII"), "declares field ASCII");
        check(fs.contains("BLANK"), "declares field BLANK");
        check(fs.contains("CNTRL"), "declares field CNTRL");
        check(fs.contains("CNTRL_MASK"), "declares field CNTRL_MASK");
        check(fs.contains("D"), "declares field D");
        check(fs.contains("DIGIT"), "declares field DIGIT");
        check(fs.contains("GRAPH"), "declares field GRAPH");
        check(fs.contains("GRAPH_MASK"), "declares field GRAPH_MASK");
        check(fs.contains("LETTER_MASK"), "declares field LETTER_MASK");
        check(fs.contains("LOWER"), "declares field LOWER");
        check(fs.contains("NEWLINE"), "declares field NEWLINE");
        check(fs.contains("PRINT"), "declares field PRINT");
        check(fs.contains("PRINT_MASK"), "declares field PRINT_MASK");
        check(fs.contains("PUNCT"), "declares field PUNCT");
        check(fs.contains("PUNCT_MASK"), "declares field PUNCT_MASK");
        check(fs.contains("S"), "declares field S");
        check(fs.contains("SPACE"), "declares field SPACE");
        check(fs.contains("SPACE_MASK"), "declares field SPACE_MASK");
        check(fs.contains("SPECIAL_MASK"), "declares field SPECIAL_MASK");
        check(fs.contains("UPPER"), "declares field UPPER");
        check(fs.contains("W"), "declares field W");
        check(fs.contains("WORD"), "declares field WORD");
        check(fs.contains("WORD_MASK"), "declares field WORD_MASK");
        check(fs.contains("XDIGIT"), "declares field XDIGIT");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
