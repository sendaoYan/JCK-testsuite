/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.CodeRangeBuffer conformance: hierarchy and declared members via reflection.
 * @run main CodeRangeBufferTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CodeRangeBufferTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.CodeRangeBuffer");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.CodeRangeBuffer"), "binary name");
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
        check(ms.contains("addAllMultiByteRange"), "declares addAllMultiByteRange");
        check(ms.contains("addCodeRange"), "declares addCodeRange");
        check(ms.contains("addCodeRangeToBuff"), "declares addCodeRangeToBuff");
        check(ms.contains("andCodeRange1"), "declares andCodeRange1");
        check(ms.contains("andCodeRangeBuff"), "declares andCodeRangeBuff");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("ensureSize"), "declares ensureSize");
        check(ms.contains("expand"), "declares expand");
        check(ms.contains("isInCodeRange"), "declares isInCodeRange");
        check(ms.contains("moveLeft"), "declares moveLeft");
        check(ms.contains("moveLeftAndReduce"), "declares moveLeftAndReduce");
        check(ms.contains("moveRight"), "declares moveRight");
        check(ms.contains("notCodeRangeBuff"), "declares notCodeRangeBuff");
        check(ms.contains("orCodeRangeBuff"), "declares orCodeRangeBuff");
        check(ms.contains("rangeNumToString"), "declares rangeNumToString");
        check(ms.contains("setAllMultiByteRange"), "declares setAllMultiByteRange");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("writeCodePoint"), "declares writeCodePoint");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALL_MULTI_BYTE_RANGE"), "declares field ALL_MULTI_BYTE_RANGE");
        check(fs.contains("INIT_MULTI_BYTE_RANGE_SIZE"), "declares field INIT_MULTI_BYTE_RANGE_SIZE");
        check(fs.contains("p"), "declares field p");
        check(fs.contains("used"), "declares field used");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.regexp.joni.CodeRangeBuffer"), "declares ctor(jdk.nashorn.internal.runtime.regexp.joni.CodeRangeBuffer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
