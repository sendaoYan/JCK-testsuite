/*
 * @test
 * @summary sun.jvm.hotspot.oops.ObjectHeap conformance: hierarchy and declared members via reflection.
 * @run main ObjectHeapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectHeapTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.ObjectHeap");
        check(c.getName().equals("sun.jvm.hotspot.oops.ObjectHeap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addLiveRegions"), "declares addLiveRegions");
        check(ms.contains("collectLiveRegions"), "declares collectLiveRegions");
        check(ms.contains("equal"), "declares equal");
        check(ms.contains("getBoolArrayKlassObj"), "declares getBoolArrayKlassObj");
        check(ms.contains("getBooleanSize"), "declares getBooleanSize");
        check(ms.contains("getByteArrayKlassObj"), "declares getByteArrayKlassObj");
        check(ms.contains("getByteSize"), "declares getByteSize");
        check(ms.contains("getCharArrayKlassObj"), "declares getCharArrayKlassObj");
        check(ms.contains("getCharSize"), "declares getCharSize");
        check(ms.contains("getDoubleArrayKlassObj"), "declares getDoubleArrayKlassObj");
        check(ms.contains("getDoubleSize"), "declares getDoubleSize");
        check(ms.contains("getFloatSize"), "declares getFloatSize");
        check(ms.contains("getIntArrayKlassObj"), "declares getIntArrayKlassObj");
        check(ms.contains("getIntSize"), "declares getIntSize");
        check(ms.contains("getLongArrayKlassObj"), "declares getLongArrayKlassObj");
        check(ms.contains("getLongSize"), "declares getLongSize");
        check(ms.contains("getOopSize"), "declares getOopSize");
        check(ms.contains("getShortArrayKlassObj"), "declares getShortArrayKlassObj");
        check(ms.contains("getShortSize"), "declares getShortSize");
        check(ms.contains("getSingleArrayKlassObj"), "declares getSingleArrayKlassObj");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isValidMethod"), "declares isValidMethod");
        check(ms.contains("iterate"), "declares iterate");
        check(ms.contains("iterateExact"), "declares iterateExact");
        check(ms.contains("iterateLiveRegions"), "declares iterateLiveRegions");
        check(ms.contains("iterateObjectsOfKlass"), "declares iterateObjectsOfKlass");
        check(ms.contains("iterateRaw"), "declares iterateRaw");
        check(ms.contains("iterateSubtypes"), "declares iterateSubtypes");
        check(ms.contains("newOop"), "declares newOop");
        check(ms.contains("print"), "declares print");
        check(ms.contains("sortLiveRegions"), "declares sortLiveRegions");
        check(ms.contains("typeArrayKlassObj"), "declares typeArrayKlassObj");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("boolArrayKlassHandle"), "declares field boolArrayKlassHandle");
        check(fs.contains("boolArrayKlassObj"), "declares field boolArrayKlassObj");
        check(fs.contains("booleanSize"), "declares field booleanSize");
        check(fs.contains("byteArrayKlassHandle"), "declares field byteArrayKlassHandle");
        check(fs.contains("byteArrayKlassObj"), "declares field byteArrayKlassObj");
        check(fs.contains("byteSize"), "declares field byteSize");
        check(fs.contains("charArrayKlassHandle"), "declares field charArrayKlassHandle");
        check(fs.contains("charArrayKlassObj"), "declares field charArrayKlassObj");
        check(fs.contains("charSize"), "declares field charSize");
        check(fs.contains("doubleArrayKlassHandle"), "declares field doubleArrayKlassHandle");
        check(fs.contains("doubleArrayKlassObj"), "declares field doubleArrayKlassObj");
        check(fs.contains("doubleSize"), "declares field doubleSize");
        check(fs.contains("floatSize"), "declares field floatSize");
        check(fs.contains("intArrayKlassHandle"), "declares field intArrayKlassHandle");
        check(fs.contains("intArrayKlassObj"), "declares field intArrayKlassObj");
        check(fs.contains("intSize"), "declares field intSize");
        check(fs.contains("longArrayKlassHandle"), "declares field longArrayKlassHandle");
        check(fs.contains("longArrayKlassObj"), "declares field longArrayKlassObj");
        check(fs.contains("longSize"), "declares field longSize");
        check(fs.contains("oopSize"), "declares field oopSize");
        check(fs.contains("shortArrayKlassHandle"), "declares field shortArrayKlassHandle");
        check(fs.contains("shortArrayKlassObj"), "declares field shortArrayKlassObj");
        check(fs.contains("shortSize"), "declares field shortSize");
        check(fs.contains("singleArrayKlassHandle"), "declares field singleArrayKlassHandle");
        check(fs.contains("singleArrayKlassObj"), "declares field singleArrayKlassObj");
        check(hasCtor(c, "sun.jvm.hotspot.types.TypeDataBase"), "declares ctor(sun.jvm.hotspot.types.TypeDataBase)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
