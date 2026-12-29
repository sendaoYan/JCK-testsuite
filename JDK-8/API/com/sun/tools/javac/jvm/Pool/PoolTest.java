/*
 * @test
 * @summary com.sun.tools.javac.jvm.Pool conformance: hierarchy and declared members via reflection.
 * @run main PoolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PoolTest {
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
        Class<?> c = load("com.sun.tools.javac.jvm.Pool");
        check(c.getName().equals("com.sun.tools.javac.jvm.Pool"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("get"), "declares get");
        check(ms.contains("makePoolValue"), "declares makePoolValue");
        check(ms.contains("numEntries"), "declares numEntries");
        check(ms.contains("put"), "declares put");
        check(ms.contains("reset"), "declares reset");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MAX_ENTRIES"), "declares field MAX_ENTRIES");
        check(fs.contains("MAX_STRING_LENGTH"), "declares field MAX_STRING_LENGTH");
        check(fs.contains("indices"), "declares field indices");
        check(fs.contains("pool"), "declares field pool");
        check(fs.contains("pp"), "declares field pp");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "com.sun.tools.javac.code.Types"), "declares ctor(com.sun.tools.javac.code.Types)");
        check(hasCtor(c, "int", "[Ljava.lang.Object;", "com.sun.tools.javac.code.Types"), "declares ctor(int,[Ljava.lang.Object;,com.sun.tools.javac.code.Types)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
