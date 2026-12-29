/*
 * @test
 * @summary sun.jvm.hotspot.memory.MemRegion conformance: hierarchy and declared members via reflection.
 * @run main MemRegionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MemRegionTest {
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
        Class<?> c = load("sun.jvm.hotspot.memory.MemRegion");
        check(c.getName().equals("sun.jvm.hotspot.memory.MemRegion"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Cloneable"), "implements java.lang.Cloneable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("byteSize"), "declares byteSize");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("end"), "declares end");
        check(ms.contains("endAsOopHandle"), "declares endAsOopHandle");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("intersection"), "declares intersection");
        check(ms.contains("setEnd"), "declares setEnd");
        check(ms.contains("setStart"), "declares setStart");
        check(ms.contains("setWordSize"), "declares setWordSize");
        check(ms.contains("start"), "declares start");
        check(ms.contains("startAsOopHandle"), "declares startAsOopHandle");
        check(ms.contains("union"), "declares union");
        check(ms.contains("wordSize"), "declares wordSize");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("byteSize"), "declares field byteSize");
        check(fs.contains("start"), "declares field start");
        check(fs.contains("startField"), "declares field startField");
        check(fs.contains("wordSizeField"), "declares field wordSizeField");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "long"), "declares ctor(sun.jvm.hotspot.debugger.Address,long)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
