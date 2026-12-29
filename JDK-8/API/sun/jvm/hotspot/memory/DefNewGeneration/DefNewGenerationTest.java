/*
 * @test
 * @summary sun.jvm.hotspot.memory.DefNewGeneration conformance: hierarchy and declared members via reflection.
 * @run main DefNewGenerationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DefNewGenerationTest {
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
        Class<?> c = load("sun.jvm.hotspot.memory.DefNewGeneration");
        check(c.getName().equals("sun.jvm.hotspot.memory.DefNewGeneration"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.memory.Generation"), "superclass sun.jvm.hotspot.memory.Generation");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("capacity"), "declares capacity");
        check(ms.contains("contiguousAvailable"), "declares contiguousAvailable");
        check(ms.contains("eden"), "declares eden");
        check(ms.contains("free"), "declares free");
        check(ms.contains("from"), "declares from");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("kind"), "declares kind");
        check(ms.contains("name"), "declares name");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("spaceIterate"), "declares spaceIterate");
        check(ms.contains("to"), "declares to");
        check(ms.contains("used"), "declares used");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("edenSpaceField"), "declares field edenSpaceField");
        check(fs.contains("fromSpaceField"), "declares field fromSpaceField");
        check(fs.contains("toSpaceField"), "declares field toSpaceField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
