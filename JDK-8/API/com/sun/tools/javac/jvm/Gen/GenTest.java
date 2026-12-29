/*
 * @test
 * @summary com.sun.tools.javac.jvm.Gen conformance: hierarchy and declared members via reflection.
 * @run main GenTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GenTest {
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
        Class<?> c = load("com.sun.tools.javac.jvm.Gen");
        check(c.getName().equals("com.sun.tools.javac.jvm.Gen"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree$Visitor"), "superclass com.sun.tools.javac.tree.JCTree$Visitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAbstractMethod"), "declares addAbstractMethod");
        check(ms.contains("adjustAbstractMethod"), "declares adjustAbstractMethod");
        check(ms.contains("appendString"), "declares appendString");
        check(ms.contains("appendStrings"), "declares appendStrings");
        check(ms.contains("binaryQualifier"), "declares binaryQualifier");
        check(ms.contains("bufferToString"), "declares bufferToString");
        check(ms.contains("callMethod"), "declares callMethod");
        check(ms.contains("checkDimension"), "declares checkDimension");
        check(ms.contains("checkStringConstant"), "declares checkStringConstant");
        check(ms.contains("completeBinop"), "declares completeBinop");
        check(ms.contains("emitMinusOne"), "declares emitMinusOne");
        check(ms.contains("endFinalizerGap"), "declares endFinalizerGap");
        check(ms.contains("endFinalizerGaps"), "declares endFinalizerGaps");
        check(ms.contains("estimateCodeComplexity"), "declares estimateCodeComplexity");
        check(ms.contains("genArgs"), "declares genArgs");
        check(ms.contains("genCatch"), "declares genCatch");
        check(ms.contains("genClass"), "declares genClass");
        check(ms.contains("genCond"), "declares genCond");
        check(ms.contains("genDef"), "declares genDef");
        check(ms.contains("genExpr"), "declares genExpr");
        check(ms.contains("genFinalizer"), "declares genFinalizer");
        check(ms.contains("genLoop"), "declares genLoop");
        check(ms.contains("genMethod"), "declares genMethod");
        check(ms.contains("genNullCheck"), "declares genNullCheck");
        check(ms.contains("genStat"), "declares genStat");
        check(ms.contains("genStats"), "declares genStats");
        check(ms.contains("genTry"), "declares genTry");
        check(ms.contains("generateReferencesToPrunedTree"), "declares generateReferencesToPrunedTree");
        check(ms.contains("getAndRemoveNonFieldTAs"), "declares getAndRemoveNonFieldTAs");
        check(ms.contains("getStringBufferAppend"), "declares getStringBufferAppend");
        check(ms.contains("hasFinally"), "declares hasFinally");
        check(ms.contains("implementInterfaceMethods"), "declares implementInterfaceMethods");
        check(ms.contains("initCode"), "declares initCode");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isAccessSuper"), "declares isAccessSuper");
        check(ms.contains("isInvokeDynamic"), "declares isInvokeDynamic");
        check(ms.contains("isOddAccessName"), "declares isOddAccessName");
        check(ms.contains("loadIntConst"), "declares loadIntConst");
        check(ms.contains("makeNewArray"), "declares makeNewArray");
        check(ms.contains("makeRef"), "declares makeRef");
        check(ms.contains("makeStringBuffer"), "declares makeStringBuffer");
        check(ms.contains("makeTemp"), "declares makeTemp");
        check(ms.contains("normalizeDefs"), "declares normalizeDefs");
        check(ms.contains("normalizeMethod"), "declares normalizeMethod");
        check(ms.contains("one"), "declares one");
        check(ms.contains("qsort2"), "declares qsort2");
        check(ms.contains("registerCatch"), "declares registerCatch");
        check(ms.contains("setTypeAnnotationPositions"), "declares setTypeAnnotationPositions");
        check(ms.contains("unwind"), "declares unwind");
        check(ms.contains("visitApply"), "declares visitApply");
        check(ms.contains("visitAssign"), "declares visitAssign");
        check(ms.contains("visitAssignop"), "declares visitAssignop");
        check(ms.contains("visitBinary"), "declares visitBinary");
        check(ms.contains("visitBlock"), "declares visitBlock");
        check(ms.contains("visitBreak"), "declares visitBreak");
        check(ms.contains("visitConditional"), "declares visitConditional");
        check(ms.contains("visitContinue"), "declares visitContinue");
        check(ms.contains("visitDoLoop"), "declares visitDoLoop");
        check(ms.contains("visitExec"), "declares visitExec");
        check(ms.contains("visitForLoop"), "declares visitForLoop");
        check(ms.contains("visitForeachLoop"), "declares visitForeachLoop");
        check(ms.contains("visitIdent"), "declares visitIdent");
        check(ms.contains("visitIf"), "declares visitIf");
        check(ms.contains("visitIndexed"), "declares visitIndexed");
        check(ms.contains("visitLabelled"), "declares visitLabelled");
        check(ms.contains("visitLetExpr"), "declares visitLetExpr");
        check(ms.contains("visitLiteral"), "declares visitLiteral");
        check(ms.contains("visitMethodDef"), "declares visitMethodDef");
        check(ms.contains("visitNewArray"), "declares visitNewArray");
        check(ms.contains("visitNewClass"), "declares visitNewClass");
        check(ms.contains("visitParens"), "declares visitParens");
        check(ms.contains("visitReturn"), "declares visitReturn");
        check(ms.contains("visitSelect"), "declares visitSelect");
        check(ms.contains("visitSkip"), "declares visitSkip");
        check(ms.contains("visitSwitch"), "declares visitSwitch");
        check(ms.contains("visitSynchronized"), "declares visitSynchronized");
        check(ms.contains("visitThrow"), "declares visitThrow");
        check(ms.contains("visitTry"), "declares visitTry");
        check(ms.contains("visitTypeCast"), "declares visitTypeCast");
        check(ms.contains("visitTypeTest"), "declares visitTypeTest");
        check(ms.contains("visitUnary"), "declares visitUnary");
        check(ms.contains("visitVarDef"), "declares visitVarDef");
        check(ms.contains("visitWhileLoop"), "declares visitWhileLoop");
        check(ms.contains("visitWildcard"), "declares visitWildcard");
        check(ms.contains("zero"), "declares zero");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("accessDollar"), "declares field accessDollar");
        check(fs.contains("allowGenerics"), "declares field allowGenerics");
        check(fs.contains("allowInvokedynamic"), "declares field allowInvokedynamic");
        check(fs.contains("attrEnv"), "declares field attrEnv");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("classReferenceVisitor"), "declares field classReferenceVisitor");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("debugCode"), "declares field debugCode");
        check(fs.contains("endPosTable"), "declares field endPosTable");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("flow"), "declares field flow");
        check(fs.contains("genCrt"), "declares field genCrt");
        check(fs.contains("genKey"), "declares field genKey");
        check(fs.contains("generateIproxies"), "declares field generateIproxies");
        check(fs.contains("items"), "declares field items");
        check(fs.contains("jsrlimit"), "declares field jsrlimit");
        check(fs.contains("lineDebugInfo"), "declares field lineDebugInfo");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("lower"), "declares field lower");
        check(fs.contains("make"), "declares field make");
        check(fs.contains("methodType"), "declares field methodType");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("nerrs"), "declares field nerrs");
        check(fs.contains("pool"), "declares field pool");
        check(fs.contains("pt"), "declares field pt");
        check(fs.contains("result"), "declares field result");
        check(fs.contains("rs"), "declares field rs");
        check(fs.contains("stackMap"), "declares field stackMap");
        check(fs.contains("stringBufferAppend"), "declares field stringBufferAppend");
        check(fs.contains("stringBufferType"), "declares field stringBufferType");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("target"), "declares field target");
        check(fs.contains("toplevel"), "declares field toplevel");
        check(fs.contains("typeAnnoAsserts"), "declares field typeAnnoAsserts");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("useJsrLocally"), "declares field useJsrLocally");
        check(fs.contains("varDebugInfo"), "declares field varDebugInfo");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
