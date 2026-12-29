/*
 * @test
 * @summary sun.jvm.hotspot.oops.ConstantPoolCacheEntry conformance: hierarchy and declared members via reflection.
 * @run main ConstantPoolCacheEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConstantPoolCacheEntryTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.ConstantPoolCacheEntry");
        check(c.getName().equals("sun.jvm.hotspot.oops.ConstantPoolCacheEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getConstantPoolIndex"), "declares getConstantPoolIndex");
        check(ms.contains("getF1"), "declares getF1");
        check(ms.contains("getF2"), "declares getF2");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getIndices"), "declares getIndices");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("iterateFields"), "declares iterateFields");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseOffset"), "declares field baseOffset");
        check(fs.contains("cp"), "declares field cp");
        check(fs.contains("f1"), "declares field f1");
        check(fs.contains("f1FieldName"), "declares field f1FieldName");
        check(fs.contains("f2"), "declares field f2");
        check(fs.contains("f2FieldName"), "declares field f2FieldName");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("flagsFieldName"), "declares field flagsFieldName");
        check(fs.contains("indices"), "declares field indices");
        check(fs.contains("offset"), "declares field offset");
        check(fs.contains("size"), "declares field size");
        check(hasCtor(c, "sun.jvm.hotspot.oops.ConstantPoolCache", "int"), "declares ctor(sun.jvm.hotspot.oops.ConstantPoolCache,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
