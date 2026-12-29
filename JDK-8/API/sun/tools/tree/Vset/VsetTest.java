/*
 * @test
 * @summary sun.tools.tree.Vset conformance: hierarchy and declared members via reflection.
 * @run main VsetTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VsetTest {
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
        Class<?> c = load("sun.tools.tree.Vset");
        check(c.getName().equals("sun.tools.tree.Vset"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addDAandJoinDU"), "declares addDAandJoinDU");
        check(ms.contains("addVar"), "declares addVar");
        check(ms.contains("addVarUnassigned"), "declares addVarUnassigned");
        check(ms.contains("clearDeadEnd"), "declares clearDeadEnd");
        check(ms.contains("clearVar"), "declares clearVar");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("firstDAandSecondDU"), "declares firstDAandSecondDU");
        check(ms.contains("growX"), "declares growX");
        check(ms.contains("isDeadEnd"), "declares isDeadEnd");
        check(ms.contains("isReallyDeadEnd"), "declares isReallyDeadEnd");
        check(ms.contains("join"), "declares join");
        check(ms.contains("removeAdditionalVars"), "declares removeAdditionalVars");
        check(ms.contains("testVar"), "declares testVar");
        check(ms.contains("testVarUnassigned"), "declares testVarUnassigned");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("varLimit"), "declares varLimit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEAD_END"), "declares field DEAD_END");
        check(fs.contains("VBITS"), "declares field VBITS");
        check(fs.contains("emptyX"), "declares field emptyX");
        check(fs.contains("fullX"), "declares field fullX");
        check(fs.contains("uset"), "declares field uset");
        check(fs.contains("vset"), "declares field vset");
        check(fs.contains("x"), "declares field x");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "long", "long", "[J"), "declares ctor(long,long,[J)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
