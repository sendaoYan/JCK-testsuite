/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.Multiplicity conformance: hierarchy and declared members via reflection.
 * @run main MultiplicityTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MultiplicityTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.Multiplicity");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.Multiplicity"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("choice"), "declares choice");
        check(ms.contains("create"), "declares create");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getMaxString"), "declares getMaxString");
        check(ms.contains("group"), "declares group");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("includes"), "declares includes");
        check(ms.contains("isAtMostOnce"), "declares isAtMostOnce");
        check(ms.contains("isOptional"), "declares isOptional");
        check(ms.contains("isUnique"), "declares isUnique");
        check(ms.contains("isZero"), "declares isZero");
        check(ms.contains("makeOptional"), "declares makeOptional");
        check(ms.contains("makeRepeated"), "declares makeRepeated");
        check(ms.contains("multiply"), "declares multiply");
        check(ms.contains("oneOrMore"), "declares oneOrMore");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ONE"), "declares field ONE");
        check(fs.contains("OPTIONAL"), "declares field OPTIONAL");
        check(fs.contains("PLUS"), "declares field PLUS");
        check(fs.contains("STAR"), "declares field STAR");
        check(fs.contains("ZERO"), "declares field ZERO");
        check(fs.contains("max"), "declares field max");
        check(fs.contains("min"), "declares field min");
        check(hasCtor(c, "int", "int"), "declares ctor(int,int)");
        check(hasCtor(c, "int", "java.lang.Integer"), "declares ctor(int,java.lang.Integer)");
        check(hasCtor(c, "java.math.BigInteger", "java.math.BigInteger"), "declares ctor(java.math.BigInteger,java.math.BigInteger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
