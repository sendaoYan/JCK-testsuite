/*
 * @test
 * @summary sun.jvm.hotspot.memory.CompactibleFreeListSpace conformance: hierarchy and declared members via reflection.
 * @run main CompactibleFreeListSpaceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompactibleFreeListSpaceTest {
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
        Class<?> c = load("sun.jvm.hotspot.memory.CompactibleFreeListSpace");
        check(c.getName().equals("sun.jvm.hotspot.memory.CompactibleFreeListSpace"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.memory.CompactibleSpace"), "superclass sun.jvm.hotspot.memory.CompactibleSpace");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("adjustObjectSizeInBytes"), "declares adjustObjectSizeInBytes");
        check(ms.contains("collector"), "declares collector");
        check(ms.contains("free"), "declares free");
        check(ms.contains("free0"), "declares free0");
        check(ms.contains("getLiveRegions"), "declares getLiveRegions");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("numQuanta"), "declares numQuanta");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("skipBlockSizeUsingPrintezisBits"), "declares skipBlockSizeUsingPrintezisBits");
        check(ms.contains("used"), "declares used");
        check(ms.contains("used0"), "declares used0");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IndexSetSize"), "declares field IndexSetSize");
        check(fs.contains("IndexSetStart"), "declares field IndexSetStart");
        check(fs.contains("IndexSetStride"), "declares field IndexSetStride");
        check(fs.contains("MinChunkSizeInBytes"), "declares field MinChunkSizeInBytes");
        check(fs.contains("collectorField"), "declares field collectorField");
        check(fs.contains("dictionaryField"), "declares field dictionaryField");
        check(fs.contains("heapWordSize"), "declares field heapWordSize");
        check(fs.contains("indexedFreeListField"), "declares field indexedFreeListField");
        check(fs.contains("smallLinearAllocBlockFieldOffset"), "declares field smallLinearAllocBlockFieldOffset");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
