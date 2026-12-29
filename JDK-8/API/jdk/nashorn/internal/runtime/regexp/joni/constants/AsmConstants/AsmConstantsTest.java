/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.AsmConstants conformance: hierarchy and declared members via reflection.
 * @run main AsmConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AsmConstantsTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.AsmConstants");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.AsmConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BITSET"), "declares field BITSET");
        check(fs.contains("BYTES"), "declares field BYTES");
        check(fs.contains("CODERANGE"), "declares field CODERANGE");
        check(fs.contains("END"), "declares field END");
        check(fs.contains("LAST_INDEX"), "declares field LAST_INDEX");
        check(fs.contains("MSA_BEGIN"), "declares field MSA_BEGIN");
        check(fs.contains("MSA_BEST_LEN"), "declares field MSA_BEST_LEN");
        check(fs.contains("MSA_BEST_S"), "declares field MSA_BEST_S");
        check(fs.contains("MSA_END"), "declares field MSA_END");
        check(fs.contains("MSA_OPTONS"), "declares field MSA_OPTONS");
        check(fs.contains("MSA_START"), "declares field MSA_START");
        check(fs.contains("RANGE"), "declares field RANGE");
        check(fs.contains("S"), "declares field S");
        check(fs.contains("SPREV"), "declares field SPREV");
        check(fs.contains("SSTART"), "declares field SSTART");
        check(fs.contains("STR"), "declares field STR");
        check(fs.contains("TEMPLATE"), "declares field TEMPLATE");
        check(fs.contains("THIS"), "declares field THIS");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
