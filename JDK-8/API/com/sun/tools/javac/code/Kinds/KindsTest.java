/*
 * @test
 * @summary com.sun.tools.javac.code.Kinds conformance: hierarchy and declared members via reflection.
 * @run main KindsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class KindsTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Kinds");
        check(c.getName().equals("com.sun.tools.javac.code.Kinds"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("absentKind"), "declares absentKind");
        check(ms.contains("kindName"), "declares kindName");
        check(ms.contains("kindNames"), "declares kindNames");
        check(ms.contains("typeKindName"), "declares typeKindName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSENT_MTH"), "declares field ABSENT_MTH");
        check(fs.contains("ABSENT_TYP"), "declares field ABSENT_TYP");
        check(fs.contains("ABSENT_VAR"), "declares field ABSENT_VAR");
        check(fs.contains("AMBIGUOUS"), "declares field AMBIGUOUS");
        check(fs.contains("AllKinds"), "declares field AllKinds");
        check(fs.contains("ERR"), "declares field ERR");
        check(fs.contains("ERRONEOUS"), "declares field ERRONEOUS");
        check(fs.contains("HIDDEN"), "declares field HIDDEN");
        check(fs.contains("MISSING_ENCL"), "declares field MISSING_ENCL");
        check(fs.contains("MTH"), "declares field MTH");
        check(fs.contains("NIL"), "declares field NIL");
        check(fs.contains("PCK"), "declares field PCK");
        check(fs.contains("POLY"), "declares field POLY");
        check(fs.contains("STATICERR"), "declares field STATICERR");
        check(fs.contains("TYP"), "declares field TYP");
        check(fs.contains("VAL"), "declares field VAL");
        check(fs.contains("VAR"), "declares field VAR");
        check(fs.contains("WRONG_MTH"), "declares field WRONG_MTH");
        check(fs.contains("WRONG_MTHS"), "declares field WRONG_MTHS");
        check(fs.contains("WRONG_STATICNESS"), "declares field WRONG_STATICNESS");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
