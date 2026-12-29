/*
 * @test
 * @summary jdk.nashorn.internal.ir.ForNode conformance: hierarchy and declared members via reflection.
 * @run main ForNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ForNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.ForNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.ForNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.LoopNode"), "superclass jdk.nashorn.internal.ir.LoopNode");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("ensureUniqueLabels"), "declares ensureUniqueLabels");
        check(ms.contains("getBody"), "declares getBody");
        check(ms.contains("getInit"), "declares getInit");
        check(ms.contains("getIterator"), "declares getIterator");
        check(ms.contains("getModify"), "declares getModify");
        check(ms.contains("hasGoto"), "declares hasGoto");
        check(ms.contains("hasPerIterationScope"), "declares hasPerIterationScope");
        check(ms.contains("isForEach"), "declares isForEach");
        check(ms.contains("isForIn"), "declares isForIn");
        check(ms.contains("mustEnter"), "declares mustEnter");
        check(ms.contains("setBody"), "declares setBody");
        check(ms.contains("setControlFlowEscapes"), "declares setControlFlowEscapes");
        check(ms.contains("setFlags"), "declares setFlags");
        check(ms.contains("setInit"), "declares setInit");
        check(ms.contains("setIsForEach"), "declares setIsForEach");
        check(ms.contains("setIsForIn"), "declares setIsForIn");
        check(ms.contains("setIterator"), "declares setIterator");
        check(ms.contains("setLocalVariableConversionChanged"), "declares setLocalVariableConversionChanged");
        check(ms.contains("setModify"), "declares setModify");
        check(ms.contains("setPerIterationScope"), "declares setPerIterationScope");
        check(ms.contains("setTest"), "declares setTest");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IS_FOR_EACH"), "declares field IS_FOR_EACH");
        check(fs.contains("IS_FOR_IN"), "declares field IS_FOR_IN");
        check(fs.contains("PER_ITERATION_SCOPE"), "declares field PER_ITERATION_SCOPE");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("init"), "declares field init");
        check(fs.contains("iterator"), "declares field iterator");
        check(fs.contains("modify"), "declares field modify");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "int", "long", "int", "jdk.nashorn.internal.ir.Block", "int"), "declares ctor(int,long,int,jdk.nashorn.internal.ir.Block,int)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.ForNode", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.JoinPredecessorExpression", "jdk.nashorn.internal.ir.Block", "jdk.nashorn.internal.ir.JoinPredecessorExpression", "int", "boolean", "jdk.nashorn.internal.ir.LocalVariableConversion", "jdk.nashorn.internal.ir.Symbol"), "declares ctor(jdk.nashorn.internal.ir.ForNode,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.JoinPredecessorExpression,jdk.nashorn.internal.ir.Block,jdk.nashorn.internal.ir.JoinPredecessorExpression,int,boolean,jdk.nashorn.internal.ir.LocalVariableConversion,jdk.nashorn.internal.ir.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
