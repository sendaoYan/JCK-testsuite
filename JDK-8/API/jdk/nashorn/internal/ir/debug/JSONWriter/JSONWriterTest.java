/*
 * @test
 * @summary jdk.nashorn.internal.ir.debug.JSONWriter conformance: hierarchy and declared members via reflection.
 * @run main JSONWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSONWriterTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.debug.JSONWriter");
        check(c.getName().equals("jdk.nashorn.internal.ir.debug.JSONWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.visitor.SimpleNodeVisitor"), "superclass jdk.nashorn.internal.ir.visitor.SimpleNodeVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("array"), "declares array");
        check(ms.contains("arrayEnd"), "declares arrayEnd");
        check(ms.contains("arrayStart"), "declares arrayStart");
        check(ms.contains("comma"), "declares comma");
        check(ms.contains("emitProgram"), "declares emitProgram");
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
        check(ms.contains("enterIdentNode"), "declares enterIdentNode");
        check(ms.contains("enterIfNode"), "declares enterIfNode");
        check(ms.contains("enterIndexNode"), "declares enterIndexNode");
        check(ms.contains("enterJoinPredecessorExpression"), "declares enterJoinPredecessorExpression");
        check(ms.contains("enterLabelNode"), "declares enterLabelNode");
        check(ms.contains("enterLiteralNode"), "declares enterLiteralNode");
        check(ms.contains("enterObjectNode"), "declares enterObjectNode");
        check(ms.contains("enterPropertyNode"), "declares enterPropertyNode");
        check(ms.contains("enterReturnNode"), "declares enterReturnNode");
        check(ms.contains("enterRuntimeNode"), "declares enterRuntimeNode");
        check(ms.contains("enterSplitNode"), "declares enterSplitNode");
        check(ms.contains("enterSwitchNode"), "declares enterSwitchNode");
        check(ms.contains("enterTernaryNode"), "declares enterTernaryNode");
        check(ms.contains("enterThrowNode"), "declares enterThrowNode");
        check(ms.contains("enterTryNode"), "declares enterTryNode");
        check(ms.contains("enterUnaryNode"), "declares enterUnaryNode");
        check(ms.contains("enterVarNode"), "declares enterVarNode");
        check(ms.contains("enterWhileNode"), "declares enterWhileNode");
        check(ms.contains("enterWithNode"), "declares enterWithNode");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("leave"), "declares leave");
        check(ms.contains("leaveDefault"), "declares leaveDefault");
        check(ms.contains("location"), "declares location");
        check(ms.contains("nullValue"), "declares nullValue");
        check(ms.contains("objectEnd"), "declares objectEnd");
        check(ms.contains("objectStart"), "declares objectStart");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("property"), "declares property");
        check(ms.contains("quote"), "declares quote");
        check(ms.contains("type"), "declares type");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("buf"), "declares field buf");
        check(fs.contains("includeLocation"), "declares field includeLocation");
        check(hasCtor(c, "boolean"), "declares ctor(boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
