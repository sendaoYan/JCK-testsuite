/*
 * @test
 * @summary jdk.nashorn.internal.runtime.RecompilableScriptFunctionData conformance: hierarchy and declared members via reflection.
 * @run main RecompilableScriptFunctionDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RecompilableScriptFunctionDataTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.RecompilableScriptFunctionData");
        check(c.getName().equals("jdk.nashorn.internal.runtime.RecompilableScriptFunctionData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptFunctionData"), "superclass jdk.nashorn.internal.runtime.ScriptFunctionData");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.logging.Loggable"), "implements jdk.nashorn.internal.runtime.logging.Loggable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addCode"), "declares addCode");
        check(ms.contains("allocate"), "declares allocate");
        check(ms.contains("cloneSymbols"), "declares cloneSymbols");
        check(ms.contains("compileTypeSpecialization"), "declares compileTypeSpecialization");
        check(ms.contains("createAstSerializerExecutorService"), "declares createAstSerializerExecutorService");
        check(ms.contains("createLogger"), "declares createLogger");
        check(ms.contains("deserialize"), "declares deserialize");
        check(ms.contains("explicitParams"), "declares explicitParams");
        check(ms.contains("extractFunctionFromScript"), "declares extractFunctionFromScript");
        check(ms.contains("functionName"), "declares functionName");
        check(ms.contains("getAllocatorMap"), "declares getAllocatorMap");
        check(ms.contains("getBest"), "declares getBest");
        check(ms.contains("getCachedAst"), "declares getCachedAst");
        check(ms.contains("getCompiler"), "declares getCompiler");
        check(ms.contains("getDataFlags"), "declares getDataFlags");
        check(ms.contains("getEffectiveInvalidatedProgramPoints"), "declares getEffectiveInvalidatedProgramPoints");
        check(ms.contains("getEndParserState"), "declares getEndParserState");
        check(ms.contains("getExternalSymbolDepth"), "declares getExternalSymbolDepth");
        check(ms.contains("getExternalSymbolNames"), "declares getExternalSymbolNames");
        check(ms.contains("getFunctionFlag"), "declares getFunctionFlag");
        check(ms.contains("getFunctionFlags"), "declares getFunctionFlags");
        check(ms.contains("getFunctionName"), "declares getFunctionName");
        check(ms.contains("getFunctionNodeId"), "declares getFunctionNodeId");
        check(ms.contains("getGenericType"), "declares getGenericType");
        check(ms.contains("getInstallerForNewCode"), "declares getInstallerForNewCode");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("getParent"), "declares getParent");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getScriptFunctionData"), "declares getScriptFunctionData");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("hasInternalSymbol"), "declares hasInternalSymbol");
        check(ms.contains("inDynamicContext"), "declares inDynamicContext");
        check(ms.contains("initLogger"), "declares initLogger");
        check(ms.contains("initTransients"), "declares initTransients");
        check(ms.contains("initializeCode"), "declares initializeCode");
        check(ms.contains("isGlobalSymbol"), "declares isGlobalSymbol");
        check(ms.contains("isProgram"), "declares isProgram");
        check(ms.contains("logLookup"), "declares logLookup");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("lookupCodeMethod"), "declares lookupCodeMethod");
        check(ms.contains("needsCallee"), "declares needsCallee");
        check(ms.contains("newLocals"), "declares newLocals");
        check(ms.contains("noDuplicateCode"), "declares noDuplicateCode");
        check(ms.contains("readObject"), "declares readObject");
        check(ms.contains("reparse"), "declares reparse");
        check(ms.contains("restoreFlags"), "declares restoreFlags");
        check(ms.contains("setCachedAst"), "declares setCachedAst");
        check(ms.contains("setParent"), "declares setParent");
        check(ms.contains("smallMap"), "declares smallMap");
        check(ms.contains("smallSet"), "declares smallSet");
        check(ms.contains("toSource"), "declares toSource");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toStringVerbose"), "declares toStringVerbose");
        check(ms.contains("tokenFor"), "declares tokenFor");
        check(ms.contains("typeMap"), "declares typeMap");
        check(ms.contains("usePersistentCodeCache"), "declares usePersistentCodeCache");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("GET_SET_PREFIX_LENGTH"), "declares field GET_SET_PREFIX_LENGTH");
        check(fs.contains("LOOKUP"), "declares field LOOKUP");
        check(fs.contains("RECOMPILATION_PREFIX"), "declares field RECOMPILATION_PREFIX");
        check(fs.contains("allocationStrategy"), "declares field allocationStrategy");
        check(fs.contains("astSerializerExecutorService"), "declares field astSerializerExecutorService");
        check(fs.contains("cachedAst"), "declares field cachedAst");
        check(fs.contains("endParserState"), "declares field endParserState");
        check(fs.contains("externalScopeDepths"), "declares field externalScopeDepths");
        check(fs.contains("functionFlags"), "declares field functionFlags");
        check(fs.contains("functionName"), "declares field functionName");
        check(fs.contains("functionNodeId"), "declares field functionNodeId");
        check(fs.contains("installer"), "declares field installer");
        check(fs.contains("internalSymbols"), "declares field internalSymbols");
        check(fs.contains("lineNumber"), "declares field lineNumber");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("nestedFunctions"), "declares field nestedFunctions");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("token"), "declares field token");
        check(hasCtor(c, "jdk.nashorn.internal.ir.FunctionNode", "jdk.nashorn.internal.runtime.CodeInstaller", "jdk.nashorn.internal.runtime.AllocationStrategy", "java.util.Map", "java.util.Map", "java.util.Set"), "declares ctor(jdk.nashorn.internal.ir.FunctionNode,jdk.nashorn.internal.runtime.CodeInstaller,jdk.nashorn.internal.runtime.AllocationStrategy,java.util.Map,java.util.Map,java.util.Set)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
