/*
 * @test
 * @summary com.sun.tools.example.debug.expr.ExpressionParserTokenManager conformance: hierarchy and declared members via reflection.
 * @run main ExpressionParserTokenManagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ExpressionParserTokenManagerTest {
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
        Class<?> c = load("com.sun.tools.example.debug.expr.ExpressionParserTokenManager");
        check(c.getName().equals("com.sun.tools.example.debug.expr.ExpressionParserTokenManager"), "binary name");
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
        check(ms.contains("ReInit"), "declares ReInit");
        check(ms.contains("ReInitRounds"), "declares ReInitRounds");
        check(ms.contains("SwitchTo"), "declares SwitchTo");
        check(ms.contains("getNextToken"), "declares getNextToken");
        check(ms.contains("jjAddStates"), "declares jjAddStates");
        check(ms.contains("jjCanMove_0"), "declares jjCanMove_0");
        check(ms.contains("jjCanMove_1"), "declares jjCanMove_1");
        check(ms.contains("jjCheckNAdd"), "declares jjCheckNAdd");
        check(ms.contains("jjCheckNAddStates"), "declares jjCheckNAddStates");
        check(ms.contains("jjCheckNAddTwoStates"), "declares jjCheckNAddTwoStates");
        check(ms.contains("jjFillToken"), "declares jjFillToken");
        check(ms.contains("jjMoveNfa_0"), "declares jjMoveNfa_0");
        check(ms.contains("jjMoveStringLiteralDfa0_0"), "declares jjMoveStringLiteralDfa0_0");
        check(ms.contains("jjMoveStringLiteralDfa10_0"), "declares jjMoveStringLiteralDfa10_0");
        check(ms.contains("jjMoveStringLiteralDfa11_0"), "declares jjMoveStringLiteralDfa11_0");
        check(ms.contains("jjMoveStringLiteralDfa1_0"), "declares jjMoveStringLiteralDfa1_0");
        check(ms.contains("jjMoveStringLiteralDfa2_0"), "declares jjMoveStringLiteralDfa2_0");
        check(ms.contains("jjMoveStringLiteralDfa3_0"), "declares jjMoveStringLiteralDfa3_0");
        check(ms.contains("jjMoveStringLiteralDfa4_0"), "declares jjMoveStringLiteralDfa4_0");
        check(ms.contains("jjMoveStringLiteralDfa5_0"), "declares jjMoveStringLiteralDfa5_0");
        check(ms.contains("jjMoveStringLiteralDfa6_0"), "declares jjMoveStringLiteralDfa6_0");
        check(ms.contains("jjMoveStringLiteralDfa7_0"), "declares jjMoveStringLiteralDfa7_0");
        check(ms.contains("jjMoveStringLiteralDfa8_0"), "declares jjMoveStringLiteralDfa8_0");
        check(ms.contains("jjMoveStringLiteralDfa9_0"), "declares jjMoveStringLiteralDfa9_0");
        check(ms.contains("jjStartNfaWithStates_0"), "declares jjStartNfaWithStates_0");
        check(ms.contains("jjStartNfa_0"), "declares jjStartNfa_0");
        check(ms.contains("jjStopAtPos"), "declares jjStopAtPos");
        check(ms.contains("jjStopStringLiteralDfa_0"), "declares jjStopStringLiteralDfa_0");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("curChar"), "declares field curChar");
        check(fs.contains("curLexState"), "declares field curLexState");
        check(fs.contains("defaultLexState"), "declares field defaultLexState");
        check(fs.contains("input_stream"), "declares field input_stream");
        check(fs.contains("jjbitVec0"), "declares field jjbitVec0");
        check(fs.contains("jjbitVec2"), "declares field jjbitVec2");
        check(fs.contains("jjbitVec3"), "declares field jjbitVec3");
        check(fs.contains("jjbitVec4"), "declares field jjbitVec4");
        check(fs.contains("jjbitVec5"), "declares field jjbitVec5");
        check(fs.contains("jjbitVec6"), "declares field jjbitVec6");
        check(fs.contains("jjbitVec7"), "declares field jjbitVec7");
        check(fs.contains("jjbitVec8"), "declares field jjbitVec8");
        check(fs.contains("jjmatchedKind"), "declares field jjmatchedKind");
        check(fs.contains("jjmatchedPos"), "declares field jjmatchedPos");
        check(fs.contains("jjnewStateCnt"), "declares field jjnewStateCnt");
        check(fs.contains("jjnextStates"), "declares field jjnextStates");
        check(fs.contains("jjround"), "declares field jjround");
        check(fs.contains("jjrounds"), "declares field jjrounds");
        check(fs.contains("jjstateSet"), "declares field jjstateSet");
        check(fs.contains("jjstrLiteralImages"), "declares field jjstrLiteralImages");
        check(fs.contains("jjtoSkip"), "declares field jjtoSkip");
        check(fs.contains("jjtoSpecial"), "declares field jjtoSpecial");
        check(fs.contains("jjtoToken"), "declares field jjtoToken");
        check(fs.contains("lexStateNames"), "declares field lexStateNames");
        check(hasCtor(c, "com.sun.tools.example.debug.expr.ASCII_UCodeESC_CharStream"), "declares ctor(com.sun.tools.example.debug.expr.ASCII_UCodeESC_CharStream)");
        check(hasCtor(c, "com.sun.tools.example.debug.expr.ASCII_UCodeESC_CharStream", "int"), "declares ctor(com.sun.tools.example.debug.expr.ASCII_UCodeESC_CharStream,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
