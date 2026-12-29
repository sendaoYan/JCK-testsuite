/*
 * @test
 * @summary jdk.nashorn.internal.runtime.linker.NashornCallSiteDescriptor conformance: hierarchy and declared members via reflection.
 * @run main NashornCallSiteDescriptorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NashornCallSiteDescriptorTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.linker.NashornCallSiteDescriptor");
        check(c.getName().equals("jdk.nashorn.internal.runtime.linker.NashornCallSiteDescriptor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.internal.dynalink.support.AbstractCallSiteDescriptor"), "superclass jdk.internal.dynalink.support.AbstractCallSiteDescriptor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("changeMethodType"), "declares changeMethodType");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getFirstOperator"), "declares getFirstOperator");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getFunctionDescription"), "declares getFunctionDescription");
        check(ms.contains("getFunctionErrorMessage"), "declares getFunctionErrorMessage");
        check(ms.contains("getLookup"), "declares getLookup");
        check(ms.contains("getMethodType"), "declares getMethodType");
        check(ms.contains("getNameToken"), "declares getNameToken");
        check(ms.contains("getNameTokenCount"), "declares getNameTokenCount");
        check(ms.contains("getOperand"), "declares getOperand");
        check(ms.contains("getOperator"), "declares getOperator");
        check(ms.contains("getProgramPoint"), "declares getProgramPoint");
        check(ms.contains("isApplyToCall"), "declares isApplyToCall");
        check(ms.contains("isDeclaration"), "declares isDeclaration");
        check(ms.contains("isFastScope"), "declares isFastScope");
        check(ms.contains("isFlag"), "declares isFlag");
        check(ms.contains("isOptimistic"), "declares isOptimistic");
        check(ms.contains("isProfile"), "declares isProfile");
        check(ms.contains("isScope"), "declares isScope");
        check(ms.contains("isScopeFlag"), "declares isScopeFlag");
        check(ms.contains("isStrict"), "declares isStrict");
        check(ms.contains("isStrictFlag"), "declares isStrictFlag");
        check(ms.contains("isTrace"), "declares isTrace");
        check(ms.contains("isTraceEnterExit"), "declares isTraceEnterExit");
        check(ms.contains("isTraceMisses"), "declares isTraceMisses");
        check(ms.contains("isTraceObjects"), "declares isTraceObjects");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CALLSITE_APPLY_TO_CALL"), "declares field CALLSITE_APPLY_TO_CALL");
        check(fs.contains("CALLSITE_DECLARE"), "declares field CALLSITE_DECLARE");
        check(fs.contains("CALLSITE_FAST_SCOPE"), "declares field CALLSITE_FAST_SCOPE");
        check(fs.contains("CALLSITE_OPTIMISTIC"), "declares field CALLSITE_OPTIMISTIC");
        check(fs.contains("CALLSITE_PROFILE"), "declares field CALLSITE_PROFILE");
        check(fs.contains("CALLSITE_PROGRAM_POINT_SHIFT"), "declares field CALLSITE_PROGRAM_POINT_SHIFT");
        check(fs.contains("CALLSITE_SCOPE"), "declares field CALLSITE_SCOPE");
        check(fs.contains("CALLSITE_STRICT"), "declares field CALLSITE_STRICT");
        check(fs.contains("CALLSITE_TRACE"), "declares field CALLSITE_TRACE");
        check(fs.contains("CALLSITE_TRACE_ENTEREXIT"), "declares field CALLSITE_TRACE_ENTEREXIT");
        check(fs.contains("CALLSITE_TRACE_MISSES"), "declares field CALLSITE_TRACE_MISSES");
        check(fs.contains("CALLSITE_TRACE_VALUES"), "declares field CALLSITE_TRACE_VALUES");
        check(fs.contains("FLAGS_MASK"), "declares field FLAGS_MASK");
        check(fs.contains("MAX_PROGRAM_POINT_VALUE"), "declares field MAX_PROGRAM_POINT_VALUE");
        check(fs.contains("canonicals"), "declares field canonicals");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("lookup"), "declares field lookup");
        check(fs.contains("methodType"), "declares field methodType");
        check(fs.contains("operand"), "declares field operand");
        check(fs.contains("operator"), "declares field operator");
        check(hasCtor(c, "java.lang.invoke.MethodHandles$Lookup", "java.lang.String", "java.lang.String", "java.lang.invoke.MethodType", "int"), "declares ctor(java.lang.invoke.MethodHandles$Lookup,java.lang.String,java.lang.String,java.lang.invoke.MethodType,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
