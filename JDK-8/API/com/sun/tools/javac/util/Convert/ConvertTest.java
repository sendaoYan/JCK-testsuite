/*
 * @test
 * @summary com.sun.tools.javac.util.Convert conformance: hierarchy and declared members via reflection.
 * @run main ConvertTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConvertTest {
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
        Class<?> c = load("com.sun.tools.javac.util.Convert");
        check(c.getName().equals("com.sun.tools.javac.util.Convert"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("chars2utf"), "declares chars2utf");
        check(ms.contains("enclosingCandidates"), "declares enclosingCandidates");
        check(ms.contains("escapeUnicode"), "declares escapeUnicode");
        check(ms.contains("isPrintableAscii"), "declares isPrintableAscii");
        check(ms.contains("packagePart"), "declares packagePart");
        check(ms.contains("quote"), "declares quote");
        check(ms.contains("shortName"), "declares shortName");
        check(ms.contains("string2int"), "declares string2int");
        check(ms.contains("string2long"), "declares string2long");
        check(ms.contains("string2utf"), "declares string2utf");
        check(ms.contains("utf2chars"), "declares utf2chars");
        check(ms.contains("utf2string"), "declares utf2string");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
