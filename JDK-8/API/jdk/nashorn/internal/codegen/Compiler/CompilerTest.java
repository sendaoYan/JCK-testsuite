/*
 * @test
 * @summary jdk.nashorn.internal.codegen.Compiler conformance: hierarchy and declared members via reflection.
 * @run main CompilerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompilerTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.Compiler");
        check(c.getName().equals("jdk.nashorn.internal.codegen.Compiler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.logging.Loggable"), "implements jdk.nashorn.internal.runtime.logging.Loggable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClass"), "declares addClass");
        check(ms.contains("addCompileUnit"), "declares addCompileUnit");
        check(ms.contains("addInvalidatedProgramPoint"), "declares addInvalidatedProgramPoint");
        check(ms.contains("binaryName"), "declares binaryName");
        check(ms.contains("clearBytecode"), "declares clearBytecode");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("createCompileUnit"), "declares createCompileUnit");
        check(ms.contains("declareLocalSymbol"), "declares declareLocalSymbol");
        check(ms.contains("findUnit"), "declares findUnit");
        check(ms.contains("firstCompileUnitName"), "declares firstCompileUnitName");
        check(ms.contains("forInitialCompilation"), "declares forInitialCompilation");
        check(ms.contains("forNoInstallerCompilation"), "declares forNoInstallerCompilation");
        check(ms.contains("forOnDemandCompilation"), "declares forOnDemandCompilation");
        check(ms.contains("getBytecode"), "declares getBytecode");
        check(ms.contains("getCallSiteType"), "declares getCallSiteType");
        check(ms.contains("getCodeInstaller"), "declares getCodeInstaller");
        check(ms.contains("getCompileUnits"), "declares getCompileUnits");
        check(ms.contains("getConstantData"), "declares getConstantData");
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("getContinuationEntryPoints"), "declares getContinuationEntryPoints");
        check(ms.contains("getFirstCompileUnit"), "declares getFirstCompileUnit");
        check(ms.contains("getInvalidatedProgramPointType"), "declares getInvalidatedProgramPointType");
        check(ms.contains("getInvalidatedProgramPoints"), "declares getInvalidatedProgramPoints");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("getOptimisticType"), "declares getOptimisticType");
        check(ms.contains("getParamType"), "declares getParamType");
        check(ms.contains("getScriptEnvironment"), "declares getScriptEnvironment");
        check(ms.contains("getScriptFunctionData"), "declares getScriptFunctionData");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("getTypeMap"), "declares getTypeMap");
        check(ms.contains("hasStringPropertyIterator"), "declares hasStringPropertyIterator");
        check(ms.contains("initLogger"), "declares initLogger");
        check(ms.contains("isGlobalSymbol"), "declares isGlobalSymbol");
        check(ms.contains("isOnDemandCompilation"), "declares isOnDemandCompilation");
        check(ms.contains("isStrict"), "declares isStrict");
        check(ms.contains("nextCompileUnitName"), "declares nextCompileUnitName");
        check(ms.contains("persistClassInfo"), "declares persistClassInfo");
        check(ms.contains("printMemoryUsage"), "declares printMemoryUsage");
        check(ms.contains("replaceCompileUnits"), "declares replaceCompileUnits");
        check(ms.contains("replaceDangerChars"), "declares replaceDangerChars");
        check(ms.contains("safeSourceName"), "declares safeSourceName");
        check(ms.contains("setData"), "declares setData");
        check(ms.contains("updateCompilationId"), "declares updateCompilationId");
        check(ms.contains("useOptimisticTypes"), "declares useOptimisticTypes");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("COMPILATION_ID"), "declares field COMPILATION_ID");
        check(fs.contains("COMPILE_UNIT_NAME_BUFFER_SIZE"), "declares field COMPILE_UNIT_NAME_BUFFER_SIZE");
        check(fs.contains("DANGEROUS_CHARS"), "declares field DANGEROUS_CHARS");
        check(fs.contains("OBJECTS_PACKAGE"), "declares field OBJECTS_PACKAGE");
        check(fs.contains("RESERVED_NAMES"), "declares field RESERVED_NAMES");
        check(fs.contains("SCRIPTS_PACKAGE"), "declares field SCRIPTS_PACKAGE");
        check(fs.contains("bytecode"), "declares field bytecode");
        check(fs.contains("compilationId"), "declares field compilationId");
        check(fs.contains("compileUnits"), "declares field compileUnits");
        check(fs.contains("compiledFunction"), "declares field compiledFunction");
        check(fs.contains("constantData"), "declares field constantData");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("continuationEntryPoints"), "declares field continuationEntryPoints");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("errors"), "declares field errors");
        check(fs.contains("firstCompileUnitName"), "declares field firstCompileUnitName");
        check(fs.contains("installer"), "declares field installer");
        check(fs.contains("invalidatedProgramPoints"), "declares field invalidatedProgramPoints");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("nextCompileUnitId"), "declares field nextCompileUnitId");
        check(fs.contains("onDemand"), "declares field onDemand");
        check(fs.contains("optimistic"), "declares field optimistic");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("sourceName"), "declares field sourceName");
        check(fs.contains("strict"), "declares field strict");
        check(fs.contains("typeEvaluator"), "declares field typeEvaluator");
        check(fs.contains("typeInformationFile"), "declares field typeInformationFile");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Context", "jdk.nashorn.internal.runtime.CodeInstaller", "jdk.nashorn.internal.runtime.Source", "jdk.nashorn.internal.runtime.ErrorManager", "boolean"), "declares ctor(jdk.nashorn.internal.runtime.Context,jdk.nashorn.internal.runtime.CodeInstaller,jdk.nashorn.internal.runtime.Source,jdk.nashorn.internal.runtime.ErrorManager,boolean)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Context", "jdk.nashorn.internal.runtime.CodeInstaller", "jdk.nashorn.internal.runtime.Source", "jdk.nashorn.internal.runtime.ErrorManager", "boolean", "boolean", "jdk.nashorn.internal.runtime.RecompilableScriptFunctionData", "jdk.nashorn.internal.codegen.TypeMap", "java.util.Map", "java.lang.Object", "[I", "jdk.nashorn.internal.runtime.ScriptObject"), "declares ctor(jdk.nashorn.internal.runtime.Context,jdk.nashorn.internal.runtime.CodeInstaller,jdk.nashorn.internal.runtime.Source,jdk.nashorn.internal.runtime.ErrorManager,boolean,boolean,jdk.nashorn.internal.runtime.RecompilableScriptFunctionData,jdk.nashorn.internal.codegen.TypeMap,java.util.Map,java.lang.Object,[I,jdk.nashorn.internal.runtime.ScriptObject)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
