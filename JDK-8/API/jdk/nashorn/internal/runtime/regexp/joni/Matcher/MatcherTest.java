/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.Matcher conformance: hierarchy and declared members via reflection.
 * @run main MatcherTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MatcherTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.Matcher");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.Matcher"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.regexp.joni.encoding.IntHolder"), "superclass jdk.nashorn.internal.runtime.regexp.joni.encoding.IntHolder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("backwardSearchRange"), "declares backwardSearchRange");
        check(ms.contains("endBuf"), "declares endBuf");
        check(ms.contains("forwardSearchRange"), "declares forwardSearchRange");
        check(ms.contains("getBegin"), "declares getBegin");
        check(ms.contains("getEnd"), "declares getEnd");
        check(ms.contains("getRegion"), "declares getRegion");
        check(ms.contains("match"), "declares match");
        check(ms.contains("matchAt"), "declares matchAt");
        check(ms.contains("matchCheck"), "declares matchCheck");
        check(ms.contains("mismatch"), "declares mismatch");
        check(ms.contains("msaInit"), "declares msaInit");
        check(ms.contains("search"), "declares search");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("chars"), "declares field chars");
        check(fs.contains("end"), "declares field end");
        check(fs.contains("high"), "declares field high");
        check(fs.contains("low"), "declares field low");
        check(fs.contains("msaBegin"), "declares field msaBegin");
        check(fs.contains("msaBestLen"), "declares field msaBestLen");
        check(fs.contains("msaBestS"), "declares field msaBestS");
        check(fs.contains("msaEnd"), "declares field msaEnd");
        check(fs.contains("msaOptions"), "declares field msaOptions");
        check(fs.contains("msaRegion"), "declares field msaRegion");
        check(fs.contains("msaStart"), "declares field msaStart");
        check(fs.contains("regex"), "declares field regex");
        check(fs.contains("str"), "declares field str");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.regexp.joni.Regex", "[C"), "declares ctor(jdk.nashorn.internal.runtime.regexp.joni.Regex,[C)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.regexp.joni.Regex", "[C", "int", "int"), "declares ctor(jdk.nashorn.internal.runtime.regexp.joni.Regex,[C,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
