/*
 * @test
 * @summary sun.jvm.hotspot.gc_implementation.g1.G1CollectedHeap conformance: hierarchy and declared members via reflection.
 * @run main G1CollectedHeapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class G1CollectedHeapTest {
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
        Class<?> c = load("sun.jvm.hotspot.gc_implementation.g1.G1CollectedHeap");
        check(c.getName().equals("sun.jvm.hotspot.gc_implementation.g1.G1CollectedHeap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.memory.SharedHeap"), "superclass sun.jvm.hotspot.memory.SharedHeap");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allocator"), "declares allocator");
        check(ms.contains("capacity"), "declares capacity");
        check(ms.contains("g1mm"), "declares g1mm");
        check(ms.contains("heapRegionIterate"), "declares heapRegionIterate");
        check(ms.contains("heapRegionIterator"), "declares heapRegionIterator");
        check(ms.contains("hrm"), "declares hrm");
        check(ms.contains("humongousSet"), "declares humongousSet");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("kind"), "declares kind");
        check(ms.contains("n_regions"), "declares n_regions");
        check(ms.contains("oldSet"), "declares oldSet");
        check(ms.contains("used"), "declares used");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("g1Allocator"), "declares field g1Allocator");
        check(fs.contains("g1ReservedFieldOffset"), "declares field g1ReservedFieldOffset");
        check(fs.contains("g1mmField"), "declares field g1mmField");
        check(fs.contains("hrmFieldOffset"), "declares field hrmFieldOffset");
        check(fs.contains("humongousSetFieldOffset"), "declares field humongousSetFieldOffset");
        check(fs.contains("oldSetFieldOffset"), "declares field oldSetFieldOffset");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
