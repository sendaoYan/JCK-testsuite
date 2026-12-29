/*
 * @test
 * @summary sun.jvm.hotspot.utilities.BitMap conformance: hierarchy and declared members via reflection.
 * @run main BitMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BitMapTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.BitMap");
        check(c.getName().equals("sun.jvm.hotspot.utilities.BitMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("at"), "declares at");
        check(ms.contains("atPut"), "declares atPut");
        check(ms.contains("bitInWord"), "declares bitInWord");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("getNextOneOffset"), "declares getNextOneOffset");
        check(ms.contains("indexFor"), "declares indexFor");
        check(ms.contains("isSame"), "declares isSame");
        check(ms.contains("iterate"), "declares iterate");
        check(ms.contains("setDifference"), "declares setDifference");
        check(ms.contains("setFrom"), "declares setFrom");
        check(ms.contains("setIntersection"), "declares setIntersection");
        check(ms.contains("setUnion"), "declares setUnion");
        check(ms.contains("set_map"), "declares set_map");
        check(ms.contains("set_size"), "declares set_size");
        check(ms.contains("size"), "declares size");
        check(ms.contains("sizeInWords"), "declares sizeInWords");
        check(ms.contains("wordFor"), "declares wordFor");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bitsPerWord"), "declares field bitsPerWord");
        check(fs.contains("bytesPerWord"), "declares field bytesPerWord");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("size"), "declares field size");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
