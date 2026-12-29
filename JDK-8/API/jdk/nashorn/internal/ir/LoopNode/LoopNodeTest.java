/*
 * @test
 * @summary jdk.nashorn.internal.ir.LoopNode conformance: hierarchy and declared members via reflection.
 * @run main LoopNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LoopNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.LoopNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.LoopNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.BreakableStatement"), "superclass jdk.nashorn.internal.ir.BreakableStatement");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("controlFlowEscapes"), "declares controlFlowEscapes");
        check(ms.contains("ensureUniqueLabels"), "declares ensureUniqueLabels");
        check(ms.contains("getBody"), "declares getBody");
        check(ms.contains("getContinueLabel"), "declares getContinueLabel");
        check(ms.contains("getLabels"), "declares getLabels");
        check(ms.contains("getTest"), "declares getTest");
        check(ms.contains("hasPerIterationScope"), "declares hasPerIterationScope");
        check(ms.contains("isLoop"), "declares isLoop");
        check(ms.contains("isTerminal"), "declares isTerminal");
        check(ms.contains("mustEnter"), "declares mustEnter");
        check(ms.contains("setBody"), "declares setBody");
        check(ms.contains("setControlFlowEscapes"), "declares setControlFlowEscapes");
        check(ms.contains("setTest"), "declares setTest");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("body"), "declares field body");
        check(fs.contains("continueLabel"), "declares field continueLabel");
        check(fs.contains("controlFlowEscapes"), "declares field controlFlowEscapes");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("test"), "declares field test");
        check(hasCtor(c, "int", "long", "int", "jdk.nashorn.internal.ir.Block", "boolean"), "declares ctor(int,long,int,jdk.nashorn.internal.ir.Block,boolean)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.LoopNode", "jdk.nashorn.internal.ir.JoinPredecessorExpression", "jdk.nashorn.internal.ir.Block", "boolean", "jdk.nashorn.internal.ir.LocalVariableConversion"), "declares ctor(jdk.nashorn.internal.ir.LoopNode,jdk.nashorn.internal.ir.JoinPredecessorExpression,jdk.nashorn.internal.ir.Block,boolean,jdk.nashorn.internal.ir.LocalVariableConversion)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
