/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ScriptFunction conformance: hierarchy and declared members via reflection.
 * @run main ScriptFunctionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScriptFunctionTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ScriptFunction");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ScriptFunction"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("G$length"), "declares G$length");
        check(ms.contains("G$name"), "declares G$name");
        check(ms.contains("G$prototype"), "declares G$prototype");
        check(ms.contains("S$prototype"), "declares S$prototype");
        check(ms.contains("addZerothElement"), "declares addZerothElement");
        check(ms.contains("allocate"), "declares allocate");
        check(ms.contains("bindImplicitThis"), "declares bindImplicitThis");
        check(ms.contains("bindToCalleeIfNeeded"), "declares bindToCalleeIfNeeded");
        check(ms.contains("bindToNameIfNeeded"), "declares bindToNameIfNeeded");
        check(ms.contains("construct"), "declares construct");
        check(ms.contains("create"), "declares create");
        check(ms.contains("createAnonymous"), "declares createAnonymous");
        check(ms.contains("createApplyOrCallCall"), "declares createApplyOrCallCall");
        check(ms.contains("createBound"), "declares createBound");
        check(ms.contains("createBoundFunctionMap"), "declares createBoundFunctionMap");
        check(ms.contains("createBuiltin"), "declares createBuiltin");
        check(ms.contains("createStrictBuiltin"), "declares createStrictBuiltin");
        check(ms.contains("createStrictModeMap"), "declares createStrictModeMap");
        check(ms.contains("createSynchronized"), "declares createSynchronized");
        check(ms.contains("createVarArgApplyOrCallCall"), "declares createVarArgApplyOrCallCall");
        check(ms.contains("findCallMethod"), "declares findCallMethod");
        check(ms.contains("findNewMethod"), "declares findNewMethod");
        check(ms.contains("findOwnMH_S"), "declares findOwnMH_S");
        check(ms.contains("findOwnMH_V"), "declares findOwnMH_V");
        check(ms.contains("getAllocations"), "declares getAllocations");
        check(ms.contains("getAllocatorMap"), "declares getAllocatorMap");
        check(ms.contains("getAllocatorPrototype"), "declares getAllocatorPrototype");
        check(ms.contains("getBoundInvokeHandle"), "declares getBoundInvokeHandle");
        check(ms.contains("getCallMethodHandle"), "declares getCallMethodHandle");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getConstructorCount"), "declares getConstructorCount");
        check(ms.contains("getFunctionGuard"), "declares getFunctionGuard");
        check(ms.contains("getInvokes"), "declares getInvokes");
        check(ms.contains("getLinkLogic"), "declares getLinkLogic");
        check(ms.contains("getMap"), "declares getMap");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNonStrictFunctionGuard"), "declares getNonStrictFunctionGuard");
        check(ms.contains("getPrototype"), "declares getPrototype");
        check(ms.contains("getScope"), "declares getScope");
        check(ms.contains("getTargetFunction"), "declares getTargetFunction");
        check(ms.contains("globalFilter"), "declares globalFilter");
        check(ms.contains("invoke"), "declares invoke");
        check(ms.contains("invokeSync"), "declares invokeSync");
        check(ms.contains("isApplyFunction"), "declares isApplyFunction");
        check(ms.contains("isBoundFunction"), "declares isBoundFunction");
        check(ms.contains("isFunctionMH"), "declares isFunctionMH");
        check(ms.contains("isInstance"), "declares isInstance");
        check(ms.contains("isNonStrictFunction"), "declares isNonStrictFunction");
        check(ms.contains("isStrict"), "declares isStrict");
        check(ms.contains("needsWrappedThis"), "declares needsWrappedThis");
        check(ms.contains("safeToString"), "declares safeToString");
        check(ms.contains("setArity"), "declares setArity");
        check(ms.contains("setPrototype"), "declares setPrototype");
        check(ms.contains("spreadGuardArguments"), "declares spreadGuardArguments");
        check(ms.contains("toSource"), "declares toSource");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("wrapFilter"), "declares wrapFilter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ADD_ZEROTH_ELEMENT"), "declares field ADD_ZEROTH_ELEMENT");
        check(fs.contains("ALLOCATE"), "declares field ALLOCATE");
        check(fs.contains("G$LENGTH"), "declares field G$LENGTH");
        check(fs.contains("G$NAME"), "declares field G$NAME");
        check(fs.contains("G$PROTOTYPE"), "declares field G$PROTOTYPE");
        check(fs.contains("GET_SCOPE"), "declares field GET_SCOPE");
        check(fs.contains("INVOKE_SYNC"), "declares field INVOKE_SYNC");
        check(fs.contains("IS_APPLY_FUNCTION"), "declares field IS_APPLY_FUNCTION");
        check(fs.contains("IS_FUNCTION_MH"), "declares field IS_FUNCTION_MH");
        check(fs.contains("IS_NONSTRICT_FUNCTION"), "declares field IS_NONSTRICT_FUNCTION");
        check(fs.contains("LAZY_PROTOTYPE"), "declares field LAZY_PROTOTYPE");
        check(fs.contains("S$PROTOTYPE"), "declares field S$PROTOTYPE");
        check(fs.contains("SCRIPTFUNCTION_GLOBALFILTER"), "declares field SCRIPTFUNCTION_GLOBALFILTER");
        check(fs.contains("WRAPFILTER"), "declares field WRAPFILTER");
        check(fs.contains("WRAP_THIS"), "declares field WRAP_THIS");
        check(fs.contains("allocations"), "declares field allocations");
        check(fs.contains("allocatorMap"), "declares field allocatorMap");
        check(fs.contains("anonmap$"), "declares field anonmap$");
        check(fs.contains("boundfunctionmap$"), "declares field boundfunctionmap$");
        check(fs.contains("constructorCount"), "declares field constructorCount");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("invokes"), "declares field invokes");
        check(fs.contains("map$"), "declares field map$");
        check(fs.contains("prototype"), "declares field prototype");
        check(fs.contains("scope"), "declares field scope");
        check(fs.contains("strictmodemap$"), "declares field strictmodemap$");
        check(hasCtor(c, "java.lang.String", "java.lang.invoke.MethodHandle", "[Ljdk.nashorn.internal.runtime.Specialization;"), "declares ctor(java.lang.String,java.lang.invoke.MethodHandle,[Ljdk.nashorn.internal.runtime.Specialization;)");
        check(hasCtor(c, "java.lang.String", "java.lang.invoke.MethodHandle", "jdk.nashorn.internal.runtime.PropertyMap", "[Ljdk.nashorn.internal.runtime.Specialization;"), "declares ctor(java.lang.String,java.lang.invoke.MethodHandle,jdk.nashorn.internal.runtime.PropertyMap,[Ljdk.nashorn.internal.runtime.Specialization;)");
        check(hasCtor(c, "java.lang.String", "java.lang.invoke.MethodHandle", "jdk.nashorn.internal.runtime.PropertyMap", "jdk.nashorn.internal.runtime.ScriptObject", "[Ljdk.nashorn.internal.runtime.Specialization;", "int", "jdk.nashorn.internal.objects.Global"), "declares ctor(java.lang.String,java.lang.invoke.MethodHandle,jdk.nashorn.internal.runtime.PropertyMap,jdk.nashorn.internal.runtime.ScriptObject,[Ljdk.nashorn.internal.runtime.Specialization;,int,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "java.lang.String", "java.lang.invoke.MethodHandle", "jdk.nashorn.internal.runtime.ScriptObject", "[Ljdk.nashorn.internal.runtime.Specialization;", "int"), "declares ctor(java.lang.String,java.lang.invoke.MethodHandle,jdk.nashorn.internal.runtime.ScriptObject,[Ljdk.nashorn.internal.runtime.Specialization;,int)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptFunctionData", "jdk.nashorn.internal.runtime.PropertyMap", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.objects.Global"), "declares ctor(jdk.nashorn.internal.runtime.ScriptFunctionData,jdk.nashorn.internal.runtime.PropertyMap,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.objects.Global)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
