/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.EncodingHelper conformance: hierarchy and declared members via reflection.
 * @run main EncodingHelperTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EncodingHelperTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.EncodingHelper");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.EncodingHelper"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("applyAllCaseFold"), "declares applyAllCaseFold");
        check(ms.contains("caseFoldCodesByString"), "declares caseFoldCodesByString");
        check(ms.contains("ctypeCodeRange"), "declares ctypeCodeRange");
        check(ms.contains("digitVal"), "declares digitVal");
        check(ms.contains("isCodeCType"), "declares isCodeCType");
        check(ms.contains("isDigit"), "declares isDigit");
        check(ms.contains("isInCodeRange"), "declares isInCodeRange");
        check(ms.contains("isNewLine"), "declares isNewLine");
        check(ms.contains("isWord"), "declares isWord");
        check(ms.contains("isXDigit"), "declares isXDigit");
        check(ms.contains("mbcodeStartPosition"), "declares mbcodeStartPosition");
        check(ms.contains("odigitVal"), "declares odigitVal");
        check(ms.contains("prevCharHead"), "declares prevCharHead");
        check(ms.contains("rightAdjustCharHeadWithPrev"), "declares rightAdjustCharHeadWithPrev");
        check(ms.contains("stepBack"), "declares stepBack");
        check(ms.contains("toLowerCase"), "declares toLowerCase");
        check(ms.contains("toUpperCase"), "declares toUpperCase");
        check(ms.contains("xdigitVal"), "declares xdigitVal");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EMPTYCHARS"), "declares field EMPTYCHARS");
        check(fs.contains("LINE_SEPARATOR"), "declares field LINE_SEPARATOR");
        check(fs.contains("NEW_LINE"), "declares field NEW_LINE");
        check(fs.contains("PARAGRAPH_SEPARATOR"), "declares field PARAGRAPH_SEPARATOR");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("codeRanges"), "declares field codeRanges");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
