/*
 * @test
 * @summary jdk.nashorn.internal.ir.debug.PrintVisitor conformance: hierarchy and declared members via reflection.
 * @run main PrintVisitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PrintVisitorTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.debug.PrintVisitor");
        check(c.getName().equals("jdk.nashorn.internal.ir.debug.PrintVisitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.visitor.SimpleNodeVisitor"), "superclass jdk.nashorn.internal.ir.visitor.SimpleNodeVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("enterBinaryNode"), "declares enterBinaryNode");
        check(ms.contains("enterBlock"), "declares enterBlock");
        check(ms.contains("enterBlockStatement"), "declares enterBlockStatement");
        check(ms.contains("enterBreakNode"), "declares enterBreakNode");
        check(ms.contains("enterContinueNode"), "declares enterContinueNode");
        check(ms.contains("enterDefault"), "declares enterDefault");
        check(ms.contains("enterExpressionStatement"), "declares enterExpressionStatement");
        check(ms.contains("enterForNode"), "declares enterForNode");
        check(ms.contains("enterFunctionNode"), "declares enterFunctionNode");
        check(ms.contains("enterIdentNode"), "declares enterIdentNode");
        check(ms.contains("enterIfNode"), "declares enterIfNode");
        check(ms.contains("enterJoinPredecessorExpression"), "declares enterJoinPredecessorExpression");
        check(ms.contains("enterLabelNode"), "declares enterLabelNode");
        check(ms.contains("enterSplitNode"), "declares enterSplitNode");
        check(ms.contains("enterSwitchNode"), "declares enterSwitchNode");
        check(ms.contains("enterThrowNode"), "declares enterThrowNode");
        check(ms.contains("enterTryNode"), "declares enterTryNode");
        check(ms.contains("enterUnaryNode"), "declares enterUnaryNode");
        check(ms.contains("enterVarNode"), "declares enterVarNode");
        check(ms.contains("enterWhileNode"), "declares enterWhileNode");
        check(ms.contains("enterWithNode"), "declares enterWithNode");
        check(ms.contains("indent"), "declares indent");
        check(ms.contains("leaveSplitNode"), "declares leaveSplitNode");
        check(ms.contains("printLocalVariableConversion"), "declares printLocalVariableConversion");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EOLN"), "declares field EOLN");
        check(fs.contains("TABWIDTH"), "declares field TABWIDTH");
        check(fs.contains("indent"), "declares field indent");
        check(fs.contains("lastLineNumber"), "declares field lastLineNumber");
        check(fs.contains("printLineNumbers"), "declares field printLineNumbers");
        check(fs.contains("printTypes"), "declares field printTypes");
        check(fs.contains("sb"), "declares field sb");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "boolean", "boolean"), "declares ctor(boolean,boolean)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.Node"), "declares ctor(jdk.nashorn.internal.ir.Node)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.Node", "boolean", "boolean"), "declares ctor(jdk.nashorn.internal.ir.Node,boolean,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
