/*
 * @test
 * @summary jdk.nashorn.internal.ir.TryNode conformance: hierarchy and declared members via reflection.
 * @run main TryNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TryNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.TryNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.TryNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.LexicalContextStatement"), "superclass jdk.nashorn.internal.ir.LexicalContextStatement");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.JoinPredecessor"), "implements jdk.nashorn.internal.ir.JoinPredecessor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("checkInlinedFinallies"), "declares checkInlinedFinallies");
        check(ms.contains("ensureUniqueLabels"), "declares ensureUniqueLabels");
        check(ms.contains("getBody"), "declares getBody");
        check(ms.contains("getCatchBlocks"), "declares getCatchBlocks");
        check(ms.contains("getCatchNodeFromBlock"), "declares getCatchNodeFromBlock");
        check(ms.contains("getCatches"), "declares getCatches");
        check(ms.contains("getException"), "declares getException");
        check(ms.contains("getFinallyBody"), "declares getFinallyBody");
        check(ms.contains("getInlinedFinallies"), "declares getInlinedFinallies");
        check(ms.contains("getInlinedFinally"), "declares getInlinedFinally");
        check(ms.contains("getInlinedFinallyLabelNode"), "declares getInlinedFinallyLabelNode");
        check(ms.contains("getLabelledInlinedFinallyBlock"), "declares getLabelledInlinedFinallyBlock");
        check(ms.contains("getLocalVariableConversion"), "declares getLocalVariableConversion");
        check(ms.contains("isTerminal"), "declares isTerminal");
        check(ms.contains("setBody"), "declares setBody");
        check(ms.contains("setCatchBlocks"), "declares setCatchBlocks");
        check(ms.contains("setException"), "declares setException");
        check(ms.contains("setFinallyBody"), "declares setFinallyBody");
        check(ms.contains("setInlinedFinallies"), "declares setInlinedFinallies");
        check(ms.contains("setLocalVariableConversion"), "declares setLocalVariableConversion");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("body"), "declares field body");
        check(fs.contains("catchBlocks"), "declares field catchBlocks");
        check(fs.contains("conversion"), "declares field conversion");
        check(fs.contains("exception"), "declares field exception");
        check(fs.contains("finallyBody"), "declares field finallyBody");
        check(fs.contains("inlinedFinallies"), "declares field inlinedFinallies");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "int", "long", "int", "jdk.nashorn.internal.ir.Block", "java.util.List", "jdk.nashorn.internal.ir.Block"), "declares ctor(int,long,int,jdk.nashorn.internal.ir.Block,java.util.List,jdk.nashorn.internal.ir.Block)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.TryNode", "jdk.nashorn.internal.ir.Block", "java.util.List", "jdk.nashorn.internal.ir.Block", "jdk.nashorn.internal.ir.LocalVariableConversion", "java.util.List", "jdk.nashorn.internal.ir.Symbol"), "declares ctor(jdk.nashorn.internal.ir.TryNode,jdk.nashorn.internal.ir.Block,java.util.List,jdk.nashorn.internal.ir.Block,jdk.nashorn.internal.ir.LocalVariableConversion,java.util.List,jdk.nashorn.internal.ir.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
