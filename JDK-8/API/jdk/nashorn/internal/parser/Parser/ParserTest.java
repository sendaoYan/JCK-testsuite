/*
 * @test
 * @summary jdk.nashorn.internal.parser.Parser conformance: hierarchy and declared members via reflection.
 * @run main ParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ParserTest {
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
        Class<?> c = load("jdk.nashorn.internal.parser.Parser");
        check(c.getName().equals("jdk.nashorn.internal.parser.Parser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.parser.AbstractParser"), "superclass jdk.nashorn.internal.parser.AbstractParser");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.logging.Loggable"), "implements jdk.nashorn.internal.runtime.logging.Loggable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFunctionDeclarations"), "declares addFunctionDeclarations");
        check(ms.contains("addPropertyFunctionStatement"), "declares addPropertyFunctionStatement");
        check(ms.contains("appendStatement"), "declares appendStatement");
        check(ms.contains("argumentList"), "declares argumentList");
        check(ms.contains("arrayLiteral"), "declares arrayLiteral");
        check(ms.contains("assignmentExpression"), "declares assignmentExpression");
        check(ms.contains("block"), "declares block");
        check(ms.contains("breakStatement"), "declares breakStatement");
        check(ms.contains("checkIdentLValue"), "declares checkIdentLValue");
        check(ms.contains("continueStatement"), "declares continueStatement");
        check(ms.contains("debuggerStatement"), "declares debuggerStatement");
        check(ms.contains("detectSpecialFunction"), "declares detectSpecialFunction");
        check(ms.contains("detectSpecialProperty"), "declares detectSpecialProperty");
        check(ms.contains("doStatement"), "declares doStatement");
        check(ms.contains("emptyStatement"), "declares emptyStatement");
        check(ms.contains("endOfLine"), "declares endOfLine");
        check(ms.contains("execString"), "declares execString");
        check(ms.contains("expression"), "declares expression");
        check(ms.contains("expressionStatement"), "declares expressionStatement");
        check(ms.contains("forStatement"), "declares forStatement");
        check(ms.contains("formalParameterList"), "declares formalParameterList");
        check(ms.contains("functionBody"), "declares functionBody");
        check(ms.contains("functionExpression"), "declares functionExpression");
        check(ms.contains("getBlock"), "declares getBlock");
        check(ms.contains("getDefaultFunctionName"), "declares getDefaultFunctionName");
        check(ms.contains("getDefaultValidFunctionName"), "declares getDefaultValidFunctionName");
        check(ms.contains("getDirective"), "declares getDirective");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("getStatement"), "declares getStatement");
        check(ms.contains("handleParseException"), "declares handleParseException");
        check(ms.contains("hideDefaultName"), "declares hideDefaultName");
        check(ms.contains("ifStatement"), "declares ifStatement");
        check(ms.contains("incDecExpression"), "declares incDecExpression");
        check(ms.contains("initLogger"), "declares initLogger");
        check(ms.contains("isArguments"), "declares isArguments");
        check(ms.contains("isValidIdentifier"), "declares isValidIdentifier");
        check(ms.contains("joinPredecessorExpression"), "declares joinPredecessorExpression");
        check(ms.contains("labelStatement"), "declares labelStatement");
        check(ms.contains("leftHandSideExpression"), "declares leftHandSideExpression");
        check(ms.contains("markDefaultNameUsed"), "declares markDefaultNameUsed");
        check(ms.contains("markEval"), "declares markEval");
        check(ms.contains("memberExpression"), "declares memberExpression");
        check(ms.contains("newBlock"), "declares newBlock");
        check(ms.contains("newExpression"), "declares newExpression");
        check(ms.contains("newFunctionNode"), "declares newFunctionNode");
        check(ms.contains("objectLiteral"), "declares objectLiteral");
        check(ms.contains("optimizeList"), "declares optimizeList");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseFormalParameterList"), "declares parseFormalParameterList");
        check(ms.contains("parseFunctionBody"), "declares parseFunctionBody");
        check(ms.contains("prependStatement"), "declares prependStatement");
        check(ms.contains("primaryExpression"), "declares primaryExpression");
        check(ms.contains("printAST"), "declares printAST");
        check(ms.contains("program"), "declares program");
        check(ms.contains("propertyAssignment"), "declares propertyAssignment");
        check(ms.contains("propertyGetterFunction"), "declares propertyGetterFunction");
        check(ms.contains("propertyName"), "declares propertyName");
        check(ms.contains("propertySetterFunction"), "declares propertySetterFunction");
        check(ms.contains("recover"), "declares recover");
        check(ms.contains("referenceError"), "declares referenceError");
        check(ms.contains("restoreBlock"), "declares restoreBlock");
        check(ms.contains("restoreFunctionNode"), "declares restoreFunctionNode");
        check(ms.contains("returnStatement"), "declares returnStatement");
        check(ms.contains("setFunctionName"), "declares setFunctionName");
        check(ms.contains("setReparsedFunction"), "declares setReparsedFunction");
        check(ms.contains("skipFunctionBody"), "declares skipFunctionBody");
        check(ms.contains("sourceElements"), "declares sourceElements");
        check(ms.contains("statement"), "declares statement");
        check(ms.contains("statementList"), "declares statementList");
        check(ms.contains("switchStatement"), "declares switchStatement");
        check(ms.contains("throwStatement"), "declares throwStatement");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("tryStatement"), "declares tryStatement");
        check(ms.contains("unaryExpression"), "declares unaryExpression");
        check(ms.contains("useBlockScope"), "declares useBlockScope");
        check(ms.contains("variableStatement"), "declares variableStatement");
        check(ms.contains("verifyAssignment"), "declares verifyAssignment");
        check(ms.contains("verifyStrictIdent"), "declares verifyStrictIdent");
        check(ms.contains("whileStatement"), "declares whileStatement");
        check(ms.contains("withStatement"), "declares withStatement");
        check(ms.contains("yieldStatement"), "declares yieldStatement");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARGUMENTS_NAME"), "declares field ARGUMENTS_NAME");
        check(fs.contains("defaultNames"), "declares field defaultNames");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("functionDeclarations"), "declares field functionDeclarations");
        check(fs.contains("lc"), "declares field lc");
        check(fs.contains("lineInfoReceiver"), "declares field lineInfoReceiver");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("namespace"), "declares field namespace");
        check(fs.contains("reparsedFunction"), "declares field reparsedFunction");
        check(fs.contains("scripting"), "declares field scripting");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptEnvironment", "jdk.nashorn.internal.runtime.Source", "jdk.nashorn.internal.runtime.ErrorManager"), "declares ctor(jdk.nashorn.internal.runtime.ScriptEnvironment,jdk.nashorn.internal.runtime.Source,jdk.nashorn.internal.runtime.ErrorManager)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptEnvironment", "jdk.nashorn.internal.runtime.Source", "jdk.nashorn.internal.runtime.ErrorManager", "boolean", "int", "jdk.nashorn.internal.runtime.logging.DebugLogger"), "declares ctor(jdk.nashorn.internal.runtime.ScriptEnvironment,jdk.nashorn.internal.runtime.Source,jdk.nashorn.internal.runtime.ErrorManager,boolean,int,jdk.nashorn.internal.runtime.logging.DebugLogger)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptEnvironment", "jdk.nashorn.internal.runtime.Source", "jdk.nashorn.internal.runtime.ErrorManager", "boolean", "jdk.nashorn.internal.runtime.logging.DebugLogger"), "declares ctor(jdk.nashorn.internal.runtime.ScriptEnvironment,jdk.nashorn.internal.runtime.Source,jdk.nashorn.internal.runtime.ErrorManager,boolean,jdk.nashorn.internal.runtime.logging.DebugLogger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
