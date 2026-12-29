/*
 * @test
 * @summary jdk.nashorn.internal.ir.visitor.NodeVisitor conformance: hierarchy and declared members via reflection.
 * @run main NodeVisitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NodeVisitorTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.visitor.NodeVisitor");
        check(c.getName().equals("jdk.nashorn.internal.ir.visitor.NodeVisitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("enterAccessNode"), "declares enterAccessNode");
        check(ms.contains("enterBinaryNode"), "declares enterBinaryNode");
        check(ms.contains("enterBlock"), "declares enterBlock");
        check(ms.contains("enterBlockStatement"), "declares enterBlockStatement");
        check(ms.contains("enterBreakNode"), "declares enterBreakNode");
        check(ms.contains("enterCallNode"), "declares enterCallNode");
        check(ms.contains("enterCaseNode"), "declares enterCaseNode");
        check(ms.contains("enterCatchNode"), "declares enterCatchNode");
        check(ms.contains("enterContinueNode"), "declares enterContinueNode");
        check(ms.contains("enterDefault"), "declares enterDefault");
        check(ms.contains("enterEmptyNode"), "declares enterEmptyNode");
        check(ms.contains("enterExpressionStatement"), "declares enterExpressionStatement");
        check(ms.contains("enterForNode"), "declares enterForNode");
        check(ms.contains("enterFunctionNode"), "declares enterFunctionNode");
        check(ms.contains("enterGetSplitState"), "declares enterGetSplitState");
        check(ms.contains("enterIdentNode"), "declares enterIdentNode");
        check(ms.contains("enterIfNode"), "declares enterIfNode");
        check(ms.contains("enterIndexNode"), "declares enterIndexNode");
        check(ms.contains("enterJoinPredecessorExpression"), "declares enterJoinPredecessorExpression");
        check(ms.contains("enterJumpToInlinedFinally"), "declares enterJumpToInlinedFinally");
        check(ms.contains("enterLabelNode"), "declares enterLabelNode");
        check(ms.contains("enterLiteralNode"), "declares enterLiteralNode");
        check(ms.contains("enterObjectNode"), "declares enterObjectNode");
        check(ms.contains("enterPropertyNode"), "declares enterPropertyNode");
        check(ms.contains("enterReturnNode"), "declares enterReturnNode");
        check(ms.contains("enterRuntimeNode"), "declares enterRuntimeNode");
        check(ms.contains("enterSetSplitState"), "declares enterSetSplitState");
        check(ms.contains("enterSplitNode"), "declares enterSplitNode");
        check(ms.contains("enterSplitReturn"), "declares enterSplitReturn");
        check(ms.contains("enterSwitchNode"), "declares enterSwitchNode");
        check(ms.contains("enterTernaryNode"), "declares enterTernaryNode");
        check(ms.contains("enterThrowNode"), "declares enterThrowNode");
        check(ms.contains("enterTryNode"), "declares enterTryNode");
        check(ms.contains("enterUnaryNode"), "declares enterUnaryNode");
        check(ms.contains("enterVarNode"), "declares enterVarNode");
        check(ms.contains("enterWhileNode"), "declares enterWhileNode");
        check(ms.contains("enterWithNode"), "declares enterWithNode");
        check(ms.contains("getLexicalContext"), "declares getLexicalContext");
        check(ms.contains("leaveAccessNode"), "declares leaveAccessNode");
        check(ms.contains("leaveBinaryNode"), "declares leaveBinaryNode");
        check(ms.contains("leaveBlock"), "declares leaveBlock");
        check(ms.contains("leaveBlockStatement"), "declares leaveBlockStatement");
        check(ms.contains("leaveBreakNode"), "declares leaveBreakNode");
        check(ms.contains("leaveCallNode"), "declares leaveCallNode");
        check(ms.contains("leaveCaseNode"), "declares leaveCaseNode");
        check(ms.contains("leaveCatchNode"), "declares leaveCatchNode");
        check(ms.contains("leaveContinueNode"), "declares leaveContinueNode");
        check(ms.contains("leaveDefault"), "declares leaveDefault");
        check(ms.contains("leaveEmptyNode"), "declares leaveEmptyNode");
        check(ms.contains("leaveExpressionStatement"), "declares leaveExpressionStatement");
        check(ms.contains("leaveForNode"), "declares leaveForNode");
        check(ms.contains("leaveFunctionNode"), "declares leaveFunctionNode");
        check(ms.contains("leaveGetSplitState"), "declares leaveGetSplitState");
        check(ms.contains("leaveIdentNode"), "declares leaveIdentNode");
        check(ms.contains("leaveIfNode"), "declares leaveIfNode");
        check(ms.contains("leaveIndexNode"), "declares leaveIndexNode");
        check(ms.contains("leaveJoinPredecessorExpression"), "declares leaveJoinPredecessorExpression");
        check(ms.contains("leaveJumpToInlinedFinally"), "declares leaveJumpToInlinedFinally");
        check(ms.contains("leaveLabelNode"), "declares leaveLabelNode");
        check(ms.contains("leaveLiteralNode"), "declares leaveLiteralNode");
        check(ms.contains("leaveObjectNode"), "declares leaveObjectNode");
        check(ms.contains("leavePropertyNode"), "declares leavePropertyNode");
        check(ms.contains("leaveReturnNode"), "declares leaveReturnNode");
        check(ms.contains("leaveRuntimeNode"), "declares leaveRuntimeNode");
        check(ms.contains("leaveSetSplitState"), "declares leaveSetSplitState");
        check(ms.contains("leaveSplitNode"), "declares leaveSplitNode");
        check(ms.contains("leaveSplitReturn"), "declares leaveSplitReturn");
        check(ms.contains("leaveSwitchNode"), "declares leaveSwitchNode");
        check(ms.contains("leaveTernaryNode"), "declares leaveTernaryNode");
        check(ms.contains("leaveThrowNode"), "declares leaveThrowNode");
        check(ms.contains("leaveTryNode"), "declares leaveTryNode");
        check(ms.contains("leaveUnaryNode"), "declares leaveUnaryNode");
        check(ms.contains("leaveVarNode"), "declares leaveVarNode");
        check(ms.contains("leaveWhileNode"), "declares leaveWhileNode");
        check(ms.contains("leaveWithNode"), "declares leaveWithNode");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("lc"), "declares field lc");
        check(hasCtor(c, "jdk.nashorn.internal.ir.LexicalContext"), "declares ctor(jdk.nashorn.internal.ir.LexicalContext)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
