/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.AnchorType conformance: hierarchy and declared members via reflection.
 * @run main AnchorTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnchorTypeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.AnchorType");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.AnchorType"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALLOWED_IN_LB"), "declares field ALLOWED_IN_LB");
        check(fs.contains("ALLOWED_IN_LB_NOT"), "declares field ALLOWED_IN_LB_NOT");
        check(fs.contains("ANYCHAR_STAR"), "declares field ANYCHAR_STAR");
        check(fs.contains("ANYCHAR_STAR_MASK"), "declares field ANYCHAR_STAR_MASK");
        check(fs.contains("ANYCHAR_STAR_ML"), "declares field ANYCHAR_STAR_ML");
        check(fs.contains("BEGIN_BUF"), "declares field BEGIN_BUF");
        check(fs.contains("BEGIN_LINE"), "declares field BEGIN_LINE");
        check(fs.contains("BEGIN_POSITION"), "declares field BEGIN_POSITION");
        check(fs.contains("END_BUF"), "declares field END_BUF");
        check(fs.contains("END_BUF_MASK"), "declares field END_BUF_MASK");
        check(fs.contains("END_LINE"), "declares field END_LINE");
        check(fs.contains("LOOK_BEHIND"), "declares field LOOK_BEHIND");
        check(fs.contains("LOOK_BEHIND_NOT"), "declares field LOOK_BEHIND_NOT");
        check(fs.contains("NOT_WORD_BOUND"), "declares field NOT_WORD_BOUND");
        check(fs.contains("PREC_READ"), "declares field PREC_READ");
        check(fs.contains("PREC_READ_NOT"), "declares field PREC_READ_NOT");
        check(fs.contains("SEMI_END_BUF"), "declares field SEMI_END_BUF");
        check(fs.contains("WORD_BEGIN"), "declares field WORD_BEGIN");
        check(fs.contains("WORD_BOUND"), "declares field WORD_BOUND");
        check(fs.contains("WORD_END"), "declares field WORD_END");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
