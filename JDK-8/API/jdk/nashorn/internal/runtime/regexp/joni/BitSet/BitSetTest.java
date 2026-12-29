/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.BitSet conformance: hierarchy and declared members via reflection.
 * @run main BitSetTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BitSetTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.BitSet");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.BitSet"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("and"), "declares and");
        check(ms.contains("at"), "declares at");
        check(ms.contains("bit"), "declares bit");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("invert"), "declares invert");
        check(ms.contains("invertTo"), "declares invertTo");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("log2"), "declares log2");
        check(ms.contains("numOn"), "declares numOn");
        check(ms.contains("or"), "declares or");
        check(ms.contains("set"), "declares set");
        check(ms.contains("setRange"), "declares setRange");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BITSET_SIZE"), "declares field BITSET_SIZE");
        check(fs.contains("BITS_IN_ROOM"), "declares field BITS_IN_ROOM");
        check(fs.contains("BITS_PER_BYTE"), "declares field BITS_PER_BYTE");
        check(fs.contains("BITS_TO_STRING_WRAP"), "declares field BITS_TO_STRING_WRAP");
        check(fs.contains("ROOM_SHIFT"), "declares field ROOM_SHIFT");
        check(fs.contains("SINGLE_BYTE_SIZE"), "declares field SINGLE_BYTE_SIZE");
        check(fs.contains("bits"), "declares field bits");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
