/*
 * @test
 * @summary jdk.nashorn.internal.ir.FunctionNode conformance: hierarchy and declared members via reflection.
 * @run main FunctionNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FunctionNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.FunctionNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.FunctionNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.LexicalContextExpression"), "superclass jdk.nashorn.internal.ir.LexicalContextExpression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.CompileUnitHolder"), "implements jdk.nashorn.internal.ir.CompileUnitHolder");
        check(in.contains("jdk.nashorn.internal.ir.Flags"), "implements jdk.nashorn.internal.ir.Flags");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("allVarsInScope"), "declares allVarsInScope");
        check(ms.contains("canBeDeoptimized"), "declares canBeDeoptimized");
        check(ms.contains("clearFlag"), "declares clearFlag");
        check(ms.contains("compilerConstant"), "declares compilerConstant");
        check(ms.contains("getBody"), "declares getBody");
        check(ms.contains("getCallSiteFlags"), "declares getCallSiteFlags");
        check(ms.contains("getCompileUnit"), "declares getCompileUnit");
        check(ms.contains("getDirectiveFlag"), "declares getDirectiveFlag");
        check(ms.contains("getEndParserState"), "declares getEndParserState");
        check(ms.contains("getFirstToken"), "declares getFirstToken");
        check(ms.contains("getFlag"), "declares getFlag");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getId"), "declares getId");
        check(ms.contains("getIdent"), "declares getIdent");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getLastToken"), "declares getLastToken");
        check(ms.contains("getLineNumber"), "declares getLineNumber");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNumOfParams"), "declares getNumOfParams");
        check(ms.contains("getParameter"), "declares getParameter");
        check(ms.contains("getParameters"), "declares getParameters");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getRootClass"), "declares getRootClass");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("getSourceName"), "declares getSourceName");
        check(ms.contains("getThisProperties"), "declares getThisProperties");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getWidestOperationType"), "declares getWidestOperationType");
        check(ms.contains("hasApplyToCallSpecialization"), "declares hasApplyToCallSpecialization");
        check(ms.contains("hasDeclaredFunctions"), "declares hasDeclaredFunctions");
        check(ms.contains("hasEval"), "declares hasEval");
        check(ms.contains("hasNestedEval"), "declares hasNestedEval");
        check(ms.contains("hasScopeBlock"), "declares hasScopeBlock");
        check(ms.contains("inDynamicContext"), "declares inDynamicContext");
        check(ms.contains("initializeDeserialized"), "declares initializeDeserialized");
        check(ms.contains("isAnonymous"), "declares isAnonymous");
        check(ms.contains("isCached"), "declares isCached");
        check(ms.contains("isDeclared"), "declares isDeclared");
        check(ms.contains("isNamedFunctionExpression"), "declares isNamedFunctionExpression");
        check(ms.contains("isProgram"), "declares isProgram");
        check(ms.contains("isSplit"), "declares isSplit");
        check(ms.contains("isStrict"), "declares isStrict");
        check(ms.contains("isVarArg"), "declares isVarArg");
        check(ms.contains("needsArguments"), "declares needsArguments");
        check(ms.contains("needsCallee"), "declares needsCallee");
        check(ms.contains("needsDynamicScope"), "declares needsDynamicScope");
        check(ms.contains("needsParentScope"), "declares needsParentScope");
        check(ms.contains("setBody"), "declares setBody");
        check(ms.contains("setCached"), "declares setCached");
        check(ms.contains("setCompileUnit"), "declares setCompileUnit");
        check(ms.contains("setEndParserState"), "declares setEndParserState");
        check(ms.contains("setFlag"), "declares setFlag");
        check(ms.contains("setFlags"), "declares setFlags");
        check(ms.contains("setInDynamicContext"), "declares setInDynamicContext");
        check(ms.contains("setLastToken"), "declares setLastToken");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setParameters"), "declares setParameters");
        check(ms.contains("setReturnType"), "declares setReturnType");
        check(ms.contains("setRootClass"), "declares setRootClass");
        check(ms.contains("setThisProperties"), "declares setThisProperties");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("uniqueName"), "declares uniqueName");
        check(ms.contains("usesSelfSymbol"), "declares usesSelfSymbol");
        check(ms.contains("usesThis"), "declares usesThis");
        check(ms.contains("visitParameters"), "declares visitParameters");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFINES_ARGUMENTS"), "declares field DEFINES_ARGUMENTS");
        check(fs.contains("EXTENSION_CALLSITE_FLAGS"), "declares field EXTENSION_CALLSITE_FLAGS");
        check(fs.contains("FUNCTION_TYPE"), "declares field FUNCTION_TYPE");
        check(fs.contains("HAS_ALL_VARS_IN_SCOPE"), "declares field HAS_ALL_VARS_IN_SCOPE");
        check(fs.contains("HAS_APPLY_TO_CALL_SPECIALIZATION"), "declares field HAS_APPLY_TO_CALL_SPECIALIZATION");
        check(fs.contains("HAS_DEEP_EVAL"), "declares field HAS_DEEP_EVAL");
        check(fs.contains("HAS_EVAL"), "declares field HAS_EVAL");
        check(fs.contains("HAS_FUNCTION_DECLARATIONS"), "declares field HAS_FUNCTION_DECLARATIONS");
        check(fs.contains("HAS_NESTED_EVAL"), "declares field HAS_NESTED_EVAL");
        check(fs.contains("HAS_SCOPE_BLOCK"), "declares field HAS_SCOPE_BLOCK");
        check(fs.contains("IN_DYNAMIC_CONTEXT"), "declares field IN_DYNAMIC_CONTEXT");
        check(fs.contains("IS_ANONYMOUS"), "declares field IS_ANONYMOUS");
        check(fs.contains("IS_CACHED"), "declares field IS_CACHED");
        check(fs.contains("IS_DECLARED"), "declares field IS_DECLARED");
        check(fs.contains("IS_DEOPTIMIZABLE"), "declares field IS_DEOPTIMIZABLE");
        check(fs.contains("IS_PRINT_AST"), "declares field IS_PRINT_AST");
        check(fs.contains("IS_PRINT_LOWER_AST"), "declares field IS_PRINT_LOWER_AST");
        check(fs.contains("IS_PRINT_LOWER_PARSE"), "declares field IS_PRINT_LOWER_PARSE");
        check(fs.contains("IS_PRINT_PARSE"), "declares field IS_PRINT_PARSE");
        check(fs.contains("IS_PRINT_SYMBOLS"), "declares field IS_PRINT_SYMBOLS");
        check(fs.contains("IS_PROFILE"), "declares field IS_PROFILE");
        check(fs.contains("IS_PROGRAM"), "declares field IS_PROGRAM");
        check(fs.contains("IS_SPLIT"), "declares field IS_SPLIT");
        check(fs.contains("IS_STRICT"), "declares field IS_STRICT");
        check(fs.contains("IS_TRACE_ENTEREXIT"), "declares field IS_TRACE_ENTEREXIT");
        check(fs.contains("IS_TRACE_MISSES"), "declares field IS_TRACE_MISSES");
        check(fs.contains("IS_TRACE_VALUES"), "declares field IS_TRACE_VALUES");
        check(fs.contains("MAYBE_NEEDS_ARGUMENTS"), "declares field MAYBE_NEEDS_ARGUMENTS");
        check(fs.contains("NEEDS_CALLEE"), "declares field NEEDS_CALLEE");
        check(fs.contains("NEEDS_PARENT_SCOPE"), "declares field NEEDS_PARENT_SCOPE");
        check(fs.contains("USES_ANCESTOR_SCOPE"), "declares field USES_ANCESTOR_SCOPE");
        check(fs.contains("USES_ARGUMENTS"), "declares field USES_ARGUMENTS");
        check(fs.contains("USES_SELF_SYMBOL"), "declares field USES_SELF_SYMBOL");
        check(fs.contains("USES_THIS"), "declares field USES_THIS");
        check(fs.contains("body"), "declares field body");
        check(fs.contains("compileUnit"), "declares field compileUnit");
        check(fs.contains("endParserState"), "declares field endParserState");
        check(fs.contains("firstToken"), "declares field firstToken");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("ident"), "declares field ident");
        check(fs.contains("kind"), "declares field kind");
        check(fs.contains("lastToken"), "declares field lastToken");
        check(fs.contains("lineNumber"), "declares field lineNumber");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("namespace"), "declares field namespace");
        check(fs.contains("parameters"), "declares field parameters");
        check(fs.contains("returnType"), "declares field returnType");
        check(fs.contains("rootClass"), "declares field rootClass");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("thisProperties"), "declares field thisProperties");
        check(hasCtor(c, "jdk.nashorn.internal.ir.FunctionNode", "long", "java.lang.Object", "int", "java.lang.String", "jdk.nashorn.internal.codegen.types.Type", "jdk.nashorn.internal.codegen.CompileUnit", "jdk.nashorn.internal.ir.Block", "java.util.List", "int", "java.lang.Class", "jdk.nashorn.internal.runtime.Source", "jdk.nashorn.internal.codegen.Namespace"), "declares ctor(jdk.nashorn.internal.ir.FunctionNode,long,java.lang.Object,int,java.lang.String,jdk.nashorn.internal.codegen.types.Type,jdk.nashorn.internal.codegen.CompileUnit,jdk.nashorn.internal.ir.Block,java.util.List,int,java.lang.Class,jdk.nashorn.internal.runtime.Source,jdk.nashorn.internal.codegen.Namespace)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Source", "int", "long", "int", "long", "jdk.nashorn.internal.codegen.Namespace", "jdk.nashorn.internal.ir.IdentNode", "java.lang.String", "java.util.List", "jdk.nashorn.internal.ir.FunctionNode$Kind", "int"), "declares ctor(jdk.nashorn.internal.runtime.Source,int,long,int,long,jdk.nashorn.internal.codegen.Namespace,jdk.nashorn.internal.ir.IdentNode,java.lang.String,java.util.List,jdk.nashorn.internal.ir.FunctionNode$Kind,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
