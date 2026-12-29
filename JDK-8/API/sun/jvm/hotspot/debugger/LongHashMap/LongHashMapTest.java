/*
 * @test
 * @summary sun.jvm.hotspot.debugger.LongHashMap conformance: hierarchy and declared members via reflection.
 * @run main LongHashMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LongHashMapTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.LongHashMap");
        check(c.getName().equals("sun.jvm.hotspot.debugger.LongHashMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("capacity"), "declares capacity");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("containsKey"), "declares containsKey");
        check(ms.contains("containsValue"), "declares containsValue");
        check(ms.contains("eq"), "declares eq");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getEntry"), "declares getEntry");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("loadFactor"), "declares loadFactor");
        check(ms.contains("newEntry"), "declares newEntry");
        check(ms.contains("put"), "declares put");
        check(ms.contains("rehash"), "declares rehash");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("removeEntry"), "declares removeEntry");
        check(ms.contains("removeEntryForKey"), "declares removeEntryForKey");
        check(ms.contains("size"), "declares size");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("loadFactor"), "declares field loadFactor");
        check(fs.contains("modCount"), "declares field modCount");
        check(fs.contains("size"), "declares field size");
        check(fs.contains("table"), "declares field table");
        check(fs.contains("threshold"), "declares field threshold");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "int"), "declares ctor(int)");
        check(hasCtor(c, "int", "float"), "declares ctor(int,float)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
