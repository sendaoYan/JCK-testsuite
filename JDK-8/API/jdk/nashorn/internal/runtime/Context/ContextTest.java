/*
 * @test
 * @summary jdk.nashorn.internal.runtime.Context conformance: hierarchy and declared members via reflection.
 * @run main ContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ContextTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.Context");
        check(c.getName().equals("jdk.nashorn.internal.runtime.Context"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addLoggingToHandle"), "declares addLoggingToHandle");
        check(ms.contains("cacheClass"), "declares cacheClass");
        check(ms.contains("checkPackageAccess"), "declares checkPackageAccess");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("compileScript"), "declares compileScript");
        check(ms.contains("createGlobal"), "declares createGlobal");
        check(ms.contains("createNewLoader"), "declares createNewLoader");
        check(ms.contains("createNoPermAccCtxt"), "declares createNoPermAccCtxt");
        check(ms.contains("createOrInvalidateGlobalConstants"), "declares createOrInvalidateGlobalConstants");
        check(ms.contains("createPermAccCtxt"), "declares createPermAccCtxt");
        check(ms.contains("err"), "declares err");
        check(ms.contains("eval"), "declares eval");
        check(ms.contains("evaluateSource"), "declares evaluateSource");
        check(ms.contains("findCachedClass"), "declares findCachedClass");
        check(ms.contains("findClass"), "declares findClass");
        check(ms.contains("forStructureClass"), "declares forStructureClass");
        check(ms.contains("fromClass"), "declares fromClass");
        check(ms.contains("getAppLoader"), "declares getAppLoader");
        check(ms.contains("getBuiltinSwitchPoint"), "declares getBuiltinSwitchPoint");
        check(ms.contains("getClassFilter"), "declares getClassFilter");
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("getContextTrusted"), "declares getContextTrusted");
        check(ms.contains("getContextTrustedOrNull"), "declares getContextTrustedOrNull");
        check(ms.contains("getCreateProgramFunctionHandle"), "declares getCreateProgramFunctionHandle");
        check(ms.contains("getCurrentErr"), "declares getCurrentErr");
        check(ms.contains("getEnv"), "declares getEnv");
        check(ms.contains("getErr"), "declares getErr");
        check(ms.contains("getErrorManager"), "declares getErrorManager");
        check(ms.contains("getGlobal"), "declares getGlobal");
        check(ms.contains("getGlobalConstants"), "declares getGlobalConstants");
        check(ms.contains("getGlobalMap"), "declares getGlobalMap");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("getLoggerName"), "declares getLoggerName");
        check(ms.contains("getOut"), "declares getOut");
        check(ms.contains("getProgramFunction"), "declares getProgramFunction");
        check(ms.contains("getResourceURL"), "declares getResourceURL");
        check(ms.contains("getStructLoader"), "declares getStructLoader");
        check(ms.contains("getUniqueScriptId"), "declares getUniqueScriptId");
        check(ms.contains("initGlobal"), "declares initGlobal");
        check(ms.contains("initLoggers"), "declares initLoggers");
        check(ms.contains("invokeCreateProgramFunctionHandle"), "declares invokeCreateProgramFunctionHandle");
        check(ms.contains("isAccessibleClass"), "declares isAccessibleClass");
        check(ms.contains("isAccessiblePackage"), "declares isAccessiblePackage");
        check(ms.contains("isStructureClass"), "declares isStructureClass");
        check(ms.contains("load"), "declares load");
        check(ms.contains("loadInternal"), "declares loadInternal");
        check(ms.contains("loadWithNewGlobal"), "declares loadWithNewGlobal");
        check(ms.contains("newBuiltinSwitchPoint"), "declares newBuiltinSwitchPoint");
        check(ms.contains("newGlobal"), "declares newGlobal");
        check(ms.contains("newScope"), "declares newScope");
        check(ms.contains("printStackTrace"), "declares printStackTrace");
        check(ms.contains("setGlobal"), "declares setGlobal");
        check(ms.contains("useDualFields"), "declares useDualFields");
        check(ms.contains("verify"), "declares verify");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CREATE_GLOBAL_ACC_CTXT"), "declares field CREATE_GLOBAL_ACC_CTXT");
        check(fs.contains("CREATE_LOADER_ACC_CTXT"), "declares field CREATE_LOADER_ACC_CTXT");
        check(fs.contains("CREATE_PROGRAM_FUNCTION_TYPE"), "declares field CREATE_PROGRAM_FUNCTION_TYPE");
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("LOAD_CLASSPATH"), "declares field LOAD_CLASSPATH");
        check(fs.contains("LOAD_FX"), "declares field LOAD_FX");
        check(fs.contains("LOAD_NASHORN"), "declares field LOAD_NASHORN");
        check(fs.contains("LOOKUP"), "declares field LOOKUP");
        check(fs.contains("NASHORN_CREATE_CONTEXT"), "declares field NASHORN_CREATE_CONTEXT");
        check(fs.contains("NASHORN_CREATE_GLOBAL"), "declares field NASHORN_CREATE_GLOBAL");
        check(fs.contains("NASHORN_DEBUG_MODE"), "declares field NASHORN_DEBUG_MODE");
        check(fs.contains("NASHORN_GET_CONTEXT"), "declares field NASHORN_GET_CONTEXT");
        check(fs.contains("NASHORN_JAVA_REFLECTION"), "declares field NASHORN_JAVA_REFLECTION");
        check(fs.contains("NASHORN_SET_CONFIG"), "declares field NASHORN_SET_CONFIG");
        check(fs.contains("NO_PERMISSIONS_ACC_CTXT"), "declares field NO_PERMISSIONS_ACC_CTXT");
        check(fs.contains("_strict"), "declares field _strict");
        check(fs.contains("appLoader"), "declares field appLoader");
        check(fs.contains("builtinSwitchPoints"), "declares field builtinSwitchPoints");
        check(fs.contains("classCache"), "declares field classCache");
        check(fs.contains("classFilter"), "declares field classFilter");
        check(fs.contains("codeStore"), "declares field codeStore");
        check(fs.contains("currentGlobal"), "declares field currentGlobal");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("errors"), "declares field errors");
        check(fs.contains("fieldMode"), "declares field fieldMode");
        check(fs.contains("globalConstantsRef"), "declares field globalConstantsRef");
        check(fs.contains("loggers"), "declares field loggers");
        check(fs.contains("myLoader"), "declares field myLoader");
        check(fs.contains("scriptLoader"), "declares field scriptLoader");
        check(fs.contains("theStructLoader"), "declares field theStructLoader");
        check(fs.contains("uniqueScriptId"), "declares field uniqueScriptId");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.options.Options", "jdk.nashorn.internal.runtime.ErrorManager", "java.io.PrintWriter", "java.io.PrintWriter", "java.lang.ClassLoader"), "declares ctor(jdk.nashorn.internal.runtime.options.Options,jdk.nashorn.internal.runtime.ErrorManager,java.io.PrintWriter,java.io.PrintWriter,java.lang.ClassLoader)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.options.Options", "jdk.nashorn.internal.runtime.ErrorManager", "java.io.PrintWriter", "java.io.PrintWriter", "java.lang.ClassLoader", "jdk.nashorn.api.scripting.ClassFilter"), "declares ctor(jdk.nashorn.internal.runtime.options.Options,jdk.nashorn.internal.runtime.ErrorManager,java.io.PrintWriter,java.io.PrintWriter,java.lang.ClassLoader,jdk.nashorn.api.scripting.ClassFilter)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.options.Options", "jdk.nashorn.internal.runtime.ErrorManager", "java.lang.ClassLoader"), "declares ctor(jdk.nashorn.internal.runtime.options.Options,jdk.nashorn.internal.runtime.ErrorManager,java.lang.ClassLoader)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.options.Options", "jdk.nashorn.internal.runtime.ErrorManager", "java.lang.ClassLoader", "jdk.nashorn.api.scripting.ClassFilter"), "declares ctor(jdk.nashorn.internal.runtime.options.Options,jdk.nashorn.internal.runtime.ErrorManager,java.lang.ClassLoader,jdk.nashorn.api.scripting.ClassFilter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
