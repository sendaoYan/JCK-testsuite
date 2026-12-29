/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.ast.QuantifierNode conformance: hierarchy and declared members via reflection.
 * @run main QuantifierNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class QuantifierNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.ast.QuantifierNode");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.QuantifierNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.StateNode"), "superclass jdk.nashorn.internal.runtime.regexp.joni.ast.StateNode");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("convertToString"), "declares convertToString");
        check(ms.contains("getChild"), "declares getChild");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isAnyCharStar"), "declares isAnyCharStar");
        check(ms.contains("isRepeatInfinite"), "declares isRepeatInfinite");
        check(ms.contains("popularNum"), "declares popularNum");
        check(ms.contains("reduceNestedQuantifier"), "declares reduceNestedQuantifier");
        check(ms.contains("set"), "declares set");
        check(ms.contains("setChild"), "declares setChild");
        check(ms.contains("setQuantifier"), "declares setQuantifier");
        check(ms.contains("setTarget"), "declares setTarget");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PopularQStr"), "declares field PopularQStr");
        check(fs.contains("REDUCE_TABLE"), "declares field REDUCE_TABLE");
        check(fs.contains("REPEAT_INFINITE"), "declares field REPEAT_INFINITE");
        check(fs.contains("ReduceQStr"), "declares field ReduceQStr");
        check(fs.contains("greedy"), "declares field greedy");
        check(fs.contains("headExact"), "declares field headExact");
        check(fs.contains("isRefered"), "declares field isRefered");
        check(fs.contains("lower"), "declares field lower");
        check(fs.contains("nextHeadExact"), "declares field nextHeadExact");
        check(fs.contains("target"), "declares field target");
        check(fs.contains("targetEmptyInfo"), "declares field targetEmptyInfo");
        check(fs.contains("upper"), "declares field upper");
        check(hasCtor(c, "int", "int", "boolean"), "declares ctor(int,int,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
