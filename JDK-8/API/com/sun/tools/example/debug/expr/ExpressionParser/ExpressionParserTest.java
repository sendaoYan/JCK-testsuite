/*
 * @test
 * @summary com.sun.tools.example.debug.expr.ExpressionParser conformance: hierarchy and declared members via reflection.
 * @run main ExpressionParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ExpressionParserTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static boolean anyMatch(Set<String> s, String regex) { for (String x : s) if (x.matches(regex)) return true; return false; }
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
        Class<?> c = load("com.sun.tools.example.debug.expr.ExpressionParser");
        check(c.getName().equals("com.sun.tools.example.debug.expr.ExpressionParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.example.debug.expr.ExpressionParserConstants"), "implements com.sun.tools.example.debug.expr.ExpressionParserConstants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("AdditiveExpression"), "declares AdditiveExpression");
        check(ms.contains("AllocationExpression"), "declares AllocationExpression");
        check(ms.contains("AndExpression"), "declares AndExpression");
        check(ms.contains("ArgumentList"), "declares ArgumentList");
        check(ms.contains("Arguments"), "declares Arguments");
        check(ms.contains("ArrayDimensions"), "declares ArrayDimensions");
        check(ms.contains("Assignment"), "declares Assignment");
        check(ms.contains("AssignmentOperator"), "declares AssignmentOperator");
        check(ms.contains("BooleanLiteral"), "declares BooleanLiteral");
        check(ms.contains("CastExpression"), "declares CastExpression");
        check(ms.contains("CastLookahead"), "declares CastLookahead");
        check(ms.contains("ConditionalAndExpression"), "declares ConditionalAndExpression");
        check(ms.contains("ConditionalExpression"), "declares ConditionalExpression");
        check(ms.contains("ConditionalOrExpression"), "declares ConditionalOrExpression");
        check(ms.contains("EqualityExpression"), "declares EqualityExpression");
        check(ms.contains("ExclusiveOrExpression"), "declares ExclusiveOrExpression");
        check(ms.contains("Expression"), "declares Expression");
        check(ms.contains("InclusiveOrExpression"), "declares InclusiveOrExpression");
        check(ms.contains("InstanceOfExpression"), "declares InstanceOfExpression");
        check(ms.contains("Literal"), "declares Literal");
        check(ms.contains("MultiplicativeExpression"), "declares MultiplicativeExpression");
        check(ms.contains("Name"), "declares Name");
        check(ms.contains("NameList"), "declares NameList");
        check(ms.contains("NullLiteral"), "declares NullLiteral");
        check(ms.contains("PostfixExpression"), "declares PostfixExpression");
        check(ms.contains("PreDecrementExpression"), "declares PreDecrementExpression");
        check(ms.contains("PreIncrementExpression"), "declares PreIncrementExpression");
        check(ms.contains("PrimaryExpression"), "declares PrimaryExpression");
        check(ms.contains("PrimaryPrefix"), "declares PrimaryPrefix");
        check(ms.contains("PrimarySuffix"), "declares PrimarySuffix");
        check(ms.contains("PrimitiveType"), "declares PrimitiveType");
        check(ms.contains("ReInit"), "declares ReInit");
        check(ms.contains("RelationalExpression"), "declares RelationalExpression");
        check(ms.contains("ShiftExpression"), "declares ShiftExpression");
        check(ms.contains("Type"), "declares Type");
        check(ms.contains("UnaryExpression"), "declares UnaryExpression");
        check(ms.contains("UnaryExpressionNotPlusMinus"), "declares UnaryExpressionNotPlusMinus");
        check(ms.contains("disable_tracing"), "declares disable_tracing");
        check(ms.contains("enable_tracing"), "declares enable_tracing");
        check(ms.contains("evaluate"), "declares evaluate");
        check(ms.contains("generateParseException"), "declares generateParseException");
        check(ms.contains("getMassagedValue"), "declares getMassagedValue");
        check(ms.contains("getNextToken"), "declares getNextToken");
        check(ms.contains("getToken"), "declares getToken");
        check(anyMatch(ms, "jj_2_\\d+"), "declares jj_2_<n> lookahead methods");
        check(anyMatch(ms, "jj_3_\\d+"), "declares jj_3_<n> lookahead methods");
        check(anyMatch(ms, "jj_3R_\\d+"), "declares jj_3R_<n> recursive-descent production methods");
        check(ms.contains("jj_add_error_token"), "declares jj_add_error_token");
        check(ms.contains("jj_consume_token"), "declares jj_consume_token");
        check(ms.contains("jj_ntk"), "declares jj_ntk");
        check(ms.contains("jj_rescan_token"), "declares jj_rescan_token");
        check(ms.contains("jj_save"), "declares jj_save");
        check(ms.contains("jj_scan_token"), "declares jj_scan_token");
        check(ms.contains("main"), "declares main");
        check(ms.contains("peek"), "declares peek");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("push"), "declares push");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("frameGetter"), "declares field frameGetter");
        check(fs.contains("jj_2_rtns"), "declares field jj_2_rtns");
        check(fs.contains("jj_endpos"), "declares field jj_endpos");
        check(fs.contains("jj_expentries"), "declares field jj_expentries");
        check(fs.contains("jj_expentry"), "declares field jj_expentry");
        check(fs.contains("jj_gc"), "declares field jj_gc");
        check(fs.contains("jj_gen"), "declares field jj_gen");
        check(fs.contains("jj_input_stream"), "declares field jj_input_stream");
        check(fs.contains("jj_kind"), "declares field jj_kind");
        check(fs.contains("jj_la"), "declares field jj_la");
        check(fs.contains("jj_la1"), "declares field jj_la1");
        check(anyMatch(fs, "jj_la1_\\d+"), "declares jj_la1_<n> lookahead bit-vector fields");
        check(fs.contains("jj_lastpos"), "declares field jj_lastpos");
        check(fs.contains("jj_lasttokens"), "declares field jj_lasttokens");
        check(fs.contains("jj_nt"), "declares field jj_nt");
        check(fs.contains("jj_ntk"), "declares field jj_ntk");
        check(fs.contains("jj_rescan"), "declares field jj_rescan");
        check(fs.contains("jj_scanpos"), "declares field jj_scanpos");
        check(fs.contains("lastFrameGetter"), "declares field lastFrameGetter");
        check(fs.contains("lastLValue"), "declares field lastLValue");
        check(anyMatch(fs, "lookingAhead|jj_ls"), "declares lookahead state field (lookingAhead or jj_ls)");
        check(fs.contains("stack"), "declares field stack");
        check(fs.contains("token"), "declares field token");
        check(fs.contains("token_source"), "declares field token_source");
        check(fs.contains("vm"), "declares field vm");
        check(hasCtor(c, "com.sun.tools.example.debug.expr.ExpressionParserTokenManager"), "declares ctor(com.sun.tools.example.debug.expr.ExpressionParserTokenManager)");
        check(hasCtor(c, "java.io.InputStream"), "declares ctor(java.io.InputStream)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
