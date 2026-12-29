/*
 * @test
 * @summary com.sun.source.util.SimpleTreeVisitor conformance: hierarchy and declared members via reflection.
 * @run main SimpleTreeVisitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SimpleTreeVisitorTest {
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
        Class<?> c = load("com.sun.source.util.SimpleTreeVisitor");
        check(c.getName().equals("com.sun.source.util.SimpleTreeVisitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.source.tree.TreeVisitor"), "implements com.sun.source.tree.TreeVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("defaultAction"), "declares defaultAction");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("visitAnnotatedType"), "declares visitAnnotatedType");
        check(ms.contains("visitAnnotation"), "declares visitAnnotation");
        check(ms.contains("visitArrayAccess"), "declares visitArrayAccess");
        check(ms.contains("visitArrayType"), "declares visitArrayType");
        check(ms.contains("visitAssert"), "declares visitAssert");
        check(ms.contains("visitAssignment"), "declares visitAssignment");
        check(ms.contains("visitBinary"), "declares visitBinary");
        check(ms.contains("visitBlock"), "declares visitBlock");
        check(ms.contains("visitBreak"), "declares visitBreak");
        check(ms.contains("visitCase"), "declares visitCase");
        check(ms.contains("visitCatch"), "declares visitCatch");
        check(ms.contains("visitClass"), "declares visitClass");
        check(ms.contains("visitCompilationUnit"), "declares visitCompilationUnit");
        check(ms.contains("visitCompoundAssignment"), "declares visitCompoundAssignment");
        check(ms.contains("visitConditionalExpression"), "declares visitConditionalExpression");
        check(ms.contains("visitContinue"), "declares visitContinue");
        check(ms.contains("visitDoWhileLoop"), "declares visitDoWhileLoop");
        check(ms.contains("visitEmptyStatement"), "declares visitEmptyStatement");
        check(ms.contains("visitEnhancedForLoop"), "declares visitEnhancedForLoop");
        check(ms.contains("visitErroneous"), "declares visitErroneous");
        check(ms.contains("visitExpressionStatement"), "declares visitExpressionStatement");
        check(ms.contains("visitForLoop"), "declares visitForLoop");
        check(ms.contains("visitIdentifier"), "declares visitIdentifier");
        check(ms.contains("visitIf"), "declares visitIf");
        check(ms.contains("visitImport"), "declares visitImport");
        check(ms.contains("visitInstanceOf"), "declares visitInstanceOf");
        check(ms.contains("visitIntersectionType"), "declares visitIntersectionType");
        check(ms.contains("visitLabeledStatement"), "declares visitLabeledStatement");
        check(ms.contains("visitLambdaExpression"), "declares visitLambdaExpression");
        check(ms.contains("visitLiteral"), "declares visitLiteral");
        check(ms.contains("visitMemberReference"), "declares visitMemberReference");
        check(ms.contains("visitMemberSelect"), "declares visitMemberSelect");
        check(ms.contains("visitMethod"), "declares visitMethod");
        check(ms.contains("visitMethodInvocation"), "declares visitMethodInvocation");
        check(ms.contains("visitModifiers"), "declares visitModifiers");
        check(ms.contains("visitNewArray"), "declares visitNewArray");
        check(ms.contains("visitNewClass"), "declares visitNewClass");
        check(ms.contains("visitOther"), "declares visitOther");
        check(ms.contains("visitParameterizedType"), "declares visitParameterizedType");
        check(ms.contains("visitParenthesized"), "declares visitParenthesized");
        check(ms.contains("visitPrimitiveType"), "declares visitPrimitiveType");
        check(ms.contains("visitReturn"), "declares visitReturn");
        check(ms.contains("visitSwitch"), "declares visitSwitch");
        check(ms.contains("visitSynchronized"), "declares visitSynchronized");
        check(ms.contains("visitThrow"), "declares visitThrow");
        check(ms.contains("visitTry"), "declares visitTry");
        check(ms.contains("visitTypeCast"), "declares visitTypeCast");
        check(ms.contains("visitTypeParameter"), "declares visitTypeParameter");
        check(ms.contains("visitUnary"), "declares visitUnary");
        check(ms.contains("visitUnionType"), "declares visitUnionType");
        check(ms.contains("visitVariable"), "declares visitVariable");
        check(ms.contains("visitWhileLoop"), "declares visitWhileLoop");
        check(ms.contains("visitWildcard"), "declares visitWildcard");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT_VALUE"), "declares field DEFAULT_VALUE");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.lang.Object"), "declares ctor(java.lang.Object)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
