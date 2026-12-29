/*
 * @test
 * @summary jdk.nashorn.internal.ir.IfNode conformance: hierarchy and declared members via reflection.
 * @run main IfNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IfNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.IfNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.IfNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Statement"), "superclass jdk.nashorn.internal.ir.Statement");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.JoinPredecessor"), "implements jdk.nashorn.internal.ir.JoinPredecessor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getFail"), "declares getFail");
        check(ms.contains("getLocalVariableConversion"), "declares getLocalVariableConversion");
        check(ms.contains("getPass"), "declares getPass");
        check(ms.contains("getTest"), "declares getTest");
        check(ms.contains("isTerminal"), "declares isTerminal");
        check(ms.contains("setFail"), "declares setFail");
        check(ms.contains("setLocalVariableConversion"), "declares setLocalVariableConversion");
        check(ms.contains("setPass"), "declares setPass");
        check(ms.contains("setTest"), "declares setTest");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("conversion"), "declares field conversion");
        check(fs.contains("fail"), "declares field fail");
        check(fs.contains("pass"), "declares field pass");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("test"), "declares field test");
        check(hasCtor(c, "int", "long", "int", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.Block", "jdk.nashorn.internal.ir.Block"), "declares ctor(int,long,int,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.Block,jdk.nashorn.internal.ir.Block)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.IfNode", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.Block", "jdk.nashorn.internal.ir.Block", "jdk.nashorn.internal.ir.LocalVariableConversion"), "declares ctor(jdk.nashorn.internal.ir.IfNode,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.Block,jdk.nashorn.internal.ir.Block,jdk.nashorn.internal.ir.LocalVariableConversion)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
