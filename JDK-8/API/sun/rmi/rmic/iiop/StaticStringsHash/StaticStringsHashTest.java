/*
 * @test
 * @summary sun.rmi.rmic.iiop.StaticStringsHash conformance: hierarchy and declared members via reflection.
 * @run main StaticStringsHashTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StaticStringsHashTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.StaticStringsHash");
        check(c.getName().equals("sun.rmi.rmic.iiop.StaticStringsHash"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addKey"), "declares addKey");
        check(ms.contains("findUnusedKey"), "declares findUnusedKey");
        check(ms.contains("getKey"), "declares getKey");
        check(ms.contains("getKeys"), "declares getKeys");
        check(ms.contains("main"), "declares main");
        check(ms.contains("resetKeys"), "declares resetKeys");
        check(ms.contains("setMinStringLength"), "declares setMinStringLength");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CHAR_AT"), "declares field CHAR_AT");
        check(fs.contains("CHAR_AT_MAX_CHARS"), "declares field CHAR_AT_MAX_CHARS");
        check(fs.contains("CHAR_AT_MAX_LINES"), "declares field CHAR_AT_MAX_LINES");
        check(fs.contains("HASH_CODE"), "declares field HASH_CODE");
        check(fs.contains("LENGTH"), "declares field LENGTH");
        check(fs.contains("bucketCount"), "declares field bucketCount");
        check(fs.contains("bucketSizes"), "declares field bucketSizes");
        check(fs.contains("buckets"), "declares field buckets");
        check(fs.contains("charAt"), "declares field charAt");
        check(fs.contains("keyKind"), "declares field keyKind");
        check(fs.contains("keys"), "declares field keys");
        check(fs.contains("length"), "declares field length");
        check(fs.contains("maxDepth"), "declares field maxDepth");
        check(fs.contains("method"), "declares field method");
        check(fs.contains("minStringLength"), "declares field minStringLength");
        check(fs.contains("strings"), "declares field strings");
        check(fs.contains("tempKeys"), "declares field tempKeys");
        check(hasCtor(c, "[Ljava.lang.String;"), "declares ctor([Ljava.lang.String;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
