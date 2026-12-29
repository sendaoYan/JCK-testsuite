/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ScriptFunctionData conformance: hierarchy and declared members via reflection.
 * @run main ScriptFunctionDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScriptFunctionDataTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ScriptFunctionData");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ScriptFunctionData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allocate"), "declares allocate");
        check(ms.contains("bind"), "declares bind");
        check(ms.contains("bindConstructHandle"), "declares bindConstructHandle");
        check(ms.contains("bindInvokeHandle"), "declares bindInvokeHandle");
        check(ms.contains("bindVarArgs"), "declares bindVarArgs");
        check(ms.contains("construct"), "declares construct");
        check(ms.contains("convertThisObject"), "declares convertThisObject");
        check(ms.contains("createGenericConstructor"), "declares createGenericConstructor");
        check(ms.contains("createGenericInvoker"), "declares createGenericInvoker");
        check(ms.contains("ensureCompiled"), "declares ensureCompiled");
        check(ms.contains("ensureGenericInvokers"), "declares ensureGenericInvokers");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("getAllocatorMap"), "declares getAllocatorMap");
        check(ms.contains("getArg"), "declares getArg");
        check(ms.contains("getArity"), "declares getArity");
        check(ms.contains("getBest"), "declares getBest");
        check(ms.contains("getBestConstructor"), "declares getBestConstructor");
        check(ms.contains("getBestInvoker"), "declares getBestInvoker");
        check(ms.contains("getFunctionName"), "declares getFunctionName");
        check(ms.contains("getGeneric"), "declares getGeneric");
        check(ms.contains("getGenericConstructor"), "declares getGenericConstructor");
        check(ms.contains("getGenericInvoker"), "declares getGenericInvoker");
        check(ms.contains("getGenericType"), "declares getGenericType");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("inDynamicContext"), "declares inDynamicContext");
        check(ms.contains("invoke"), "declares invoke");
        check(ms.contains("isBuiltin"), "declares isBuiltin");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("isPrimitiveThis"), "declares isPrimitiveThis");
        check(ms.contains("isPropertyAccessor"), "declares isPropertyAccessor");
        check(ms.contains("isStrict"), "declares isStrict");
        check(ms.contains("isValidCallSite"), "declares isValidCallSite");
        check(ms.contains("isVarArg"), "declares isVarArg");
        check(ms.contains("isVariableArity"), "declares isVariableArity");
        check(ms.contains("lookupExactApplyToCall"), "declares lookupExactApplyToCall");
        check(ms.contains("makeBoundFunctionData"), "declares makeBoundFunctionData");
        check(ms.contains("makeGenericMethod"), "declares makeGenericMethod");
        check(ms.contains("makeGenericType"), "declares makeGenericType");
        check(ms.contains("needsCallee"), "declares needsCallee");
        check(ms.contains("needsWrappedThis"), "declares needsWrappedThis");
        check(ms.contains("pickFunction"), "declares pickFunction");
        check(ms.contains("readObject"), "declares readObject");
        check(ms.contains("setArity"), "declares setArity");
        check(ms.contains("toSource"), "declares toSource");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toStringVerbose"), "declares toStringVerbose");
        check(ms.contains("varArgBinder"), "declares varArgBinder");
        check(ms.contains("widen"), "declares widen");
        check(ms.contains("withArguments"), "declares withArguments");
        check(ms.contains("wrapThis"), "declares wrapThis");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BIND_VAR_ARGS"), "declares field BIND_VAR_ARGS");
        check(fs.contains("IS_BUILTIN"), "declares field IS_BUILTIN");
        check(fs.contains("IS_BUILTIN_CONSTRUCTOR"), "declares field IS_BUILTIN_CONSTRUCTOR");
        check(fs.contains("IS_CONSTRUCTOR"), "declares field IS_CONSTRUCTOR");
        check(fs.contains("IS_PROPERTY_ACCESSOR"), "declares field IS_PROPERTY_ACCESSOR");
        check(fs.contains("IS_STRICT"), "declares field IS_STRICT");
        check(fs.contains("IS_STRICT_OR_BUILTIN"), "declares field IS_STRICT_OR_BUILTIN");
        check(fs.contains("IS_VARIABLE_ARITY"), "declares field IS_VARIABLE_ARITY");
        check(fs.contains("MAX_ARITY"), "declares field MAX_ARITY");
        check(fs.contains("NEEDS_CALLEE"), "declares field NEEDS_CALLEE");
        check(fs.contains("USES_THIS"), "declares field USES_THIS");
        check(fs.contains("arity"), "declares field arity");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("genericInvokers"), "declares field genericInvokers");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "java.lang.String", "int", "int"), "declares ctor(java.lang.String,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
