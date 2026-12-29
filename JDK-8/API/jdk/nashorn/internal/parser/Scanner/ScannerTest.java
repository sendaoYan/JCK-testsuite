/*
 * @test
 * @summary jdk.nashorn.internal.parser.Scanner conformance: hierarchy and declared members via reflection.
 * @run main ScannerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScannerTest {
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
        Class<?> c = load("jdk.nashorn.internal.parser.Scanner");
        check(c.getName().equals("jdk.nashorn.internal.parser.Scanner"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("atEOF"), "declares atEOF");
        check(ms.contains("charAt"), "declares charAt");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("restoreState"), "declares restoreState");
        check(ms.contains("saveState"), "declares saveState");
        check(ms.contains("skip"), "declares skip");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ch0"), "declares field ch0");
        check(fs.contains("ch1"), "declares field ch1");
        check(fs.contains("ch2"), "declares field ch2");
        check(fs.contains("ch3"), "declares field ch3");
        check(fs.contains("content"), "declares field content");
        check(fs.contains("limit"), "declares field limit");
        check(fs.contains("line"), "declares field line");
        check(fs.contains("position"), "declares field position");
        check(hasCtor(c, "[C", "int", "int", "int"), "declares ctor([C,int,int,int)");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "jdk.nashorn.internal.parser.Scanner", "jdk.nashorn.internal.parser.Scanner$State"), "declares ctor(jdk.nashorn.internal.parser.Scanner,jdk.nashorn.internal.parser.Scanner$State)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
